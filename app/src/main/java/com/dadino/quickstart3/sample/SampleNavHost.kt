package com.dadino.quickstart3.sample

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dadino.quickstart3.sample.launchpad.FlowResultRepository
import com.dadino.quickstart3.sample.launchpad.LaunchpadScreen
import com.dadino.quickstart3.sample.launchpad.Scenario
import com.dadino.quickstart3.sample.scenarios.checkout.CheckoutScreen
import com.dadino.quickstart3.sample.scenarios.classic.ClassicScreen
import com.dadino.quickstart3.sample.scenarios.counter.CounterScreen
import com.dadino.quickstart3.sample.scenarios.editor.EditorScreen
import com.dadino.quickstart3.sample.scenarios.effects.EffectsScreen
import com.dadino.quickstart3.sample.scenarios.formatting.FormattingScreen
import com.dadino.quickstart3.sample.scenarios.lifecycle.LifecycleScreen
import com.dadino.quickstart3.sample.scenarios.preferences.PreferencesScreen
import com.dadino.quickstart3.sample.scenarios.survey.SurveyScreen
import com.dadino.quickstart3.sample.scenarios.tasks.TasksScreen
import org.koin.compose.koinInject

private const val LAUNCHPAD = "launchpad"

@Composable
fun SampleNavHost(flowResults: FlowResultRepository = koinInject()) {
	val navController = rememberNavController()
	val onBack: () -> Unit = { navController.popBackStack(LAUNCHPAD, inclusive = false) }

	NavHost(navController, startDestination = LAUNCHPAD) {
		composable(LAUNCHPAD) {
			LaunchpadScreen(onOpenScenario = { navController.navigate(it.name) { launchSingleTop = true } })
		}
		Scenario.entries.forEach { scenario ->
			composable(scenario.name) {
				ScenarioScreen(scenario, onBack, onClose = { results ->
					flowResults.publish(scenario, results)
					onBack()
				})
			}
		}
	}
}

@Composable
private fun ScenarioScreen(scenario: Scenario, onBack: () -> Unit, onClose: (Map<String, Any>) -> Unit) = when (scenario) {
	Scenario.Counter     -> CounterScreen(onBack)
	Scenario.Classic     -> ClassicScreen(onBack)
	Scenario.Effects     -> EffectsScreen(onBack)
	Scenario.Lifecycle   -> LifecycleScreen(onBack)
	Scenario.Editor      -> EditorScreen(onBack)
	Scenario.Checkout    -> CheckoutScreen(onClose = onClose)
	Scenario.Survey      -> SurveyScreen(onClose = onClose)
	Scenario.Preferences -> PreferencesScreen(onBack)
	Scenario.Formatting  -> FormattingScreen(onBack)
	Scenario.Tasks       -> TasksScreen(onBack)
}
