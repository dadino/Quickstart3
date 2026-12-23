package com.dadino.quickstart3.sample.scenarios.checkout

import androidx.annotation.StringRes
import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.flow.FlowAdvancement
import com.dadino.quickstart3.flow.FlowStepWithAdvancements
import com.dadino.quickstart3.flow.FlowWithAdvancements
import com.dadino.quickstart3.sample.R

/** The steps opened so far: the last one is on screen. An empty flow is a closed flow. */
class CheckoutFlow(root: CheckoutStep, steps: List<CheckoutStep> = listOf(root)) :
	FlowWithAdvancements<CheckoutFlow, CheckoutState, CheckoutStep>(root, steps) {

	override fun getFlow() = this
	override fun updateFlowWithSteps(steps: List<CheckoutStep>) = CheckoutFlow(root, steps)
}

/**
 * Each step decides where an event leads. The event is offered to the current step first, then to those below it:
 * this is how the cart can handle OnCancelClicked for the whole flow.
 */
sealed class CheckoutStep(key: String, @StringRes val title: Int) : FlowStepWithAdvancements<CheckoutState>(key) {

	override fun onEvent(state: CheckoutState, event: Event): FlowAdvancement<CheckoutState>? =
		if (event is CheckoutEvent.OnBackClicked) FlowAdvancement.GoBackOneStep() else null

	data object Cart : CheckoutStep("cart", R.string.checkout_step_cart) {

		override fun getMetadata(state: CheckoutState?) = mapOf("items" to state?.itemCount.toString())

		override fun onEvent(state: CheckoutState, event: Event): FlowAdvancement<CheckoutState>? = when (event) {
			is CheckoutEvent.OnCartConfirmed  -> FlowAdvancement.GoToStep(Address)
			// Opens several steps at once: going back from the summary still passes through each of them
			is CheckoutEvent.OnExpressClicked -> FlowAdvancement.GoToStep(listOf(Address, Payment, Summary))
			is CheckoutEvent.OnCancelClicked  -> FlowAdvancement.ExitFlow()
			else                              -> super.onEvent(state, event)
		}
	}

	data object Address : CheckoutStep("address", R.string.checkout_step_address) {

		override fun onEvent(state: CheckoutState, event: Event): FlowAdvancement<CheckoutState>? = when (event) {
			is CheckoutEvent.OnAddressConfirmed -> if (state.isAddressValid) FlowAdvancement.GoToStep(Payment) else null
			else                                -> super.onEvent(state, event)
		}
	}

	data object Payment : CheckoutStep("payment", R.string.checkout_step_payment) {

		override fun onEvent(state: CheckoutState, event: Event): FlowAdvancement<CheckoutState>? = when (event) {
			is CheckoutEvent.OnPaymentConfirmed -> if (state.selectedPaymentId != null) FlowAdvancement.GoToStep(Summary) else null
			else                                -> super.onEvent(state, event)
		}
	}

	data object Summary : CheckoutStep("summary", R.string.checkout_step_summary) {

		override fun onEvent(state: CheckoutState, event: Event): FlowAdvancement<CheckoutState>? = when (event) {
			is CheckoutEvent.OnEditCartClicked    -> FlowAdvancement.GoToRoot()
			is CheckoutEvent.OnEditAddressClicked -> FlowAdvancement.GoBackToStep(Address)
			is CheckoutEvent.SetOrderPlaced       -> FlowAdvancement.GoToStep(Confirmed)
			else                                  -> super.onEvent(state, event)
		}
	}

	data object Confirmed : CheckoutStep("confirmed", R.string.checkout_step_confirmed) {

		/** Rewrites what lies behind this step: the order is placed, so going back must leave the flow. */
		override fun getAdvancementForBack(state: CheckoutState): FlowAdvancement<CheckoutState> = FlowAdvancement.ExitFlow()
	}
}
