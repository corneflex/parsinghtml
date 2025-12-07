package com.corneflex.parsinghtml

import com.corneflex.htmlparser.fromHtml
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ComposeAppCommonTest {

    @Test
    fun testLibraryIntegration() {
        // Verify the library is properly integrated
        val html = "<b>Bold</b> text"
        val result = html.fromHtml()

        assertEquals("Bold text", result.text)
        assertTrue(result.spanStyles.isNotEmpty())
    }
}