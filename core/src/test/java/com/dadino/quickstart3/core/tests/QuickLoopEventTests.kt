package com.dadino.quickstart3.core.tests

import com.dadino.quickstart3.core.RecordingTestStateUpdater
import com.dadino.quickstart3.core.RxJavaSchedulerConfigurator
import com.dadino.quickstart3.core.TestEvents
import com.dadino.quickstart3.core.TestState
import com.dadino.quickstart3.core.TestUtils.MAX_WAIT_TIME_FOR_OBSERVABLES
import com.dadino.quickstart3.core.components.OnConnectCallback
import com.dadino.quickstart3.core.components.QuickLoop
import com.dadino.quickstart3.core.entities.State
import io.reactivex.Observable
import io.reactivex.observers.BaseTestConsumer.TestWaitStrategy
import io.reactivex.observers.TestObserver
import org.junit.After
import org.junit.Assert
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

class QuickLoopEventTests {

	private lateinit var quickLoop: QuickLoop<TestState>
	private lateinit var updater: RecordingTestStateUpdater
	private lateinit var testObserver: TestObserver<in State>

	private val onConnectCallback = object : OnConnectCallback {
		override fun onConnect() {}
	}

	@Before
	fun setup() {
		RxJavaSchedulerConfigurator.prepareRxJava()

		updater = RecordingTestStateUpdater()

		quickLoop = QuickLoop("testloop", updater, listOf(), onConnectCallback)
		quickLoop.enableLogging = true
		testObserver = TestObserver()

		Thread.sleep(100)

		quickLoop.getStateFlow(TestState::class)
			.toObservable()
			.subscribe(testObserver)
	}

	@After
	fun tearDown() {
		testObserver.dispose()
		quickLoop.disconnect()
	}

	@Test
	fun sendEvent_eventReceived() {

		//WHEN
		quickLoop.receiveEvent(TestEvents.Add1ToCounter)
		quickLoop.receiveEvent(TestEvents.Add1ToCounter)

		//THEN
		testObserver.awaitCount(3, TestWaitStrategy.SLEEP_10MS, MAX_WAIT_TIME_FOR_OBSERVABLES)
		Assert.assertEquals(1, updater.startCount.get())
		Assert.assertEquals(listOf(TestEvents.Add1ToCounter, TestEvents.Add1ToCounter), updater.updateEvents)
	}

	@Test
	fun addEventSource_eventSourceAdded() {
		Assert.assertEquals(0, quickLoop.getEventSources().size())

	  quickLoop.attachEventSource("test", Observable.empty())

		Assert.assertEquals(1, quickLoop.getEventSources().size())
	}

	@Test
	fun newQuickLoop_hasState() {
		val quickLoop = QuickLoop("testloop", updater, listOf(), onConnectCallback)
		assertNotNull(quickLoop.currentState())
	}
}