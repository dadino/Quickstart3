package com.dadino.quickstart3.sample.scenarios.formatting

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.color.ContextColor
import com.dadino.quickstart3.color.SurfaceColor
import com.dadino.quickstart3.color.asHexColor
import com.dadino.quickstart3.contextformattable.ContextFormattable
import com.dadino.quickstart3.contextformattable.DateRangeFormattable
import com.dadino.quickstart3.contextformattable.DotListFormattable
import com.dadino.quickstart3.contextformattable.ExtendedPluralFormattable
import com.dadino.quickstart3.contextformattable.ExtendedResFormattable
import com.dadino.quickstart3.contextformattable.ListFormattable
import com.dadino.quickstart3.contextformattable.MapFormattable
import com.dadino.quickstart3.contextformattable.ResFormattable
import com.dadino.quickstart3.contextformattable.asFormattable
import com.dadino.quickstart3.contextformattable.asHtmlFormattable
import com.dadino.quickstart3.core.entities.State
import com.dadino.quickstart3.sample.R
import java.util.Date
import java.util.concurrent.TimeUnit

/** [type] names the class that produces the sample. */
data class Sample<T>(val type: String, val value: T)

/** No Context anywhere: texts, plurals and colors are resolved by the view, in its own language and theme. */
data class FormattingState(
	val today: Date,
	val fixedColors: List<Sample<ContextColor>>,
	val surfaces: List<Sample<SurfaceColor>>,
	val quantity: Int = 1
) : State {

	val isCompleted get() = quantity >= COMPLETE_QUANTITY

	private val arrival get() = Date(today.time + TimeUnit.DAYS.toMillis(quantity.toLong()))
	private val parcels get() = R.plurals.formatting_parcels.asFormattable(quantity)
	private val status get() = (if (isCompleted) R.string.formatting_status_full else R.string.formatting_status_open).asFormattable()

	/** The first one changes with the quantity. */
	val colors: List<Sample<ContextColor>>
		get() = listOf(Sample("ContextColor.Hex", HEX_COLORS[(quantity - 1) % HEX_COLORS.size].asHexColor())) + fixedColors

	val texts: List<Sample<ContextFormattable>>
		get() = listOf(
			Sample("StringFormattable", "Quickstart3".asFormattable()),
			Sample("ResFormattable", ResFormattable(R.string.formatting_van, quantity, COMPLETE_QUANTITY)),
			Sample("PluralFormattable", parcels),
			Sample("ExtendedResFormattable", ExtendedResFormattable(R.string.formatting_delivery, parcels, arrival.asFormattable("EEEE d MMMM"))),
			Sample("ExtendedPluralFormattable", ExtendedPluralFormattable(R.plurals.formatting_parcels_status, quantity, status)),
			Sample("DateFormattable", today.asFormattable()),
			Sample("DateRangeFormattable", DateRangeFormattable(today, arrival)),
			Sample("DotListFormattable", DotListFormattable(parcels, null, status)),
			Sample("ListFormattable", ListFormattable(" → ".asFormattable(), "Bologna".asFormattable(), "Milano".asFormattable(), "Torino".asFormattable())),
			Sample(
				"MapFormattable",
				MapFormattable(mapOf(R.string.formatting_key_load.asFormattable() to parcels, R.string.formatting_key_status.asFormattable() to status))
			)
		)

	val html: ContextFormattable get() = "<b>$quantity</b> of <i>$COMPLETE_QUANTITY</i> parcels <u>loaded</u>".asHtmlFormattable()

	companion object {
		const val COMPLETE_QUANTITY = 5
		private val HEX_COLORS = listOf("#8E24AA", "#D81B60", "#00897B")
	}
}

sealed class FormattingEvent : Event() {
	data object OnMoreClicked : FormattingEvent()
	data object OnLessClicked : FormattingEvent()
}
