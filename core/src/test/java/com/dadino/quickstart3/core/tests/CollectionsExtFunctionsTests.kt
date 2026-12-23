package com.dadino.quickstart3.core.tests

import com.dadino.quickstart3.core.utils.modifyElement
import org.junit.Assert.assertEquals
import org.junit.Test

class CollectionsExtFunctionsTests {

	private val list = listOf(1, 2, 3, 2)

	@Test
	fun modifyElement_replacesTheFirstMatch_andLeavesTheOriginalList() {
		assertEquals(listOf(1, 20, 3, 2), list.modifyElement(compare = { it == 2 }, change = { it * 10 }))
		assertEquals(listOf(1, 2, 3, 2), list)
	}

	@Test
	fun modifyElement_withoutMatches_returnsTheSameElements() {
		assertEquals(list, list.modifyElement(compare = { it == 9 }, change = { it * 10 }))
	}
}
