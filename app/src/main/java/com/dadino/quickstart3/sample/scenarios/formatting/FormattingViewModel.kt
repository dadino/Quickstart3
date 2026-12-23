package com.dadino.quickstart3.sample.scenarios.formatting

import com.dadino.quickstart3.base.Event
import com.dadino.quickstart3.color.ColorStateListGenerator
import com.dadino.quickstart3.color.ContextColor
import com.dadino.quickstart3.color.SurfaceColor
import com.dadino.quickstart3.color.asIntColor
import com.dadino.quickstart3.color.asResColor
import com.dadino.quickstart3.color.colorOn
import com.dadino.quickstart3.core.components.BaseViewModel
import com.dadino.quickstart3.core.components.SideEffectHandler
import com.dadino.quickstart3.core.components.Updater
import com.dadino.quickstart3.core.entities.Next
import com.dadino.quickstart3.core.entities.Next.Companion.justState
import com.dadino.quickstart3.core.entities.Start
import com.dadino.quickstart3.sample.R
import java.util.Date

class FormattingViewModel : BaseViewModel<FormattingState>() {
	override fun updater(): Updater<FormattingState> = FormattingUpdater(Date())
	override fun getSideEffectHandlers(): List<SideEffectHandler> = emptyList()
}

class FormattingUpdater(private val today: Date) : Updater<FormattingState> {

	override fun getInitialMainState() = FormattingState(
		today = today,
		fixedColors = listOf(
			Sample("ContextColor.Res", R.color.sample_green.asResColor()),
			Sample("ContextColor.Integer", 0xFFD81B60.toInt().asIntColor()),
			Sample("ContextColor.OnSurface", SurfaceColor.SURFACE(muted = true).colorOn()),
			Sample("ContextColor.ColorStateList", ContextColor.ColorStateList(ColorStateListGenerator.createColorStateList(0xFFF4511E.toInt())))
		),
		surfaces = listOf(
			Sample("PRIMARY", SurfaceColor.PRIMARY()),
			Sample("PRIMARY_SURFACE", SurfaceColor.PRIMARY_SURFACE()),
			Sample("SECONDARY", SurfaceColor.SECONDARY()),
			Sample("SURFACE", SurfaceColor.SURFACE()),
			Sample("BACKGROUND", SurfaceColor.BACKGROUND()),
			Sample("ERROR", SurfaceColor.ERROR())
		)
	)

	override fun start(): Start<FormattingState> = Start.start(getInitialMainState())

	override fun update(previous: FormattingState, event: Event): Next<FormattingState>? = when (event) {
		is FormattingEvent.OnMoreClicked -> justState(previous.copy(quantity = previous.quantity + 1))
		is FormattingEvent.OnLessClicked -> justState(previous.copy(quantity = (previous.quantity - 1).coerceAtLeast(1)))
		else                             -> null
	}
}
