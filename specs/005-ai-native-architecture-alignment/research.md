# Research: 005 AI-native 架构对齐

## Decision 1: Keep the first implementation slice bounded to `HomeScreen` + `MainViewModel`

**Decision**: The first implementation slice stays centered on `app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt` and `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt`, with `HomeUiState.kt` as part of the same Home contract.

**Rationale**: This matches the `005` spec and keeps the architecture-alignment work small enough to review, test, and explain. It also prevents the planning lane from turning into a multi-screen cleanup round.

**Alternatives considered**:

- Broaden the slice to include `ResultScreen` now — rejected because the spec explicitly keeps it optional later.
- Plan an app-wide ViewModel split now — rejected because that would convert a bounded slice into a structural rewrite.

## Decision 2: Treat app shell and repository changes as secondary, not primary

**Decision**: `FocusLiteApp`, `MainActivity`, `MainViewModelFactory`, and `HistoryRepository` remain outside the main slice for the first implementation pass.

**Rationale**: The current repository and shell are real coupling points, but planning them as primary targets would dilute the Home-specific intent of `005`.

**Alternatives considered**:

- Redesign repository APIs now so `HistoryRepository` stops returning `HomeUiState` immediately — rejected for this slice because it widens the change beyond Home/MainViewModel ownership.
- Move to navigation framework or feature-specific app shell contracts — rejected because it adds abstraction with no immediate MVP payoff.

## Decision 3: Keep non-trivial Home logic out of composables

**Decision**: `HomeScreen` should render prepared state and forward intents only. Any non-trivial choice about what Home shows, when Home refreshes, or how domain data maps into screen-facing state should be prepared by `MainViewModel`.

**Rationale**: This is the clearest way to align with the repo’s NIA-style rules while keeping Android-first clarity.

**Alternatives considered**:

- Leave summary shaping and readiness logic inside `HomeScreen` — rejected because it hides behavior in the UI layer.
- Push UI state shaping further down into the repository — rejected because that keeps UI-state ownership away from the ViewModel.

## Decision 4: Keep repository leakage visible as a risk, not a mandatory fix

**Decision**: The plan explicitly records that `HistoryRepository.getHomeUiState()` is a layering leak, but does not force repository cleanup into the first slice.

**Rationale**: The leak matters for architecture clarity, but the planning guardrails prioritize a bounded first implementation slice over fixing every upstream seam immediately.

**Alternatives considered**:

- Ignore the leak entirely — rejected because future AI-assisted changes would keep tripping over it.
- Make repository cleanup mandatory in the first slice — rejected because it breaches the user’s scope guardrail.

## Decision 5: Validate with compile-first discipline and manual Home checks

**Decision**: Future implementation work should use `./gradlew :app:compileDebugKotlin` and `.specify/extensions/compile/scripts/bash/verify-compile.sh` as blocking gates, then manually verify Home entry prominence, recent-history continuity, and Home → PreStart behavior.

**Rationale**: The planning lane is architecture-oriented, but it still needs an observable validation path that protects the frozen UX baseline.

**Alternatives considered**:

- Rely only on unit tests — rejected because current tests already show drift against production behavior.
- Skip manual checks because the slice is “internal” — rejected because the Home entry path is user-visible and tied to the 004 baseline.

## Decision 6: Record KMP as seam-identification only

**Decision**: KMP-related output in this plan is limited to candidate seams such as Home state mapping helpers and Android-free transition logic if it becomes stable.

**Rationale**: This preserves the project’s Android-first posture while still reducing future ambiguity about what might later become shared.

**Alternatives considered**:

- Add shared modules now — rejected because the project baseline explicitly forbids speculative extraction.
- Omit KMP notes entirely — rejected because the user explicitly asked for seam-identification guidance.

## Observed Coupling Signals

- `HistoryRepository` currently constructs `HomeUiState`, so the data layer already knows a UI type.
- `MainViewModel` owns Home state, navigation, Schulte, Stroop, PreStart, and Result orchestration in one class.
- `FocusLiteApp` is a single routing hub for all screens, so any Home callback or state signature change can ripple outward.
- Several existing `MainViewModel` unit tests reference `beginStroopRound()` and direct training navigation, which no longer match current production flow and may need targeted stabilization during implementation.
