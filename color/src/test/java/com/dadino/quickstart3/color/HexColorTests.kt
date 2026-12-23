package com.dadino.quickstart3.color

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class HexColorTests {

	@Test
	fun leadingZeros_arePartOfTheColor() {
		assertEquals(0xFF00897B.toInt(), parseHexColor("#00897B"))
		assertEquals(0xFF000000.toInt(), parseHexColor("#000000"))
		assertEquals(0x00FFFFFF, parseHexColor("#00FFFFFF"))
	}

	@Test
	fun prefixAndCase_doNotMatter() {
		listOf("#8E24AA", "8E24AA", "0x8E24AA", "#8e24aa", "#FF8E24AA").forEach {
			assertEquals(it, 0xFF8E24AA.toInt(), parseHexColor(it))
		}
	}

	@Test
	fun invalidStrings_areRejected() {
		listOf("", "#FFF", "#GGGGGG", "red").forEach {
			assertThrows(it, IllegalArgumentException::class.java) { parseHexColor(it) }
		}
	}
}
