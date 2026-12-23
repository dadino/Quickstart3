package com.dadino.quickstart3.sample

import com.dadino.quickstart3.flow.CloseFlow
import com.dadino.quickstart3.flow.PublishFlowChange
import com.dadino.quickstart3.sample.scenarios.checkout.CheckoutEffect
import com.dadino.quickstart3.sample.scenarios.checkout.CheckoutEvent
import com.dadino.quickstart3.sample.scenarios.checkout.CheckoutUpdater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CheckoutUpdaterTests {

	private val flow = UpdaterRunner(CheckoutUpdater())

	private fun steps() = flow.state.flow.getStepsToPublish(flow.state).keys.toList()
	private fun closeSignal() = flow.signals.filterIsInstance<CloseFlow>().single()

	@Test
	fun confirmingTheCart_opensTheAddress_andPublishesTheSteps() {
		flow.send(CheckoutEvent.OnCartConfirmed)

		assertEquals(listOf("cart", "address"), steps())
		assertEquals(setOf("cart", "address"), flow.signals.filterIsInstance<PublishFlowChange<*>>().single().updatedFlowSteps.keys)
	}

	@Test
	fun confirmingAnEmptyAddress_doesNotMove() {
		flow.send(CheckoutEvent.OnCartConfirmed, CheckoutEvent.OnAddressConfirmed)

		assertEquals(listOf("cart", "address"), steps())
	}

	@Test
	fun openingThePayment_loadsTheMethods() {
		flow.send(CheckoutEvent.OnCartConfirmed, CheckoutEvent.OnAddressChanged("Somewhere"), CheckoutEvent.OnAddressConfirmed)

		assertEquals(listOf("cart", "address", "payment"), steps())
		assertEquals(listOf(CheckoutEffect.LoadPaymentMethods), flow.effects)
	}

	@Test
	fun express_opensAllTheSteps_andBackGoesThroughThem() {
		flow.send(CheckoutEvent.OnExpressClicked)
		assertEquals(listOf("cart", "address", "payment", "summary"), steps())

		flow.send(CheckoutEvent.OnBackClicked)
		assertEquals(listOf("cart", "address", "payment"), steps())
	}

	@Test
	fun editing_goesBackToTheStep() {
		flow.send(CheckoutEvent.OnExpressClicked, CheckoutEvent.OnEditAddressClicked)
		assertEquals(listOf("cart", "address"), steps())
	}

	@Test
	fun editingTheCart_goesBackToTheRoot() {
		flow.send(CheckoutEvent.OnExpressClicked, CheckoutEvent.OnEditCartClicked)
		assertEquals(listOf("cart"), steps())
	}

	@Test
	fun cancel_closesTheFlowFromAnyStep_withoutResults() {
		flow.send(CheckoutEvent.OnExpressClicked, CheckoutEvent.OnCancelClicked)

		assertTrue(steps().isEmpty())
		assertTrue(closeSignal().results.isEmpty())
	}

	@Test
	fun backFromTheCart_closesTheFlow() {
		flow.send(CheckoutEvent.OnBackClicked)

		assertTrue(closeSignal().results.isEmpty())
	}

	@Test
	fun whilePlacingTheOrder_theFlowDoesNotMove() {
		flow.send(CheckoutEvent.OnExpressClicked, CheckoutEvent.SetOrderInProgress)
		flow.send(CheckoutEvent.OnBackClicked, CheckoutEvent.OnCancelClicked, CheckoutEvent.OnEditCartClicked)

		assertEquals(listOf("cart", "address", "payment", "summary"), steps())
	}

	@Test
	fun backAfterTheOrder_closesTheFlow_withItsResults() {
		flow.send(CheckoutEvent.OnExpressClicked, CheckoutEvent.SetOrderInProgress, CheckoutEvent.SetOrderPlaced("QS-1"))
		assertEquals("confirmed", flow.state.flow.getCurrentStep()?.key)

		flow.send(CheckoutEvent.OnBackClicked)
		assertEquals(mapOf("Order" to "QS-1", "Items" to 1), closeSignal().results)
	}
}
