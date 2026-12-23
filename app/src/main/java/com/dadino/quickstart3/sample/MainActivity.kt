package com.dadino.quickstart3.sample

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.dadino.quickstart3.sample.ui.SampleTheme

/** An AppCompatActivity because the classic views scenario hosts a Fragment and Material views. */
class MainActivity : AppCompatActivity() {

	override fun onCreate(savedInstanceState: Bundle?) {
		enableEdgeToEdge()
		super.onCreate(savedInstanceState)
		setContent {
			SampleTheme {
				SampleNavHost()
			}
		}
	}
}
