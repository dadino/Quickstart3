package com.dadino.quickstart3.contextformattable

import androidx.core.text.HtmlCompat
import org.junit.Assert.assertEquals
import org.junit.Test

class HtmlFormattableTests {

	@Test
	fun flags_areTheOnesRequested() {
		assertEquals(HtmlCompat.FROM_HTML_MODE_LEGACY, HtmlFormattable("<p>a</p>", HtmlCompat.FROM_HTML_MODE_LEGACY).getFlags())
	}

	@Test
	fun flags_areCompactByDefault() {
		assertEquals(HtmlCompat.FROM_HTML_MODE_COMPACT, HtmlFormattable("<p>a</p>").getFlags())
	}
}
