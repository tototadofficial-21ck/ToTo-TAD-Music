package com.mochyy.mochymusic.ui.player

import com.mochyy.mochymusic.utils.VideoStreams
import org.junit.Assert.*
import org.junit.Test

class OfficialVideoLookupTest {
    @Test fun keepsCollaboratorsWhenSearchResultsReorderThem() {
        val requested = normalizedArtistNames("Singer A feat. Singer B & Singer C")
        val result = normalizedArtistNames("Singer C, Singer B, Singer A")
        assertEquals(setOf("Singer A", "Singer B", "Singer C"), requested.toSet())
        assertEquals(requested.toSet(), result.toSet())
    }

    @Test fun featuringIsASeparatorWithoutSplittingArtistNamePrefixes() {
        assertEquals(listOf("Feather", "Singer B"), normalizedArtistNames("Feather featuring Singer B"))
        assertEquals(emptyList<String>(), normalizedArtistNames(" , & "))
    }

    @Test fun absentStreamCanBeResolvedAfterATemporaryFailure() {
        val id = "retry-after-network-failure"
        assertFalse(YouTubeVideoUrlCache.contains(id))
        val video = video(id, System.currentTimeMillis() + 120_000L)
        YouTubeVideoUrlCache.put(id, video)
        assertTrue(YouTubeVideoUrlCache.contains(id))
        assertEquals(video, YouTubeVideoUrlCache.get(id))
    }

    @Test fun expiredStreamsMustBeResolvedAgain() {
        val id = "expired-stream"
        YouTubeVideoUrlCache.put(id, video(id, System.currentTimeMillis() - 120_000L))
        assertFalse(YouTubeVideoUrlCache.contains(id))
    }

    private fun video(id: String, expires: Long) = OfficialMusicVideo(
        id, VideoStreams(id, emptyList(), emptyMap(), expires, 180_000L),
    )
}
