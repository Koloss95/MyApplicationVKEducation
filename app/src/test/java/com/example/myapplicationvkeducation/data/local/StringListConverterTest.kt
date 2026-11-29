package com.example.myapplicationvkeducation.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

class StringListConverterTest {
    private val converter = StringListConverter()

    @Test
    fun linksWithSpecialCharactersSurviveRoundTrip() {
        val links = listOf(
            "https://example.org/image?q=one,two",
            "https://example.org/скриншот",
            "quote=\" and slash=\\"
        )
        assertEquals(links, converter.fromJson(converter.toJson(links)))
    }

    @Test
    fun emptyListSurvivesRoundTrip() {
        assertEquals(emptyList<String>(), converter.fromJson(converter.toJson(emptyList())))
    }
}
