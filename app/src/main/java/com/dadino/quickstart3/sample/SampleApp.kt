package com.dadino.quickstart3.sample

import android.app.Application
import com.dadino.quickstart3.color.ColorOnSurfaceProvider
import com.dadino.quickstart3.core.utils.QuickLogger
import com.dadino.quickstart3.sample.di.AppModule
import com.dadino.quickstart3.sample.inspector.LoopInspector
import com.dadino.quickstart3.sample.ui.SampleColorOnSurfaceRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class SampleApp : Application() {

	override fun onCreate() {
		super.onCreate()
		startKoin {
			androidContext(this@SampleApp)
			modules(AppModule.module)
		}

		// Every updater logs what enters and leaves it: one tree sends that to logcat, the other to the in-app inspector
		QuickLogger.enableLogging(true)
		if (BuildConfig.DEBUG) QuickLogger.plant(QuickLogger.DebugTree())
		QuickLogger.plant(LoopInspector.tree)

		// Without a repository, ContextColor.OnSurface (and so every icon with no explicit tint) is always white
		ColorOnSurfaceProvider.tintOnSurfaceRepository = SampleColorOnSurfaceRepository
	}
}
