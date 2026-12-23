package com.dadino.quickstart3.sample.scenarios.classic

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.dadino.quickstart3.action.Action
import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.base.Operation
import com.dadino.quickstart3.contextformattable.asFormattable
import com.dadino.quickstart3.core.components.AttachedComponent
import com.dadino.quickstart3.core.components.EventTransformer
import com.dadino.quickstart3.core.components.SignalResponder
import com.dadino.quickstart3.core.components.StateRenderer
import com.dadino.quickstart3.core.entities.Signal
import com.dadino.quickstart3.core.entities.State
import com.dadino.quickstart3.core.entities.VMStarter
import com.dadino.quickstart3.core.fragments.BaseFragment
import com.dadino.quickstart3.sample.R
import com.dadino.quickstart3.ui.adapters.GenericAdapter
import com.dadino.quickstart3.ui.adapters.grid.setupAsGrid
import com.dadino.quickstart3.ui.utils.ExtendedSnackbar
import com.dadino.quickstart3.ui.widgets.LabeledTextView
import com.dadino.quickstart3.ui.widgets.LoadingSpinnerEvent
import com.jakewharton.rxbinding3.view.clicks
import org.koin.androidx.viewmodel.ext.android.viewModel

class ClassicFragment : BaseFragment() {

	private val classicViewModel: ClassicViewModel by viewModel()

	private val snackbar = ExtendedSnackbar()
	private lateinit var spinner: PersonSpinner
	private lateinit var selectedPerson: LabeledTextView
	private lateinit var grid: RecyclerView
	private var renderedOperation: Operation? = null

	override fun viewModels(): List<VMStarter> = listOf(VMStarter { classicViewModel })

	/** Components get states and signals first. What they do not handle reaches renderState and respondTo below. */
	override fun components(): List<AttachedComponent> = listOf(
		GridRenderer { grid.adapter as GenericAdapter },
		ResetSnackbarResponder(snackbar) { requireView() }
	)

	override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
		inflater.inflate(R.layout.fragment_classic, container, false)

	override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
		super.onViewCreated(view, savedInstanceState)
		spinner = view.findViewById(R.id.classic_spinner)
		selectedPerson = view.findViewById(R.id.classic_selected_person)
		grid = view.findViewById(R.id.classic_grid)
		grid.setupAsGrid(
			spanCountRes = R.integer.grid_span_size_all,
			verticalSpacing = R.dimen._8dp,
			horizontalSpacing = R.dimen._8dp
		)
		renderedOperation = null

		eventManager.eventTransformer = RetryTransformer()
		eventManager.attachEventSources(
			mapOf(
				"spinner" to spinner.interactionEvents(),
				"grid" to (grid.adapter as GenericAdapter).interactionEvents(),
				"reset" to view.findViewById<View>(R.id.classic_reset).clicks().map { ClassicEvent.OnResetClicked },
				"snackbar" to snackbar.interactionEvents()
			)
		)
	}

	override fun renderState(state: State) {
		if (state is ClassicState) render(state)
	}

	private fun render(state: ClassicState) {
		// setState replaces the adapter of the spinner, so call it only when there is something new to show
		if (state.loadOperation != renderedOperation) {
			renderedOperation = state.loadOperation
			spinner.setState(
				items = state.people,
				loading = state.loadOperation is Operation.InProgress,
				inError = state.loadOperation is Operation.Error
			)
			state.selectedPersonId?.let { spinner.selectedId = it }
		}
		selectedPerson.setValue(state.selectedPerson?.name)
	}
}

class GridRenderer(private val adapter: () -> GenericAdapter) : StateRenderer {

	override fun renderState(state: State): Boolean {
		if (state !is ClassicGridState) return false
		adapter().setItemsAsync(state.getListItems())
		return true
	}
}

class ResetSnackbarResponder(private val snackbar: ExtendedSnackbar, private val view: () -> View) : SignalResponder {

	override fun respondTo(signal: Signal): Boolean {
		if (signal !is ClassicSignal.GridReset) return false
		snackbar.showAsPrimary(
			view = view(),
			formattable = R.string.classic_grid_reset.asFormattable(),
			action = Action(id = R.id.classic_reset, text = R.string.classic_undo.asFormattable(), eventOnClick = OnUndoResetClicked),
			onHeightChange = {}
		)
		return true
	}
}

/** Translates the generic events of library widgets into those the updater knows. */
class RetryTransformer : EventTransformer(enableLogging = true) {

	override fun transform(event: Event): Event? = when (event) {
		is LoadingSpinnerEvent.OnRetryClicked -> ClassicEvent.OnReloadPeopleRequested
		else                                  -> null
	}
}
