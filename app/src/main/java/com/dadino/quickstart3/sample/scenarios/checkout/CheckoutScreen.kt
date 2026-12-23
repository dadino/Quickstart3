package com.dadino.quickstart3.sample.scenarios.checkout

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.base.Operation
import com.dadino.quickstart3.contextformattable.asFormattable
import com.dadino.quickstart3.flow.AdvancementType
import com.dadino.quickstart3.flow.CloseFlow
import com.dadino.quickstart3.flow.PublishFlowChange
import com.dadino.quickstart3.icon.asIcon
import com.dadino.quickstart3.sample.R
import com.dadino.quickstart3.sample.quickloop.SignalEffect
import com.dadino.quickstart3.sample.quickloop.collectMainState
import com.dadino.quickstart3.sample.ui.FormattableText
import com.dadino.quickstart3.sample.ui.ScenarioScaffold
import com.dadino.quickstart3.sample.ui.SelectableRow
import com.dadino.quickstart3.sample.ui.rememberSnackbarPresenter
import com.dadino.quickstart3.ui.adapters.SelectionType
import org.koin.androidx.compose.koinViewModel

@Composable
fun CheckoutScreen(onClose: (Map<String, Any>) -> Unit, viewModel: CheckoutViewModel = koinViewModel()) {
	val state by viewModel.collectMainState()
	val onEvent: (Event) -> Unit = viewModel::receiveEvent

	// The flow tells whoever listens which steps are open, so something outside it could follow along
	var publishedSteps by rememberSaveable { mutableStateOf("") }
	val snackbar = rememberSnackbarPresenter()
	SignalEffect(viewModel) { signal ->
		when (signal) {
			is PublishFlowChange<*>      -> publishedSteps = signal.updatedFlowSteps.entries.joinToString(" › ") { (key, metadata) ->
				if (metadata.isEmpty()) key else "$key $metadata"
			}
			is CloseFlow                 -> onClose(signal.results)
			is CheckoutSignal.BackToCart -> snackbar.show(R.string.checkout_signal_back_to_cart.asFormattable())
		}
	}
	BackHandler { onEvent(CheckoutEvent.OnBackClicked) }

	val step = state.flow.getCurrentStep()
	ScenarioScaffold(
		title = (step?.title ?: R.string.checkout_title).asFormattable(),
		snackbar = snackbar,
		onBack = { onEvent(CheckoutEvent.OnBackClicked) }
	) { modifier ->
		Column(modifier) {
			Text(
				stringResource(R.string.checkout_published, publishedSteps),
				Modifier.padding(horizontal = 16.dp),
				style = MaterialTheme.typography.labelMedium,
				color = MaterialTheme.colorScheme.onSurfaceVariant
			)
			AnimatedContent(
				targetState = step,
				modifier = Modifier.weight(1f),
				transitionSpec = {
					val direction = if (state.lastAdvancement == AdvancementType.Enter) SlideDirection.Start else SlideDirection.End
					slideIntoContainer(direction) togetherWith slideOutOfContainer(direction)
				},
				label = "step"
			) { shownStep ->
				Column(
					Modifier
						.fillMaxSize()
						.verticalScroll(rememberScrollState())
						.padding(16.dp),
					verticalArrangement = Arrangement.spacedBy(16.dp)
				) {
					when (shownStep) {
						CheckoutStep.Cart      -> CartStep(state, onEvent)
						CheckoutStep.Address   -> AddressStep(state, onEvent)
						CheckoutStep.Payment   -> PaymentStep(state, onEvent)
						CheckoutStep.Summary   -> SummaryStep(state, onEvent)
						CheckoutStep.Confirmed -> ConfirmedStep(state, onEvent)
						null                   -> Unit
					}
				}
			}
		}
	}
}

