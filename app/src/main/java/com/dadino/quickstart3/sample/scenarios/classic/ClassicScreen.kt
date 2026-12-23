package com.dadino.quickstart3.sample.scenarios.classic

import androidx.compose.runtime.Composable
import androidx.fragment.compose.AndroidFragment
import com.dadino.quickstart3.contextformattable.asFormattable
import com.dadino.quickstart3.sample.R
import com.dadino.quickstart3.sample.ui.ScenarioScaffold

@Composable
fun ClassicScreen(onBack: () -> Unit) {
	ScenarioScaffold(title = R.string.classic_title.asFormattable(), onBack = onBack) { modifier ->
		AndroidFragment<ClassicFragment>(modifier)
	}
}
