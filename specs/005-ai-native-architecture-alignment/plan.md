# Implementation Plan: 005 AI-native 架构对齐

**Branch**: `005-ai-native-architecture-alignment` | **Date**: 2026-04-16 | **Spec**: `specs/005-ai-native-architecture-alignment/spec.md`
**Input**: Feature specification from `specs/005-ai-native-architecture-alignment/spec.md`

## Summary

This plan keeps `005` strictly bounded to the first implementation slice: `HomeScreen` plus `MainViewModel`.
The goal is to make the Home path easier for future AI and human contributors to change safely by clarifying
layer ownership, keeping UI state-driven, and pushing non-trivial logic out of composables without opening an
app-wide refactor. `ResultScreen` remains optional later, repository cleanup beyond the Home boundary stays
deferred unless the slice proves impossible without it, and future KMP work is limited to documenting seam
candidates rather than extracting anything now.

## Technical Context

**Language/Version**: Kotlin on Android, Java 11 compatibility, Jetpack Compose UI  
**Primary Dependencies**: AndroidX Activity Compose, Material 3, Lifecycle/ViewModel, Kotlin coroutines `StateFlow`  
**Storage**: `SharedPreferences` through `SharedPrefsHistoryDataSource` and `HistoryRepository`  
**Testing**: JUnit4 unit tests in `app/src/test`; compile verification via `.specify/extensions/compile/scripts/bash/verify-compile.sh` and `./gradlew :app:compileDebugKotlin`  
**Target Platform**: Android app, `minSdk 28`, `targetSdk 36`  
**Project Type**: Single-module Android mobile app (`:app`)  
**Performance Goals**: Preserve current Home start clarity and avoid adding extra steps or noticeable latency to the Home → PreStart transition  
**Constraints**: No product code changes in this planning step; first implementation slice limited to `HomeScreen` + `MainViewModel`; `ResultScreen` optional later; no app-wide refactor; no new dependency unless unavoidable; no shared-module or KMP extraction work; keep visible UX behavior aligned with frozen `004` baseline  
**Scale/Scope**: Existing MVP has five user-facing areas, but this increment plans only one bounded slice: Home screen rendering, Home screen state ownership, and adjacent validation around the current `MainViewModel`

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- [x] This plan strengthens the core hypothesis that users will keep returning to daily training, not merely feature completeness.
- [x] The increment contains exactly one core loop from entry to completion to result to retained evidence; any extra mode is explicitly deferred.
- [x] The entry/home flow still lets a new user know how to start within 10 seconds.
- [x] Non-core capabilities such as auth, community, leaderboard, subscription, monetization, or decorative systems are explicitly excluded unless the spec proves they are necessary.
- [x] The technical approach is the smallest runnable solution for the current phase, with no premature abstractions added for hypothetical future work.
- [x] Every planned deliverable names the core user goal it serves and the validation method that will prove it matters.
- [x] Each phase defines explicit exclusions and measurable acceptance criteria.

Post-design re-check: still passes. The design keeps the current MVP loop intact, documents only a Home-specific architecture slice, and defers broader cleanup.

## Project Structure

### Documentation (this feature)

```text
specs/005-ai-native-architecture-alignment/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── home-slice-boundary.md
└── tasks.md             # Not created in this step
```

### Source Code (repository root)

```text
app/src/main/java/com/andychen/focus_lite/
├── MainActivity.kt
├── data/history/
│   ├── HistoryRepository.kt
│   └── SharedPrefsHistoryDataSource.kt
├── model/
│   ├── SchulteSession.kt
│   ├── StroopSession.kt
│   └── TrainingResult.kt
└── ui/
    ├── FocusLiteApp.kt
    ├── MainViewModel.kt
    ├── MainViewModelFactory.kt
    ├── home/
    │   ├── HomeScreen.kt
    │   └── HomeUiState.kt
    ├── prestart/PreStartScreen.kt
    ├── result/ResultScreen.kt
    ├── schulte/SchulteScreen.kt
    └── stroop/StroopScreen.kt

app/src/test/java/com/andychen/focus_lite/
├── MainViewModelHistoryTest.kt
├── MainViewModelResultTest.kt
├── MainViewModelStroopTest.kt
└── MainViewModelTrainingTest.kt
```

**Structure Decision**: Keep the existing single-module Android structure. The first implementation slice should concentrate only on `ui/home/*` and `ui/MainViewModel.kt`. Repository, other screens, and app-shell redesign are explicitly not part of this slice. If compile work reveals shell coupling, stop and re-plan rather than silently widening the implementation surface.

## Architecture Placement

### `HomeScreen` owns

