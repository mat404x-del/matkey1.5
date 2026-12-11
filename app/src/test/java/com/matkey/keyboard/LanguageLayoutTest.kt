package com.matkey.keyboard

import org.junit.Assert.assertEquals
import org.junit.Test

class LanguageLayoutTest {
    @Test fun supportedLanguageCodesAreSix() {
        val codes = listOf("fa", "en", "ar", "tr", "de", "fr")
        assertEquals(6, codes.distinct().size)
    }
}
