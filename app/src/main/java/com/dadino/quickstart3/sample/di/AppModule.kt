package com.dadino.quickstart3.sample.di

import com.dadino.quickstart3.core.components.ErrorHandler
import com.dadino.quickstart3.sample.launchpad.FlowResultRepository
import com.dadino.quickstart3.sample.launchpad.LaunchpadViewModel
import com.dadino.quickstart3.sample.scenarios.checkout.CheckoutViewModel
import com.dadino.quickstart3.sample.scenarios.classic.ClassicViewModel
import com.dadino.quickstart3.sample.scenarios.counter.CounterViewModel
import com.dadino.quickstart3.sample.scenarios.editor.EditorViewModel
import com.dadino.quickstart3.sample.scenarios.effects.EffectsViewModel
import com.dadino.quickstart3.sample.scenarios.effects.SampleErrorHandler
import com.dadino.quickstart3.sample.scenarios.formatting.FormattingViewModel
import com.dadino.quickstart3.sample.scenarios.lifecycle.LifecycleViewModel
import com.dadino.quickstart3.sample.scenarios.preferences.LastChangeRepository
import com.dadino.quickstart3.sample.scenarios.preferences.NicknameRepository
import com.dadino.quickstart3.sample.scenarios.preferences.NotificationsRepository
import com.dadino.quickstart3.sample.scenarios.preferences.PreferencesViewModel
import com.dadino.quickstart3.sample.scenarios.preferences.TextSizeRepository
import com.dadino.quickstart3.sample.scenarios.survey.SurveyViewModel
import com.dadino.quickstart3.sample.scenarios.tasks.TasksViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

object AppModule {
	val module: Module = module {
		singleOf(::FlowResultRepository)
		singleOf(::NotificationsRepository)
		singleOf(::TextSizeRepository)
		singleOf(::NicknameRepository)
		singleOf(::LastChangeRepository)
		singleOf(::SampleErrorHandler) { bind<ErrorHandler>() }

		viewModelOf(::LaunchpadViewModel)
		viewModelOf(::CounterViewModel)
		viewModelOf(::ClassicViewModel)
		viewModelOf(::TasksViewModel)
		viewModelOf(::FormattingViewModel)
		viewModelOf(::PreferencesViewModel)
		viewModelOf(::SurveyViewModel)
		viewModelOf(::CheckoutViewModel)
		viewModelOf(::EditorViewModel)
		viewModelOf(::LifecycleViewModel)
		viewModelOf(::EffectsViewModel)
	}
}
