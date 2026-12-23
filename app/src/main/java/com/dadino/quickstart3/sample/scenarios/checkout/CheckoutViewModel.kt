package com.dadino.quickstart3.sample.scenarios.checkout

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.base.Operation
import com.dadino.quickstart3.contextformattable.asFormattable
import com.dadino.quickstart3.core.components.BaseViewModel
import com.dadino.quickstart3.core.components.RxSingleSideEffectHandler
import com.dadino.quickstart3.core.components.Updater
import com.dadino.quickstart3.core.entities.Next
import com.dadino.quickstart3.core.entities.Next.Companion.justEffect
import com.dadino.quickstart3.core.entities.Next.Companion.justState
import com.dadino.quickstart3.core.entities.SideEffect
import com.dadino.quickstart3.core.entities.Signal
import com.dadino.quickstart3.core.entities.Start
import com.dadino.quickstart3.flow.FlowAdvancement
import com.dadino.quickstart3.flow.FlowUpdaterWithAdvancements
import com.dadino.quickstart3.sample.R
import com.dadino.quickstart3.selectable.SimpleSelectable
import com.dadino.quickstart3.selectable.toId
import io.reactivex.Flowable
import java.util.concurrent.TimeUnit
import kotlin.random.Random

val CARD_ID = "card".toId()

class CheckoutViewModel : BaseViewModel<CheckoutState>() {
	override fun updater(): Updater<CheckoutState> = CheckoutUpdater()
	override fun getSideEffectHandlers() = listOf(LoadPaymentMethodsHandler(), PlaceOrderHandler())
}

class CheckoutUpdater : FlowUpdaterWithAdvancements<CheckoutFlow, CheckoutState, CheckoutStep> {

	override fun getInitialMainState() = CheckoutState()

	override fun start(): Start<CheckoutState> = Start.start(getInitialMainState())

	/** Changes the data. Where to go next is up to the steps, which see the state returned here. */
	override fun updateForFlow(previous: CheckoutState, event: Event): Next<CheckoutState>? = when (event) {
		is CheckoutEvent.OnItemCountChanged       -> justState(previous.copy(itemCount = event.count.coerceAtLeast(1)))
		is CheckoutEvent.OnExpressClicked         -> justState(previous.copy(address = "Piazza Maggiore 1, Bologna", selectedPaymentId = CARD_ID))
		is CheckoutEvent.OnAddressChanged         -> justState(previous.copy(address = event.address))
		is CheckoutEvent.OnPaymentSelected        -> justState(previous.copy(selectedPaymentId = event.id))
		is CheckoutEvent.OnPlaceOrderClicked      -> justEffect(CheckoutEffect.PlaceOrder)
		is CheckoutEvent.SetPaymentMethodsLoading -> justState(previous.copy(loadPaymentsOperation = Operation.inProgress()))
		is CheckoutEvent.SetPaymentMethods        -> justState(
			previous.copy(paymentMethods = event.methods, loadPaymentsOperation = Operation.done())
		)
		is CheckoutEvent.SetOrderInProgress       -> justState(previous.copy(orderOperation = Operation.inProgress()))
		is CheckoutEvent.SetOrderPlaced           -> justState(
			previous.copy(
				orderOperation = Operation.done(),
				orderId = event.orderId,
				resultOnCloseMap = mapOf("Order" to event.orderId, "Items" to previous.itemCount)
			)
		)
		else                                      -> null
	}

	/** Remembered so that the screen can slide in the right direction. */
	override fun getStateAfterAdvancement(state: CheckoutState, startingStep: CheckoutStep?, advancement: FlowAdvancement<CheckoutState>) =
		state.copy(lastAdvancement = advancement.advancementType)

	/** Load the payment methods when their step is opened, not before. */
	override fun getEffectsForAdvancement(
		state: CheckoutState,
		startingStep: CheckoutStep?,
		advancement: FlowAdvancement<CheckoutState>
	): List<SideEffect> {
		val opensPayment = advancement is FlowAdvancement.GoToStep<CheckoutState, *> && advancement.steps.any { it.key == CheckoutStep.Payment.key }
		return if (opensPayment && state.paymentMethods.isEmpty()) listOf(CheckoutEffect.LoadPaymentMethods) else emptyList()
	}

	override fun getSignalsForAdvancement(
		state: CheckoutState,
		startingStep: CheckoutStep?,
		advancement: FlowAdvancement<CheckoutState>
	): List<Signal> = if (advancement is FlowAdvancement.GoToRoot) listOf(CheckoutSignal.BackToCart) else emptyList()
}

class LoadPaymentMethodsHandler : RxSingleSideEffectHandler<CheckoutEffect.LoadPaymentMethods>(disposeOnNewEffect = true) {

	override fun checkClass(effect: SideEffect) = effect is CheckoutEffect.LoadPaymentMethods

	override fun effectToFlowable(effect: CheckoutEffect.LoadPaymentMethods): Flowable<Event> =
		Flowable.timer(1, TimeUnit.SECONDS)
			.map<Event> {
				CheckoutEvent.SetPaymentMethods(
					listOf(
						SimpleSelectable(CARD_ID, R.string.checkout_payment_card.asFormattable(), "•••• 4242".asFormattable()),
						SimpleSelectable("cash".toId(), R.string.checkout_payment_cash.asFormattable(), counterText = "+ € 2".asFormattable()),
						SimpleSelectable(
							id = "voucher".toId(),
							mainText = R.string.checkout_payment_voucher.asFormattable(),
							secondaryText = R.string.checkout_payment_voucher_disabled.asFormattable(),
							enabled = false
						)
					)
				)
			}
			.startWith(CheckoutEvent.SetPaymentMethodsLoading)
}

class PlaceOrderHandler : RxSingleSideEffectHandler<CheckoutEffect.PlaceOrder>(disposeOnNewEffect = true) {

	override fun checkClass(effect: SideEffect) = effect is CheckoutEffect.PlaceOrder

	override fun effectToFlowable(effect: CheckoutEffect.PlaceOrder): Flowable<Event> =
		Flowable.timer(3, TimeUnit.SECONDS)
			.map<Event> { CheckoutEvent.SetOrderPlaced("QS-${Random.nextInt(1000, 10000)}") }
			.startWith(CheckoutEvent.SetOrderInProgress)
}
