package com.xenonware.notes.data

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xenonware.notes.service.WhisperDownloadService
import com.xenonware.notes.util.audio.WhisperDownloadState
import com.xenonware.notes.util.audio.WhisperLib
import com.xenonware.notes.util.audio.WhisperModelDownloads
import com.xenonware.notes.util.audio.WhisperModelManager
import com.xenonware.notes.util.audio.WhisperModelType
import com.xenonware.notes.util.audio.WhisperModelUpdate
import com.xenonware.notes.util.audio.WhisperModelUpdates
import kotlinx.coroutines.launch

/**
 * Settings section for managing local Whisper models.
 *
 * Two independent things can make a model stale, and the UI reports both:
 *
 *  • **Library bump** — a newer `whisper` in `libs.versions.toml` means the
 *    version-stamped files on disk are obsolete (ggml weights are version-coupled).
 *  • **Upstream refresh** — upstream republishes `ggml-base.bin` in place, so the
 *    same stamped file can silently be out of date. Detected via ETag from
 *    [WhisperModelUpdates].
 */
@Composable
fun WhisperModelSection(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val modelManager = remember { WhisperModelManager(context) }
    val scope = rememberCoroutineScope()

    // Bumped whenever a model is written or deleted, to re-read the on-disk state.
    var refreshKey by remember { mutableIntStateOf(0) }

    // Shared, cached upstream check — one HEAD request per model, not per row.
    val updatesState by WhisperModelUpdates.state.collectAsStateWithLifecycle()
    val downloadState by WhisperModelDownloads.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { WhisperModelUpdates.check(context) }

    // A finished download invalidates both the on-disk state and the remote stamp.
    LaunchedEffect(downloadState) {
        if (downloadState is WhisperDownloadState.Completed ||
            downloadState is WhisperDownloadState.Failed
        ) {
            refreshKey++
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .animateContentSize()
        ) {
            // ── Header ──────────────────────────────────────────────────
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    Icons.Rounded.Mic,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Whisper Models",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                if (updatesState.checking) {
                    Text(
                        text = "Checking…",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    IconButton(
                        onClick = { WhisperModelUpdates.check(context, force = true) },
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = "Check for model updates",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Download a model for local audio transcription. One model handles all languages.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(16.dp))

            // ── Model rows ──────────────────────────────────────────────
            WhisperModelType.entries.forEach { modelType ->
                ModelRow(
                    modelType = modelType,
                    modelManager = modelManager,
                    refreshKey = refreshKey,
                    update = modelManager.updateState(
                        modelType,
                        updatesState.remoteFor(modelType),
                    ),
                    downloadState = downloadState,
                    onDownload = { type ->
                        if (type.isBundled) {
                            // Extraction from APK assets: fast, no service needed.
                            scope.launch {
                                modelManager.downloadModel(type) { }
                                refreshKey++
                            }
                        } else {
                            // Non-bundled models use the app-scoped transfer so the
                            // update survives leaving this screen.
                            WhisperDownloadService.start(context, type)
                        }
                    },
                    onDelete = { type ->
                        modelManager.deleteModel(type)
                        refreshKey++
                    },
                )
                if (modelType != WhisperModelType.entries.last()) {
                    Spacer(Modifier.height(12.dp))
                }
            }

            Spacer(Modifier.height(12.dp))
            SystemInfoFooter(modelManager = modelManager, refreshKey = refreshKey)

            updatesState.lastError?.let { error ->
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "$error — update status may be outdated.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

/**
 * Shows which whisper.cpp build is actually linked into the app plus the version of
 * each model currently on disk, so a version bump is verifiable at a glance.
 */
@Composable
private fun SystemInfoFooter(
    modelManager: WhisperModelManager,
    refreshKey: Int,
) {
    // Reading this from the compiled .so proves which source was linked, unlike a
    // constant that could be stale.
    val nativeVersion = remember(refreshKey) {
        runCatching { WhisperLib.nativeVersion() }.getOrDefault("unavailable")
    }
    val expected = WhisperModelManager.WHISPER_VERSION

    val modelSummary = remember(refreshKey, nativeVersion) {
        WhisperModelType.entries.joinToString(" · ") { type ->
            val installed = if (modelManager.isModelDownloaded(type)) {
                modelManager.installedVersion(type) ?: expected
            } else {
                null
            }
            when {
                installed == null && modelManager.isModelOutdated(type) -> "${type.displayName} outdated"
                installed == null -> "${type.displayName} —"
                installed == expected -> "${type.displayName} $installed"
                else -> "${type.displayName} $installed (update)"
            }
        }
    }

    Text(
        text = "Native whisper.cpp $nativeVersion · $modelSummary",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun ModelRow(
    modelType: WhisperModelType,
    modelManager: WhisperModelManager,
    refreshKey: Int,
    update: WhisperModelUpdate,
    downloadState: WhisperDownloadState,
    onDownload: (WhisperModelType) -> Unit,
    onDelete: (WhisperModelType) -> Unit,
) {
    val installedVersion = remember(refreshKey) { modelManager.installedVersion(modelType) }
    val targetVersion = WhisperModelManager.WHISPER_VERSION

    // Only one transfer can run at a time, and only non-bundled models are shown here.
    val isDownloading = !modelType.isBundled &&
        downloadState is WhisperDownloadState.Downloading
    val progress = (downloadState as? WhisperDownloadState.Downloading)?.progress ?: 0f
    val failure = (downloadState as? WhisperDownloadState.Failed)?.message

    val label = when (modelType) {
        WhisperModelType.TINY -> "Base"
        WhisperModelType.BASE -> "Pro (better quality)"
    }
    val sizeLabel = remember { modelType.sizeLabel }

    val hasUpdate = update is WhisperModelUpdate.Available

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = when {
            hasUpdate -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
            update is WhisperModelUpdate.UpToDate ->
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            else -> MaterialTheme.colorScheme.surfaceContainerHighest
        },
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = when (update) {
                            is WhisperModelUpdate.Available ->
                                if (update.libraryBumped) {
                                    "${modelType.displayName} · v${update.installedVersion ?: "?"} " +
                                        "installed · v$targetVersion available"
                                } else {
                                    "${modelType.displayName} · v${update.installedVersion} installed · " +
                                        "upstream model changed"
                                }
                            is WhisperModelUpdate.UpToDate ->
                                "${modelType.displayName} · v${installedVersion ?: targetVersion}"
                            WhisperModelUpdate.NotInstalled -> modelType.displayName
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                when {
                    isDownloading -> Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )

                    update is WhisperModelUpdate.UpToDate -> Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            "Ready",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        IconButton(
                            onClick = { onDelete(modelType) },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = "Delete model",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }

                    else -> FilledTonalButton(
                        onClick = { onDownload(modelType) },
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(
                            // An installed-but-stale model gets the "new release"
                            // glyph, so the prompt reads as an update, not an install.
                            imageVector = if (hasUpdate) {
                                Icons.Rounded.NewReleases
                            } else {
                                Icons.Rounded.Download
                            },
                            contentDescription = null,
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .size(16.dp),
                        )
                        Text(if (hasUpdate) "Update" else "Download")
                    }
                }
            }

            // Progress bar
            AnimatedVisibility(visible = isDownloading) {
                Column {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(
                            onClick = { WhisperModelDownloads.cancel() },
                            modifier = Modifier.height(28.dp),
                        ) {
                            Text(
                                "Cancel",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }

            // Explain an update before the user taps it, especially for the ~148 MB
            // Pro model where re-downloading costs real mobile data.
            AnimatedVisibility(visible = hasUpdate && !isDownloading) {
                val updateInfo = update as? WhisperModelUpdate.Available
                Column {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = when {
                            updateInfo == null -> ""
                            modelType.isBundled ->
                                "A newer model ships for whisper.cpp v$targetVersion and will " +
                                    "be extracted on update."
                            updateInfo.libraryBumped ->
                                "whisper.cpp v$targetVersion needs a matching model. Updating " +
                                    "re-downloads $sizeLabel."
                            else ->
                                "Upstream published new weights under the same name. Updating " +
                                    "re-downloads $sizeLabel."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            AnimatedVisibility(visible = failure != null) {
                Column {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = failure.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}
