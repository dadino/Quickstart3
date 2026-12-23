package com.dadino.quickstart3.core.tests

import com.dadino.quickstart3.core.RecordingTestStateUpdater
import com.dadino.quickstart3.core.RxJavaSchedulerConfigurator
import com.dadino.quickstart3.core.SetNumberEffectHandler
import com.dadino.quickstart3.core.TestEffects
import com.dadino.quickstart3.core.TestEvents
import com.dadino.quickstart3.core.TestState
import com.dadino.quickstart3.core.TestStateUpdater
import com.dadino.quickstart3.core.TestUtils.MAX_WAIT_TIME_FOR_OBSERVABLES
import com.dadino.quickstart3.core.components.BaseViewModel
import com.dadino.quickstart3.core.components.OnConnectCallback
import com.dadino.quickstart3.core.components.QuickLoop
import com.dadino.quickstart3.core.components.SideEffectHandler
import com.dadino.quickstart3.core.components.Updater
import com.dadino.quickstart3.core.entities.Start
import com.dadino.quickstart3.core.entities.VMStarter
import io.reactivex.plugins.RxJavaPlugins
import io.reactivex.schedulers.Schedulers
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors

/** What happens to the events that reach the loop while it starts. As in an app, it starts on a background thread, held here by a latch. */
class QuickLoopStartTests {

	private val backgroundThread = Executors.newSingleThreadExecutor()
	private val canStart = CountDownLatch(1)
	private var quickLoop: QuickLoop<TestState>? = null

	@Before
	fun setup() {
		RxJavaSchedulerConfigurator.prepareRxJava()
		RxJavaPlugins.setIoSchedulerHandler { Schedulers.from(backgroundThread) }
		backgroundThread.execute { canStart.await() }
	}

	@After
	fun tearDown() {
		canStart.countDown()
		quickLoop?.disconnect()
		RxJavaPlugins.setIoSchedulerHandler(null)
		backgroundThread.shutdown()
	}

	@Test
	fun eventsSentFromOnConnect_areReceivedInOrder() {
		val updater = RecordingTestStateUpdater()
		val loop = createLoop(updater) {
			quickLoop?.receiveEvent(TestEvents.Add1ToCounter)
			quickLoop?.receiveEvent(TestEvents.UnusedEvent)
		}

		canStart.countDown()

		waitUntil { updater.updateEvents.size == 2 }
		assertEquals(listOf(TestEvents.Add1ToCounter, TestEvents.UnusedEvent), updater.updateEvents)
		assertEquals(1, loop.currentState().counter)
	}

	@Test
	fun resultOfSynchronousStartEffect_isReceived() {
		val updater = object : TestStateUpdater() {
			override fun start() = Start.start(getInitialMainState(), effects = listOf(TestEffects.SetNumber(7)))
		}
		val loop = createLoop(updater)

		canStart.countDown()

		waitUntil { loop.currentState().number == 7 }
		assertEquals(7, loop.currentState().number)
	}

	@Test
	fun eventsSentBeforeTheStart_areReceivedAfterIt() {
		val updater = object : TestStateUpdater() {
			override fun start() = Start.start(TestState(counter = 10))
		}
		val loop = createLoop(updater)
		loop.receiveEvent(TestEvents.Add1ToCounter)

		canStart.countDown()

		waitUntil { loop.currentState().counter == 11 }
		assertEquals(11, loop.currentState().counter)
	}

	@Test
	fun eventsQueuedByVMStarter_areReceivedOnce() {
		val updater = RecordingTestStateUpdater()
		val viewModel = object : BaseViewModel<TestState>() {
			override fun updater(): Updater<TestState> = updater
			override fun getSideEffectHandlers(): List<SideEffectHandler> = listOf()
		}
		val starter = VMStarter { viewModel }
		starter.queueEvents(listOf(TestEvents.Add1ToCounter, TestEvents.Add1ToCounter))
		starter.viewModel

		canStart.countDown()

		waitUntil { viewModel.currentState().counter == 2 }
		assertEquals(2, updater.updateEvents.size)
		assertEquals(2, viewModel.currentState().counter)
	}

	private fun createLoop(updater: TestStateUpdater, onConnected: () -> Unit = {}): QuickLoop<TestState> =
		QuickLoop("testloop", updater, listOf(SetNumberEffectHandler()), object : OnConnectCallback {
			override fun onConnect() = onConnected()
		}).also { quickLoop = it }

	private fun waitUntil(condition: () -> Boolean) {
		val deadline = System.currentTimeMillis() + MAX_WAIT_TIME_FOR_OBSERVABLES
		while (!condition() && System.currentTimeMillis() < deadline) Thread.sleep(10)
	}
}
