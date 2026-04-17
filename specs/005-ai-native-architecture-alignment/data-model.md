# Data Model: 005 AI-native 架构对齐

## Scope Note

This feature does **not** approve any new product data model or persistence change.
The purpose of this document is to describe the Home-slice state and boundary models
that the first implementation slice will clarify.

## Entities

### `HomeUiState`

**Purpose**: Screen-facing state consumed by `HomeScreen`.

**Current fields**:

- `latestResult: TrainingResult?`
- `recentResults: List<TrainingResult>`
- `canStartTraining: Boolean`
- `emphasizePrimaryActions: Boolean`
- `primaryEntryTitle: String`
- `primaryEntryHint: String`

**Ownership rule**:

- `MainViewModel` owns creation and refresh of this state
- `HomeScreen` consumes it as read-only render input
- Repository should not become the long-term owner of this UI type

**Validation rules**:

- Must remain free of Compose UI types
- Must stay sufficient for Home rendering without direct repository access inside the composable
- Must not silently absorb unrelated PreStart, Result, Schulte, or Stroop workflow state

### `TrainingResult`

**Purpose**: Existing domain/persistence record used for completed training history.

**Relevant Home relationship**:

- Provides latest-result and recent-history content rendered on Home
- Remains the repository-facing model for persisted history in this slice
- Does not change shape in `005`

**Validation rules**:

- Ordering and retention rules remain unchanged
- Any Home display shaping derived from `TrainingResult` should stay outside the composable when logic is non-trivial

### `HomeAction` (contract-level concept)

**Purpose**: Represents user intents originating from Home.

**Actions in scope for the first slice**:

- Start Schulte
- Start Stroop

**Ownership rule**:

- Emitted by `HomeScreen`
- Interpreted by `MainViewModel`
- Not persisted

**Validation rules**:

- Must map to explicit, testable `MainViewModel` behavior
- Must not bypass the existing state holder through direct navigation from the composable

## Relationships

- `HistoryRepository` supplies persisted `TrainingResult` data that the Home slice reads
- `MainViewModel` transforms history/domain information into `HomeUiState`
- `HomeScreen` renders `HomeUiState` and emits `HomeAction`-style intents

## State Transitions In Scope

### Home entry

1. `MainViewModel` refreshes or exposes the current `HomeUiState`
2. `HomeScreen` renders the two primary training entries and recent history

### Home action

1. User taps a Home training entry
2. `HomeScreen` emits the corresponding callback
3. `MainViewModel` interprets the intent and prepares the next destination/state

### Return to Home after existing training flows

1. Training-side logic completes elsewhere
2. `MainViewModel` refreshes Home-facing state
3. `HomeScreen` shows updated recent history without changing persistence rules

## Explicit Non-Changes

- No new persistence entities
- No new result types
- No `ResultScreen` data-model changes
- No shared-model/KMP extraction
