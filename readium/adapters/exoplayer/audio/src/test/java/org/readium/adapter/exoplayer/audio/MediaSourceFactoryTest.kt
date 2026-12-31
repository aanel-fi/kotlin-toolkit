/*
 * Copyright 2026 Readium Foundation. All rights reserved.
 * Use of this source code is governed by the BSD-style license
 * available in the top-level LICENSE file of the project.
 */

@file:OptIn(ExperimentalReadiumApi::class)

package org.readium.adapter.exoplayer.audio

import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.MediaSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.readium.navigator.media.common.DefaultMediaMetadataProvider
import org.readium.r2.shared.ExperimentalReadiumApi
import org.readium.r2.shared.publication.Href
import org.readium.r2.shared.publication.Link
import org.readium.r2.shared.publication.LocalizedString
import org.readium.r2.shared.publication.Locator
import org.readium.r2.shared.publication.Manifest
import org.readium.r2.shared.publication.Metadata
import org.readium.r2.shared.publication.Publication
import org.readium.r2.shared.util.Url
import org.readium.r2.shared.util.mediatype.MediaType
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
@androidx.annotation.OptIn(UnstableApi::class)
class MediaSourceFactoryTest {

    private class RecordingFactory(
        private val base: MediaSource.Factory = DefaultMediaSourceFactory(DefaultHttpDataSource.Factory()),
    ) : MediaSource.Factory by base {
        val urls = mutableListOf<String>()

        override fun createMediaSource(mediaItem: MediaItem): MediaSource {
            urls += mediaItem.localConfiguration!!.uri.toString()
            return base.createMediaSource(mediaItem)
        }
    }

    @Test
    fun `the given factory makes the source of every reading order item`() {
        val tracks = listOf("https://example.com/1.mp3", "https://example.com/2.mp3")
        val publication = Publication(
            Manifest(
                metadata = Metadata(localizedTitle = LocalizedString("Title")),
                readingOrder = tracks.map { Link(href = Href(it)!!, mediaType = MediaType.MP3) }
            )
        )
        val factory = RecordingFactory()
        val provider = ExoPlayerEngineProvider(
            RuntimeEnvironment.getApplication(),
            // With a cover address the metadata is ready at once: no cover is decoded.
            metadataProvider = DefaultMediaMetadataProvider(cover = Uri.EMPTY),
            mediaSourceFactory = factory
        )

        // The items are handed to the factory before the engine suspends to prepare the player.
        val scope = CoroutineScope(Dispatchers.Unconfined)
        scope.launch {
            provider.createEngine(
                publication,
                Locator(href = Url(tracks.first())!!, mediaType = MediaType.MP3),
                ExoPlayerPreferences()
            )
        }
        scope.cancel()

        assertEquals(tracks, factory.urls)
    }
}
