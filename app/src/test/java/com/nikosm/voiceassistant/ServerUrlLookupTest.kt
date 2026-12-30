package com.nikosm.voiceassistant

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ServerUrlLookupTest {
    private fun keyed(url: String) = ServerConfig(
        name = "box",
        url = url,
        apiKey = "k",
        authType = AuthType.API_KEY,
    )

    @Test
    fun trailingSlashAndWhitespaceStillResolveTheServer() {
        val servers = listOf(keyed(" http://host:11434/ "))
        assertEquals("box", findServerByUrl(servers, "http://host:11434")?.name)
        assertEquals("box", findServerByUrl(servers, "http://host:11434/")?.name)
        assertEquals(
            "Bearer k",
            findServerByUrl(servers, "http://host:11434")?.let { suggestedRepliesAuthHeader(it) },
        )
    }

    @Test
    fun onlyTrailingSlashesAndSurroundingSpaceAreIgnored() {
        val servers = listOf(keyed("http://host:11434"))
        assertNull(findServerByUrl(servers, "http://host:11435"))
        assertNull(findServerByUrl(servers, "https://host:11434"))
        assertNull(findServerByUrl(servers, "http://host:11434/other"))
        assertNull(findServerByUrl(emptyList(), "http://host:11434"))
    }
}
