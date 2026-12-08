# Feature Specification: Continents CRUD

**Feature Branch**: `feature/continents-crud`

**Created**: 2026-12-08

**Status**: Draft

**Input**: User description: "we need create continents crud"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - View continents (Priority: P1)

A zoo staff member opens the continents list and sees all registered continents, and can open one to see its details.

**Why this priority**: Continents are reference data that other zoo records (e.g., animals, habitats) will depend on; being able to see them is the minimum useful slice.

**Independent Test**: With a few continents present, open the list and a detail view and confirm the data shown matches.

**Acceptance Scenarios**:

1. **Given** continents exist, **When** the user opens the list, **Then** all continents are shown with their names.
2. **Given** a continent exists, **When** the user opens it, **Then** its details are shown.
3. **Given** no continents exist, **When** the user opens the list, **Then** an empty-state message is shown.

---

### User Story 2 - Create a continent (Priority: P1)

A staff member adds a new continent by providing its name.

**Why this priority**: Without creation, the reference data cannot be populated.

**Independent Test**: Submit a new continent and confirm it appears in the list.

**Acceptance Scenarios**:

1. **Given** a valid unique name, **When** the user creates a continent, **Then** it is saved and appears in the list.
2. **Given** a name that already exists (ignoring letter case), **When** the user submits it, **Then** creation is rejected with a clear message.
3. **Given** an empty name, **When** the user submits, **Then** creation is rejected with a clear message.

---

### User Story 3 - Edit a continent (Priority: P2)

A staff member corrects the name of an existing continent.

**Why this priority**: Fixes data-entry mistakes, but less critical than viewing and creating.

**Independent Test**: Change a continent's name and confirm the list and detail show the new name.

**Acceptance Scenarios**:

1. **Given** an existing continent, **When** the user saves a valid new name, **Then** the change is visible everywhere it is shown.
2. **Given** a new name that duplicates another continent, **When** the user saves, **Then** the change is rejected with a clear message.

---

### User Story 4 - Delete a continent (Priority: P3)

A staff member removes a continent that is no longer needed.

**Why this priority**: Rarely needed; continents are mostly stable.

**Independent Test**: Delete an unused continent and confirm it no longer appears.

**Acceptance Scenarios**:

1. **Given** a continent not referenced by other records, **When** the user confirms deletion, **Then** it is removed from the list.
2. **Given** a continent referenced by other records, **When** the user tries to delete it, **Then** deletion is blocked with an explanation.
3. **Given** the delete prompt, **When** the user cancels, **Then** nothing is removed.

---

### Edge Cases

- Names with leading/trailing spaces are trimmed before validation and saving.
- Very long names are rejected with a clear message (limit: 20 characters).
- Two users edit or delete the same continent at nearly the same time: the later action receives a clear "no longer exists / changed" message instead of failing silently.
- Opening a continent that no longer exists shows a "not found" message.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST allow users to list all continents.
- **FR-002**: System MUST allow users to view the details of a single continent.
- **FR-003**: System MUST allow users to create a continent with a name.
- **FR-004**: System MUST allow users to edit a continent's name.
- **FR-005**: System MUST allow users to delete a continent after explicit confirmation.
- **FR-006**: System MUST require a non-empty name of at most 20 characters, trimmed of surrounding whitespace.
- **FR-007**: System MUST reject duplicate continent names, case-insensitively.
- **FR-008**: System MUST block deletion of a continent referenced by other records and explain why.
- **FR-009**: System MUST show clear, user-friendly messages for validation failures, missing records, and empty lists.
- **FR-010**: System MUST list continents in alphabetical order by name.

### Key Entities

- **Continent**: A geographic continent used to classify zoo data. Key attributes: unique name. May be referenced by other zoo records (e.g., animals' origin).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user can add a new continent in under 30 seconds.
- **SC-002**: 100% of attempts to create or rename a continent with a duplicate or empty name are rejected with a clear message.
- **SC-003**: 100% of attempts to delete a continent in use by other records are blocked.
- **SC-004**: The continent list is displayed in under 1 second for up to 100 continents.
- **SC-005**: 95% of users complete create, edit, or delete on the first attempt without help.

## Assumptions

- Users are authorized zoo staff; no separate role distinctions for continents in v1.
- Continents carry only a name (max 20 characters, matching the authoritative database schema) in v1 (no code, description, or image).
- Deletion is permanent (no soft delete/archive).
- Continents are few (tens, not thousands), so pagination and search are out of scope.
- Other records that reference continents may not exist yet; the delete-protection rule applies once they do.
