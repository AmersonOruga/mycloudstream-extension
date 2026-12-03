package com.personal

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FilterUtilsTest {
    @Test
    fun `isEnglishDub accepts explicit dub labels`() {
        assertTrue(FilterUtils.isEnglishDub("Naruto (Dub)"))
        assertTrue(FilterUtils.isEnglishDub("Episode 1 - English Dub"))
        assertTrue(FilterUtils.isEnglishDub("One Piece [Dubbed]"))
    }

    @Test
    fun `isEnglishDub rejects subbed and raw labels`() {
        assertFalse(FilterUtils.isEnglishDub("Naruto (Sub)"))
        assertFalse(FilterUtils.isEnglishDub("Episode 1 - Subbed"))
        assertFalse(FilterUtils.isEnglishDub("One Piece RAW"))
        assertFalse(FilterUtils.isEnglishDub(""))
    }

    @Test
    fun `isEnglishOnly rejects non-english tags`() {
        assertTrue(FilterUtils.isEnglishOnly("Inception (2010)"))
        assertFalse(FilterUtils.isEnglishOnly("Inception (German)"))
        assertFalse(FilterUtils.isEnglishOnly("Movie [Hindi]"))
    }
}