- Rendering prepared Home state only
- Layout, typography, spacing, and lightweight presentation formatting that does not change product rules
- Forwarding Home user intents such as “start Schulte” and “start Stroop”
- Showing recent history summaries from already-prepared state

### `HomeScreen` does not own

- Repository reads or writes
- Navigation decisions beyond emitting user intent callbacks
- Business rules for whether and how Home refreshes after training completion
- Hidden state machines or cross-screen cleanup logic

### `MainViewModel` owns

- Screen-state ownership for the Home slice
- Translating repository/domain data into Home-facing UI state
- Handling Home entry intents and producing the next destination/state transition
- Refreshing Home state after training-side effects already complete elsewhere
- Keeping Home-related logic explicit, testable, and independent from Compose rendering

### `MainViewModel` does not own in this slice

- App-wide ViewModel splitting
- Rewriting all screen navigation structure
- Result-screen behavior changes
- Storage implementation replacement

### Outside this slice

- `HistoryRepository` and `SharedPrefsHistoryDataSource` remain current persistence boundaries
- `FocusLiteApp`, `MainActivity`, and `MainViewModelFactory` stay untouched in the first slice
- `PreStartScreen`, `SchulteScreen`, `StroopScreen`, and `ResultScreen` remain behaviorally unchanged
- Any cleanup of repository-to-UI leakage that requires broader API redesign is deferred unless the bounded Home slice cannot be made clear without it

## Incremental Change Strategy

### Smallest Safe Change Set

1. Clarify the Home boundary contract in docs first, using the current `HomeScreen` and `MainViewModel` as the only required implementation target.
2. Keep `HomeScreen` presentation-oriented by identifying which formatting stays as trivial display logic and which logic should instead move behind `MainViewModel` state preparation.
3. Reshape `MainViewModel` only around Home concerns: Home state production, Home refresh, and Home intent handling.
4. If Home/MainViewModel work exposes shell coupling, stop and re-evaluate scope before touching non-Home files.

### Explicit Avoidances

- Do not pull `ResultScreen` into the first slice.
- Do not widen the slice into repository re-architecture, navigation framework adoption, or multi-screen state-holder breakup.
- Do not change product behavior, visible flow order, or persistence rules as part of this slice.

## File-Level Implementation Targets

### Primary targets

- `app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt`
- `app/src/main/java/com/andychen/focus_lite/ui/home/HomeUiState.kt`
- `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt`

### Validation-oriented test targets

- `app/src/test/java/com/andychen/focus_lite/MainViewModelTrainingTest.kt`
- `app/src/test/java/com/andychen/focus_lite/MainViewModelHistoryTest.kt`
- `app/src/test/java/com/andychen/focus_lite/MainViewModelResultTest.kt`
- `app/src/test/java/com/andychen/focus_lite/MainViewModelStroopTest.kt`

## Validation Strategy

### Compile and build expectations

- `./gradlew :app:compileDebugKotlin` is the blocking compile gate for implementation
- `.specify/extensions/compile/scripts/bash/verify-compile.sh` must pass after implementation work
- Prefer targeted validation first, then broader project checks

### Recommended validation order for the future implementation step

1. Run targeted unit coverage for the Home/MainViewModel slice
2. Run `./gradlew :app:compileDebugKotlin`
3. Run `.specify/extensions/compile/scripts/bash/verify-compile.sh`
4. Expand to broader unit tests only after the Home slice compiles cleanly

### Manual behavior checks for the future implementation step

- Home still shows the two primary training entries first
- Home recent history still reflects persisted results without changing ordering rules
- Home → PreStart navigation still follows the frozen `004` structure
- No new explanation burden appears on Home while clarifying the boundary

## Coupling Risks

- `HistoryRepository` currently returns `HomeUiState`, which leaks UI concerns into the data layer and limits how cleanly Home state can be owned by `MainViewModel`
- `MainViewModel` currently owns multi-screen navigation and session orchestration, so Home-specific cleanup can be constrained by broader responsibilities even if the slice avoids a full split
- Existing unit tests already show drift against current production behavior and naming, including references to `beginStroopRound()` and expectations that skip the `PreStart` destination
- `FocusLiteApp` wires every screen through one app-shell function, so even bounded Home signature changes may require minimal wiring edits outside the primary files

## KMP Notes

### Candidate seams only

- Home state mapping from domain/persistence data into screen-specific display state
- Small pure-Kotlin summary helpers that convert `TrainingResult`-level facts into Home-ready labels
- Event-to-state transition helpers for Home entry actions if they become reusable and Android-free

### Explicitly not planned now

- Shared module extraction
- `expect` / `actual`
- Compose Multiplatform, Harmony, or non-Android UI work
- Repository interface redesign purely for future extraction aesthetics

## Complexity Tracking

No constitution violations currently require justification.
