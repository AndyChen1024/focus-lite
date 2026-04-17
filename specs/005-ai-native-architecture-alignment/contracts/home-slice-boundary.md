# Contract: Home Slice Boundary

## Purpose

Define the bounded implementation contract for the first `005` architecture-alignment slice.
This contract exists to keep Home-related work small, reviewable, and NIA-aligned.

## In Scope

- `HomeScreen` responsibilities
- `MainViewModel` Home-facing responsibilities
- The callback/state contract between them

## Out of Scope

- `ResultScreen` redesign or refactor
- App-wide navigation restructuring
- Repository or persistence redesign beyond minimal compatibility edits
- KMP/shared-module extraction

## `HomeScreen` Contract

### Inputs

- A prepared `HomeUiState`
- One callback for starting Schulte
- One callback for starting Stroop

### Responsibilities

- Render the Home title, primary training entries, and recent-history section
- Keep the two primary training entries visually primary
- Forward user intents without embedding workflow rules

### Non-responsibilities

- Deciding whether to refresh Home state
- Reading or writing history storage
- Deriving cross-screen workflow rules
- Owning non-trivial mapping from domain data to UI state

## `MainViewModel` Contract

### Inputs

- Repository-backed history access
- Existing app-shell callbacks and destination flow

### Responsibilities

- Expose Home-facing state
- Translate Home intents into explicit state transitions/navigation outcomes
- Refresh Home state after history-affecting workflows complete
- Keep Home-specific logic testable outside Compose

### Non-responsibilities for this slice

- Splitting into multiple ViewModels
- Reworking all session orchestration
- Changing frozen UX flow order from Home → PreStart → training → Result

## First-Slice File Boundary

The first implementation slice is limited to:

- `app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt`
- `app/src/main/java/com/andychen/focus_lite/ui/home/HomeUiState.kt`
- `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt`

If compile work reveals that additional files are required, stop and re-plan instead of silently expanding scope.

## Acceptance Signals

- Reviewers can point to `HomeScreen` as presentation-first
- Reviewers can point to `MainViewModel` as the Home state holder
- `ResultScreen` remains outside the first slice
- No broader app-wide refactor is required to explain the Home boundary
