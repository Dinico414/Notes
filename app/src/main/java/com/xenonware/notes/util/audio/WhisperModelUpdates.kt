package com.xenonware.notes.util.audio

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Semver-ish comparison for whisper.cpp and model version stamps.
 *
 * Handles the shapes actually seen in this project — `1.9.5`, `v1.9.6`, and the
 * occasional `1.9.6-dev` — without pulling in a dependency for three integers.
 */
object WhisperVersion {

    /**
     * `"1.9.6"` / `"v1.9.6-dev"` → `[1, 9, 6]`.
     *
     * Pre-release and build metadata are dropped *before* splitting, so `-dev` does
     * not become an extra (zero) component that shifts later comparisons.
     */
    fun parts(raw: String): List<Int> =
        raw.trim()
            .removePrefix("v")
            .substringBefore('-')
            .substringBefore('+')
            .split('.')
            .map { segment -> segment.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }

    /** Negative when [a] is older than [b], positive when newer, 0 when equal. */
    fun compare(a: String, b: String): Int {
        val left = parts(a)
        val right = parts(b)
        for (index in 0 until maxOf(left.size, right.size)) {
            val l = left.getOrElse(index) { 0 }
            val r = right.getOrElse(index) { 0 }
            if (l != r) return l.compareTo(r)
        }
        return 0
    }

    fun isNewer(candidate: String, current: String): Boolean =
        compare(candidate, current) > 0
}

/**
 * Identity of the file currently served at [WhisperModelType.downloadUrl].
 *
 * whisper.cpp's HuggingFace repository publishes a *stable* file name
 * (`ggml-base.bin`) and republishes the bytes in place when the model itself is
 * refreshed — the whisper.cpp version never appears in the URL. The ETag is
 * therefore the only reliable way to notice that the upstream model changed
 * without downloading all 148 MB again.
 */
data class RemoteModelInfo(
    val eTag: String?,
    val contentLength: Long,
) {
    /**
     * True when [other] describes a different file than this one.
     *
     * Returns `false` whenever either side is unknown, so a missing ETag can never
     * raise a false "update available" prompt.
     */
    fun differsFrom(other: RemoteModelInfo?): Boolean {
        if (other == null) return false
        val myTag = eTag ?: return false
        val theirTag = other.eTag ?: return false
        return myTag != theirTag
    }
}

/**
 * What the UI should offer for a single model.
 *
 * Distinct from "is it installed": a model can be installed, working, and still be
 * behind — either because this build links a newer whisper.cpp, or because the
 * upstream weights were refreshed.
 */
sealed interface WhisperModelUpdate {

    /** Nothing on disk yet — the UI offers a plain "Download". */
    data object NotInstalled : WhisperModelUpdate

    /** Installed and current. */
    data object UpToDate : WhisperModelUpdate

    /**
     * Installed but behind.
     *
     * @param installedVersion stamp currently on disk, or `null` when unreadable
     * @param targetVersion stamp this build expects (the whisper.cpp version)
     * @param libraryBumped this build links a newer whisper.cpp than the file on disk
     * @param remoteChanged the same upstream file is now serving different bytes
     */
    data class Available(
        val installedVersion: String?,
        val targetVersion: String,
        val libraryBumped: Boolean,
        val remoteChanged: Boolean,
    ) : WhisperModelUpdate
}

/**
 * App-scoped, cached check for upstream model changes.
 *
 * **Why not in the composable:** a HEAD request per recomposition would be absurd,
 * and both the settings screen and the audio sheet need the same answer. This
 * object owns the request, caches the result, and exposes it as a [StateFlow] so
 * every call site renders the same verdict.
 *
 * Follows the same singleton shape as [WhisperModelDownloads].
 */
object WhisperModelUpdates {

    private const val TAG = "WhisperUpdates"

    /** How long an answer is trusted before the network is consulted again. */
    private const val CACHE_TTL_MS = 6L * 60 * 60 * 1000

    data class State(
        /** True while a HEAD request is in flight. */
        val checking: Boolean = false,
        /** Latest known upstream identity, per model. Missing = never resolved. */
        val remote: Map<WhisperModelType, RemoteModelInfo> = emptyMap(),
        /** Wall-clock time of the last successful remote lookup. */
        val lastCheckedAt: Long = 0L,
        /** Human-readable reason the last check failed, if it did. */
        val lastError: String? = null,
    ) {
        fun remoteFor(type: WhisperModelType): RemoteModelInfo? = remote[type]
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    private var activeJob: Job? = null

    /**
     * Resolves the remote identity of every downloadable model.
     *
     * Idempotent and cheap to call from a `LaunchedEffect`: a result younger than
     * [CACHE_TTL_MS] is reused unless [force] is set. Failures are reported in
     * [State.lastError] and never throw.
     */
    @Synchronized
    fun check(context: Context, force: Boolean = false) {
        if (activeJob?.isActive == true) return

        val snapshot = _state.value
        val cacheFresh =
            snapshot.lastCheckedAt > 0L &&
                System.currentTimeMillis() - snapshot.lastCheckedAt < CACHE_TTL_MS &&
                snapshot.remote.isNotEmpty()

        if (!force && cacheFresh) return

        val appContext = context.applicationContext
        val manager = WhisperModelManager(appContext)

        _state.value = snapshot.copy(checking = true)

        activeJob = scope.launch {
            val resolved = mutableMapOf<WhisperModelType, RemoteModelInfo>()
            var error: String? = null

            WhisperModelType.entries
                .filterNot { it.isBundled }
                .forEach { type ->
                    val info = manager.fetchRemoteModelInfo(type)
                    if (info != null) {
                        resolved[type] = info
                    } else if (error == null) {
                        error = "Could not reach the model host"
                    }
                }

            val previous = _state.value
            _state.value = previous.copy(
                checking = false,
                // Keep previous entries for models that failed this round, so a
                // transient network blip does not erase a known update.
                remote = previous.remote + resolved,
                lastCheckedAt = if (resolved.isEmpty()) {
                    previous.lastCheckedAt
                } else {
                    System.currentTimeMillis()
                },
                lastError = error,
            )

            Log.i(TAG, "Remote check done: resolved=${resolved.keys}, error=$error")
        }
    }
}