@Composable
private fun ColumnScope.CartStep(state: CheckoutState, onEvent: (Event) -> Unit) {
	Row(
		Modifier.align(Alignment.CenterHorizontally),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(16.dp)
	) {
		FilledTonalIconButton(onClick = { onEvent(CheckoutEvent.OnItemCountChanged(state.itemCount - 1)) }) {
			R.drawable.ic_remove.asIcon().DrawnIcon(Modifier.size(24.dp), null, stringResource(R.string.checkout_remove_item))
		}
		Text(pluralStringResource(R.plurals.checkout_items, state.itemCount, state.itemCount), style = MaterialTheme.typography.headlineSmall)
		FilledTonalIconButton(onClick = { onEvent(CheckoutEvent.OnItemCountChanged(state.itemCount + 1)) }) {
			R.drawable.ic_add.asIcon().DrawnIcon(Modifier.size(24.dp), null, stringResource(R.string.checkout_add_item))
		}
	}
	StepButton(R.string.checkout_continue) { onEvent(CheckoutEvent.OnCartConfirmed) }
	OutlinedButton(onClick = { onEvent(CheckoutEvent.OnExpressClicked) }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.checkout_express)) }
	Explanation(R.string.checkout_express_explanation)
}

@Composable
private fun AddressStep(state: CheckoutState, onEvent: (Event) -> Unit) {
	OutlinedTextField(
		value = state.address,
		onValueChange = { onEvent(CheckoutEvent.OnAddressChanged(it)) },
		modifier = Modifier.fillMaxWidth(),
		label = { Text(stringResource(R.string.checkout_step_address)) },
		singleLine = true
	)
	StepButton(R.string.checkout_continue, enabled = state.isAddressValid) { onEvent(CheckoutEvent.OnAddressConfirmed) }
	CancelButton(onEvent)
}

@Composable
private fun PaymentStep(state: CheckoutState, onEvent: (Event) -> Unit) {
	if (state.loadPaymentsOperation is Operation.InProgress) LinearProgressIndicator(Modifier.fillMaxWidth())
	Column {
		state.paymentMethods.forEach { method ->
			SelectableRow(
				selectable = method,
				selected = method.getSelectionId() == state.selectedPaymentId,
				selectionType = SelectionType.SingleSelection,
				onClick = { onEvent(CheckoutEvent.OnPaymentSelected(method.getSelectionId())) }
			)
		}
	}
	StepButton(R.string.checkout_continue, enabled = state.selectedPaymentId != null) { onEvent(CheckoutEvent.OnPaymentConfirmed) }
	CancelButton(onEvent)
}

@Composable
private fun SummaryStep(state: CheckoutState, onEvent: (Event) -> Unit) {
	SummaryRow({ Text(pluralStringResource(R.plurals.checkout_items, state.itemCount, state.itemCount)) }) { onEvent(CheckoutEvent.OnEditCartClicked) }
	SummaryRow({ Text(state.address) }) { onEvent(CheckoutEvent.OnEditAddressClicked) }
	FormattableText(state.selectedPayment?.getMainText())
	Button(
		onClick = { onEvent(CheckoutEvent.OnPlaceOrderClicked) },
		modifier = Modifier.fillMaxWidth(),
		enabled = state.orderOperation !is Operation.InProgress
	) {
		if (state.orderOperation is Operation.InProgress) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
		else Text(stringResource(R.string.checkout_place_order))
	}
	Explanation(R.string.checkout_place_order_explanation)
	CancelButton(onEvent)
}

@Composable
private fun ConfirmedStep(state: CheckoutState, onEvent: (Event) -> Unit) {
	Text(stringResource(R.string.checkout_order_placed, state.orderId.orEmpty()), style = MaterialTheme.typography.headlineSmall)
	Explanation(R.string.checkout_confirmed_explanation)
	StepButton(R.string.checkout_finish) { onEvent(CheckoutEvent.OnBackClicked) }
}

@Composable
private fun SummaryRow(content: @Composable () -> Unit, onEdit: () -> Unit) {
	Row(verticalAlignment = Alignment.CenterVertically) {
		Column(Modifier.weight(1f)) { content() }
		TextButton(onClick = onEdit) { Text(stringResource(R.string.checkout_edit)) }
	}
}

@Composable
private fun StepButton(text: Int, enabled: Boolean = true, onClick: () -> Unit) {
	Button(onClick = onClick, modifier = Modifier.fillMaxWidth(), enabled = enabled) { Text(stringResource(text)) }
}

@Composable
private fun CancelButton(onEvent: (Event) -> Unit) {
	TextButton(onClick = { onEvent(CheckoutEvent.OnCancelClicked) }) { Text(stringResource(R.string.checkout_cancel)) }
}

@Composable
private fun Explanation(text: Int) {
	Text(stringResource(text), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
