package org.readium.adapter.exoplayer.audio

import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlaybackException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.readium.navigator.media.audio.AudioEngine
import org.readium.r2.shared.ExperimentalReadiumApi
import org.robolectric.RobolectricTestRunner

// ExoPlaybackException's constructor calls android.text.TextUtils.
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalReadiumApi::class)
@androidx.annotation.OptIn(UnstableApi::class)
class EngineStateTest {

    private data class TestError(val from: ExoPlaybackException) : AudioEngine.Error {
        override val message: String = "test"
        override val cause: org.readium.r2.shared.util.Error? = null
    }

    private val toError: (ExoPlaybackException) -> AudioEngine.Error = { TestError(it) }

    private fun failureError(state: AudioEngine.State): ExoPlaybackException {
        assertTrue("expected Failure, got $state", state is AudioEngine.State.Failure)
        return ((state as AudioEngine.State.Failure).error as TestError).from
    }

    @Test
    fun `ready, buffering and ended map to their states`() {
        assertEquals(AudioEngine.State.Ready, engineState(Player.STATE_READY, null, toError))
        assertEquals(AudioEngine.State.Buffering, engineState(Player.STATE_BUFFERING, null, toError))
        assertEquals(AudioEngine.State.Ended, engineState(Player.STATE_ENDED, null, toError))
    }

    @Test
    fun `an idle player with an error fails with that error`() {
        val error = ExoPlaybackException.createForUnexpected(
            IllegalStateException("stuck"),
            PlaybackException.ERROR_CODE_TIMEOUT
        )
        assertTrue(failureError(engineState(Player.STATE_IDLE, error, toError)) === error)
    }

    // Media3 can report STATE_IDLE with no error: after stopInternal(error) on the
    // application thread, the playback thread's acknowledgement replaces the
    // PlaybackInfo with its own, whose error is null.
    @Test
    fun `an idle player with no error fails and does not throw`() {
        val error = failureError(engineState(Player.STATE_IDLE, null, toError))
        assertEquals(PlaybackException.ERROR_CODE_UNSPECIFIED, error.errorCode)
    }
}
