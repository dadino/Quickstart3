# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

Quickstart3 is an Android library (Kotlin, RxJava 2) providing a unidirectional-data-flow / MVI architecture (`QuickLoop`) plus UI helpers. It is published to Maven Central under `io.github.dadino.quickstart3:<module>`. The `app` module is only a sample app exercising the library.

## Commands

```bash
./gradlew assembleDebug                      # build all modules
./gradlew :core:testDebugUnitTest            # core unit tests
./gradlew :app:testDebugUnitTest             # sample updater tests (flows, decorators, task tree)
./gradlew :core:testDebugUnitTest --tests "com.dadino.quickstart3.core.tests.QuickLoopStateTests"
./gradlew :core:testDebugUnitTest --tests "*QuickLoopStateTests.sendEvent_updateState"
./gradlew publishToMavenLocal                # local publish for testing in consumer apps
./gradlew publishAndReleaseToMavenCentral    # release (needs signing + Central credentials)
```

JDK 21 toolchain; Gradle 9.6, AGP 9.5 (built-in Kotlin: do not apply `kotlin-android`); compileSdk 37.2, targetSdk 36, minSdk 26.

## Versioning / release convention

The library version lives in the root `build.gradle` `ext` block (`versionCode`, `versionName`) and is applied to every published module via `scripts/vannitech-mavencentral.gradle`. The artifact id is the module name.

Shared module configuration lives in `scripts/`: `android-common.gradle` (SDK levels, Java/Kotlin toolchain, release build type; used by all modules) and `android-library.gradle` (library plugin + common + publishing). A library's `build.gradle` applies the latter and declares only its namespace, extra plugins and dependencies.

Release commits bump both values and use the message format `vX.Y.Z (code) - add: ... - fix: ... - remove: ...`.

## Module layout (dependency direction)

- `log` → `QuickLogger` (note: package is `com.dadino.quickstart3.core.utils` despite the module name)
- `base` → `Event`, `Optional`, `Operation`, lifecycle events (`InitializeState`, `NoOpEvent`, `LifecycleEvent`)
- `contextformattable` → `ContextFormattable`: deferred, Context-resolved strings (res, plurals, dates, html, lists)
- `core` (api: base, contextformattable) → the QuickLoop architecture, `BaseActivity`/`BaseFragment`s, pref repositories
- `flow` → multi-step flows (`Flow`, `FlowStep`, `FlowUpdater*`) built on core `Updater`s
- `icon`, `color`, `selectable`, `action` → small value-type modules (`Icon`/`ContextDrawable`, `ContextColor`, `Selectable`/`Id`, `Action`)
- `ui` → RecyclerView adapters (`BaseListAdapter`, `ListItem`, `ListItemMetadata`, `GenericDiffUtils`, grid helpers), widgets, `Indent`
- `app` → Compose sample. `launchpad/` lists the scenarios in the `Scenario` enum; each `scenarios/<name>/` has Entities, ViewModel + Updater, handlers and Screen, and is the reference example for its topic (`counter` = basics, `effects`, `lifecycle`, `editor` = decorators, `checkout` = flow with advancements, `survey` = flow with step generation, `preferences`, `formatting`, `tasks` = `ListItem`/`Indent`, `classic` = Fragment and RecyclerView). To add one: enum entry, `SampleNavHost` branch, `AppModule` declaration. `quickloop/QuickLoopCompose.kt` connects a `BaseViewModel` to Compose; it is sample code, not library API

## Core architecture (QuickLoop)

`core/components/QuickLoop.kt` is the heart. Data flow:

1. `Event`s arrive via `receiveEvent` or attached event sources (`attachEventSource`, side-effect output). The stream always starts with `InitializeState`; `NoOpEvent` is filtered.
2. The `Updater<STATE>` returns `Next<STATE>` (`justState`, `justEffect`, `justSignal`, `noChanges`, …); the first event yields `Start<STATE>` from `updater.start()`. After `Start`, `canReceiveEvents` flips true and `OnConnectCallback` fires.
3. **State**: main state plus optional **sub-states**, each in its own `BehaviorRelay` keyed by `KClass`. Sub-states are declared in `Updater.getInitialSubStates()` and emitted from `State.getStatesToPropagate(isInitialization, previous)` — a sub-state class not registered initially is silently dropped.
4. **Signals**: one-shot messages to the view; buffered while there are no subscribers and flushed on first subscribe.
5. **SideEffects**: dispatched to the first `SideEffectHandler` that claims them (`SingleSideEffectHandler`, `RxSingleSideEffectHandler`, keyed disposables, `disposeOnNewEffect`). Their output is fed back as Events. An unclaimed effect throws `SideEffectNotHandledException`.

`BaseViewModel<STATE>` wraps a lazy `QuickLoop`; subclasses implement `updater()` and `getSideEffectHandlers()`, and opt into lifecycle events with `wantOnXxxEvent()`.

**Decorators** (replaced the older behavior-changing interfaces): `BaseViewModel(decorators = listOf(ViewModelDecorator))` — each decorator adds side-effect handlers and `UpdaterDecorator`s. `DecoratedUpdater` runs the main updater then all decorators, accumulating state/effects/signals; decorators can `skipEventEvaluation` or `evaluateOnlyOnNullOrNoChanges` (second pass, only when nothing else produced output). It returns `null` if no updater handled the event.

**View side**: `BaseActivity`/`BaseFragment` own an `EventManager` and `AttachedComponentController`; override `viewModels(): List<VMStarter>`, `renderState(state)`, `respondTo(signal)`. `VMStarter` lazily creates the VM and queues events until the loop is connected. Views emit events via `InteractionEventSource`.

## Tests

Tests are in `core/src/test` and drive `QuickLoop` directly with `TestEntities.kt` (`TestState`, `TestStateUpdater`, `TestEvents`). Call `RxJavaSchedulerConfigurator.prepareRxJava()` in setup; tests rely on short sleeps / `MAX_WAIT_TIME_FOR_OBSERVABLES` because the loop runs async.

`app/src/test` drives the sample updaters without a loop through `UpdaterRunner`.

## Conventions

- Kotlin sources are indented with tabs.
- `templates/QuickstartVM` is an Android Studio file template for generating a ViewModel/Updater/entities skeleton (copied into Android Studio's templates dir, not used by the build).
