# Feature Specification: Continent CRUD

**Feature Branch**: `001-continent-crud`

**Created**: 2026-12-09

**Status**: Draft

**Input**: User description: "we need create the continent crud"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Register and view continents (Priority: P1)

A zoo administrator registers continents (e.g., "Africa", "Asia") and can look up a single continent or browse the full list. Continents are the top level of the location hierarchy (continent → country → city → zoo), so they must exist before countries can be registered.

**Why this priority**: Without continents, no downstream location data can be created. Create plus read is the minimum viable slice.

**Independent Test**: Create a continent named "Africa", then retrieve it by identifier and see it in the list.

**Acceptance Scenarios**:

1. **Given** no continent named "Africa" exists, **When** the administrator creates it, **Then** it is saved with a unique identifier and creation timestamp and returned.
2. **Given** several continents exist, **When** the administrator requests the list, **Then** all active (non-removed) continents are returned in alphabetical order by name.
3. **Given** a continent exists, **When** the administrator requests it by identifier, **Then** its details are returned.
4. **Given** an identifier matching no active continent, **When** it is requested, **Then** a "not found" outcome is returned.

---

### User Story 2 - Correct a continent's name (Priority: P2)

An administrator renames an existing continent to fix a typo or standardize naming.

**Why this priority**: Data-quality maintenance; less critical than creating and reading.

**Independent Test**: Rename "Afrika" to "Africa" and confirm the new name is returned and the update timestamp changes.

**Acceptance Scenarios**:

1. **Given** continent "Afrika" exists, **When** the administrator changes its name to "Africa", **Then** the new name is saved and the modification timestamp is updated.
2. **Given** another continent already named "Asia", **When** the administrator renames a different continent to "Asia", **Then** the change is rejected with a duplicate-name message.
3. **Given** an identifier matching no active continent, **When** an update is attempted, **Then** a "not found" outcome is returned.

---

### User Story 3 - Remove a continent (Priority: P3)

An administrator removes a continent that was created by mistake or is no longer needed. Removal is a soft delete: the record is retained but no longer appears in lists or lookups.

**Why this priority**: Cleanup capability; least frequent operation.

**Independent Test**: Remove a continent with no countries and confirm it no longer appears in the list or by-identifier lookup.

**Acceptance Scenarios**:

1. **Given** a continent with no associated countries, **When** the administrator removes it, **Then** it is marked as removed (with a removal timestamp) and no longer returned by list or lookup.
2. **Given** a continent with one or more active countries, **When** removal is attempted, **Then** it is rejected with a message explaining that countries still depend on it.
3. **Given** an identifier matching no active continent, **When** removal is attempted, **Then** a "not found" outcome is returned.

---

### Edge Cases

- Name is empty, only whitespace, or missing → rejected with a validation message.
- Name longer than 20 characters → rejected with a validation message.
- Duplicate name differing only by letter case or surrounding whitespace (e.g., "africa " vs "Africa") → treated as a duplicate.
- Re-creating a continent whose name matches a previously removed one → allowed (removed records do not block names).
- Removing an already-removed continent → "not found".
- Two simultaneous creations with the same name → only one succeeds; the other gets the duplicate-name message.
- Empty list → returns an empty result, not an error.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST allow creating a continent with a name.
- **FR-002**: System MUST assign each continent a unique identifier and record creation and last-modification timestamps automatically.
- **FR-003**: System MUST require a non-blank name of at most 20 characters, trimming surrounding whitespace.
- **FR-004**: System MUST reject a name that duplicates an active continent's name, compared case-insensitively.
- **FR-005**: System MUST allow retrieving a single active continent by identifier.
- **FR-006**: System MUST allow listing all active continents, ordered alphabetically by name.
- **FR-007**: System MUST allow updating a continent's name, applying the same validation and uniqueness rules as creation, and refreshing the modification timestamp.
- **FR-008**: System MUST allow removing a continent via soft delete, recording a removal timestamp and excluding it from all subsequent reads.
- **FR-009**: System MUST reject removal of a continent that still has active countries associated with it.
- **FR-010**: System MUST return a clear "not found" outcome for operations on a nonexistent or removed continent.
- **FR-011**: System MUST return clear, human-readable messages for validation failures, duplicates, and blocked removals.

### Key Entities

- **Continent**: A top-level geographic grouping. Attributes: unique identifier, name (max 20 chars, unique among active continents), creation timestamp, last-modification timestamp, optional removal timestamp. One continent has many countries.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: An administrator can create a continent and see it in the list in under 30 seconds.
- **SC-002**: 100% of attempts to create or rename a continent to a duplicate name (ignoring case and spacing) are rejected.
- **SC-003**: 100% of attempts to remove a continent that has active countries are rejected, leaving no orphaned countries.
- **SC-004**: Removed continents never appear in any list or lookup result.
- **SC-005**: Listing all continents returns results instantly (under 1 second) for up to 1,000 continents.
- **SC-006**: Every failed operation shows a message identifying the cause (invalid name, duplicate, not found, in use) without administrator guesswork.

## Assumptions

- Users are zoo administrators; authentication and role-based authorization follow whatever the application already provides and are out of scope here.
- The continent list is small (dozens of entries), so pagination and search are out of scope.
- Deletion is a soft delete, consistent with the project's audit columns; restoring removed continents is out of scope.
- Country management is a separate feature; this feature only needs to respect the continent-to-country relationship when removing.
- Name length limit (20) follows the existing data model.
- Enforcement of FR-009 depends on the Country feature, which does not exist yet; until it does, removal cannot detect associated countries (see plan research R4).
