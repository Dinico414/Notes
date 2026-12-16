package com.xenonware.notes

import com.xenonware.notes.util.audio.RemoteModelInfo
import com.xenonware.notes.util.audio.WhisperVersion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for the update-detection primitives.
 *
 * These cover the pure logic that decides whether a model needs refreshing; the
 * network probe and the filesystem are exercised separately by the app.
 */
class WhisperModelUpdateTest {

    // ── Version comparison ──────────────────────────────────────────────────

    @Test
    fun `version parts ignore the v prefix and dev suffix`() {
        assertEquals(listOf(1, 9, 6), WhisperVersion.parts("v1.9.6"))
        assertEquals(listOf(1, 9, 6), WhisperVersion.parts("1.9.6-dev"))
        assertEquals(listOf(1, 9, 5), WhisperVersion.parts(" 1.9.5 "))
    }

    @Test
    fun `newer patch version compares greater`() {
        assertTrue(WhisperVersion.isNewer("1.9.6", "1.9.5"))
        assertFalse(WhisperVersion.isNewer("1.9.5", "1.9.6"))
        assertFalse(WhisperVersion.isNewer("1.9.5", "1.9.5"))
    }

    @Test
    fun `minor and major bumps compare greater`() {
        assertTrue(WhisperVersion.isNewer("1.10.0", "1.9.9"))
        assertTrue(WhisperVersion.isNewer("2.0.0", "1.99.99"))
        assertFalse(WhisperVersion.isNewer("1.9.9", "1.10.0"))
    }

    @Test
    fun `numeric comparison is not lexical`() {
        // "1.10.0" must beat "1.9.0" even though '1' < '9' as characters.
        assertEquals(1, WhisperVersion.compare("1.10.0", "1.9.0").coerceIn(-1, 1))
    }

    @Test
    fun `missing components are treated as zero`() {
        assertEquals(0, WhisperVersion.compare("1.9", "1.9.0"))
        assertEquals(1, WhisperVersion.compare("1.9.1", "1.9").coerceIn(-1, 1))
    }

    // ── Remote identity ─────────────────────────────────────────────────────

    @Test
    fun `different etags mean the upstream file changed`() {
        val installed = RemoteModelInfo(eTag = "abc", contentLength = 148_000_000L)
        val served = RemoteModelInfo(eTag = "def", contentLength = 148_000_000L)

        assertTrue(served.differsFrom(installed))
    }

    @Test
    fun `identical etags mean no update`() {
        val installed = RemoteModelInfo(eTag = "abc", contentLength = 148_000_000L)
        val served = RemoteModelInfo(eTag = "abc", contentLength = 148_000_000L)

        assertFalse(served.differsFrom(installed))
    }

    @Test
    fun `a missing etag never reports a change`() {
        // REGRESSION GUARD. A HEAD request can succeed without an ETag; treating
        // that as "changed" would nag the user forever about a ~148 MB download.
        val installed = RemoteModelInfo(eTag = "abc", contentLength = 148_000_000L)

        assertFalse(RemoteModelInfo(eTag = null, contentLength = 148L).differsFrom(installed))
        assertFalse(installed.differsFrom(RemoteModelInfo(eTag = null, contentLength = 148L)))
        assertFalse(installed.differsFrom(null))
    }

    @Test
    fun `the first check without a recorded stamp is not an update`() {
        // Fresh installs have no .etag file yet. Reporting "changed" there would
        // mean every new user sees an update prompt for the model they just fetched.
        val served = RemoteModelInfo(eTag = "abc", contentLength = 148_000_000L)
        assertFalse(served.differsFrom(null))
    }
}
