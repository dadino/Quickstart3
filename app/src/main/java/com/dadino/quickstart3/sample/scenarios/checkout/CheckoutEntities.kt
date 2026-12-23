package com.dadino.quickstart3.sample.scenarios.checkout

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.base.Operation
import com.dadino.quickstart3.core.entities.SideEffect
import com.dadino.quickstart3.core.entities.Signal
import com.dadino.quickstart3.flow.AdvancementType
import com.dadino.quickstart3.flow.FlowState
import com.dadino.quickstart3.selectable.Id
import com.dadino.quickstart3.selectable.SimpleSelectable
import com.dadino.quickstart3.selectable.find
import kotlin.reflect.KClass

data class CheckoutState(
	override val flow: CheckoutFlow = CheckoutFlow(CheckoutStep.Cart),
	/** Sent with the CloseFlow signal when the flow ends. */
	override val resultOnCloseMap: Map<String, Any> = emptyMap(),
	val itemCount: Int = 1,
	val address: String = "",
	val paymentMethods: List<SimpleSelectable> = emptyList(),
	val loadPaymentsOperation: Operation = Operation.idle(),
	val selectedPaymentId: Id? = null,
	val orderOperation: Operation = Operation.idle(),
	val orderId: String? = null,
	val lastAdvancement: AdvancementType = AdvancementType.Enter
) : FlowState<CheckoutFlow, CheckoutState, CheckoutStep>(flow, resultOnCloseMap) {

	val isAddressValid get() = address.isNotBlank()
	val selectedPayment get() = paymentMethods.find(selectedPaymentId)

	override fun getState() = this
	override fun updateWithFlow(flow: CheckoutFlow) = copy(flow = flow)

	/** While the order is being placed, nothing may move the flow. */
	override fun getEventsToSkip(): List<KClass<*>> =
		if (orderOperation is Operation.InProgress) listOf(
			CheckoutEvent.OnBackClicked::class,
			CheckoutEvent.OnCancelClicked::class,
			CheckoutEvent.OnEditCartClicked::class,
			CheckoutEvent.OnEditAddressClicked::class,
			CheckoutEvent.OnPlaceOrderClicked::class
		) else emptyList()
}

sealed class CheckoutEvent : Event() {
	data object OnBackClicked : CheckoutEvent()
	data object OnCancelClicked : CheckoutEvent()

	data class OnItemCountChanged(val count: Int) : CheckoutEvent()
	data object OnCartConfirmed : CheckoutEvent()
	data object OnExpressClicked : CheckoutEvent()

	data class OnAddressChanged(val address: String) : CheckoutEvent()
	data object OnAddressConfirmed : CheckoutEvent()

	data class OnPaymentSelected(val id: Id) : CheckoutEvent()
	data object OnPaymentConfirmed : CheckoutEvent()

	data object OnEditCartClicked : CheckoutEvent()
	data object OnEditAddressClicked : CheckoutEvent()
	data object OnPlaceOrderClicked : CheckoutEvent()

	data object SetPaymentMethodsLoading : CheckoutEvent()
	data class SetPaymentMethods(val methods: List<SimpleSelectable>) : CheckoutEvent()
	data object SetOrderInProgress : CheckoutEvent()
	data class SetOrderPlaced(val orderId: String) : CheckoutEvent()
}

sealed class CheckoutSignal : Signal() {
	data object BackToCart : CheckoutSignal()
}

sealed class CheckoutEffect : SideEffect() {
	data object LoadPaymentMethods : CheckoutEffect()
	data object PlaceOrder : CheckoutEffect()
}
