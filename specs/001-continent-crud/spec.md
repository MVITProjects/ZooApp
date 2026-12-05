# Feature Specification: Continent CRUD

**Feature Branch**: `001-continent-crud`

**Created**: 2026-12-05

**Status**: Draft

**Input**: User description: "we need create continent crud"

## Clarifications

### Session 2026-12-05

- Q: Should continent names be unique, ignoring case and surrounding spaces? → A: Yes (Option A); the data model gains a uniqueness rule for continent names.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Register and view continents (Priority: P1)

A zoo administrator registers continents (e.g. "Africa", "Asia") and views them, since continents are the root of the location hierarchy (continent → country → city → zoo) that other zoo data depends on.

**Why this priority**: Without continents, countries and everything below them cannot be recorded. Creating and reading is the minimum viable slice.

**Independent Test**: Create a continent named "Africa", then retrieve it by its identifier and in the full list; it appears with the same name.

**Acceptance Scenarios**:

1. **Given** no continent named "Africa" exists, **When** the administrator creates it, **Then** the continent is stored, assigned a unique identifier, and returned.
2. **Given** several continents exist, **When** the administrator requests the list, **Then** all continents are returned.
3. **Given** a continent exists, **When** the administrator requests it by identifier, **Then** its details are returned.
4. **Given** no continent has the requested identifier, **When** the administrator requests it, **Then** a "not found" outcome is reported.

---

### User Story 2 - Rename a continent (Priority: P2)

A zoo administrator corrects or changes the name of an existing continent.

**Why this priority**: Fixing typos keeps reference data trustworthy, but is less critical than creating and viewing.

**Independent Test**: Create a continent, change its name, retrieve it, and see the new name.

**Acceptance Scenarios**:

1. **Given** a continent exists, **When** the administrator updates its name to a valid, unused name, **Then** the new name is stored and returned, and the identifier is unchanged.
2. **Given** no continent has the given identifier, **When** an update is requested, **Then** a "not found" outcome is reported.
3. **Given** another continent already uses the new name, **When** the update is requested, **Then** it is rejected as a duplicate and nothing changes.

---

### User Story 3 - Delete a continent (Priority: P3)

A zoo administrator removes a continent that was entered by mistake.

**Why this priority**: Cleanup is occasional and must be safe, so it comes last.

**Independent Test**: Create a continent with no countries, delete it, and confirm it can no longer be retrieved or listed.

**Acceptance Scenarios**:

1. **Given** a continent with no countries, **When** the administrator deletes it, **Then** it is removed and no longer appears.
2. **Given** a continent that has countries, **When** deletion is requested, **Then** it is rejected with a clear explanation and the continent and its countries remain.
3. **Given** no continent has the given identifier, **When** deletion is requested, **Then** a "not found" outcome is reported.

---

### Edge Cases

- Name is missing, empty, or only whitespace: rejected with a clear validation message.
- Name longer than 20 characters: rejected with a clear validation message.
- Name differs from an existing one only by letter case or surrounding spaces (e.g. "africa" vs "Africa"): treated as a duplicate.
- Identifier is malformed (not a valid unique identifier): reported as an invalid request, not as "not found".
- Listing when no continents exist: returns an empty list, not an error.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST allow creating a continent with a name and assign it a unique identifier.
- **FR-002**: System MUST allow retrieving a single continent by identifier.
- **FR-003**: System MUST allow listing all continents (an empty list when none exist).
- **FR-004**: System MUST allow updating a continent's name without changing its identifier.
- **FR-005**: System MUST allow deleting a continent by identifier.
- **FR-006**: System MUST require a non-blank name of at most 20 characters, ignoring surrounding whitespace.
- **FR-007**: System MUST reject a create or update whose name duplicates another continent's name, compared case-insensitively.
- **FR-008**: System MUST refuse to delete a continent that still has countries and explain why.
- **FR-009**: System MUST report a "not found" outcome when a retrieve, update or delete targets a non-existent continent.
- **FR-010**: System MUST return clear, specific error messages for validation failures, duplicates, invalid identifiers and blocked deletions.

### Key Entities *(include if feature involves data)*

- **Continent**: A major landmass grouping countries. Has a unique identifier and a unique name (max 20 characters).
- **Country** (related, out of scope): Each country belongs to exactly one continent; this relationship is why a continent with countries cannot be deleted.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: An administrator can create a continent and see it in the list in under 30 seconds.
- **SC-002**: 100% of attempts to create or rename a continent to an invalid or duplicate name are rejected with a message identifying the problem.
- **SC-003**: 100% of attempts to delete a continent that has countries are rejected, leaving no orphaned countries.
- **SC-004**: Retrieving, listing, updating and deleting a continent each complete in under 1 second for up to 1,000 continents.

## Assumptions

- Users are zoo administrators; authentication and roles are out of scope and handled separately.
- Continent names are unique (case-insensitive, trimmed), confirmed in clarification. The existing schema does not enforce this, so the schema documents in `DiagramSQL/` must be updated to match.
- Name limit of 20 characters follows the existing data model.
- Listing returns all continents without pagination, since the set is small (about 7 real continents).
- Managing countries, cities and zoos is out of scope; only the delete-blocking rule touches countries.
- Delivery is through the application's existing web interface; the data model is the authoritative schema in `DiagramSQL/`.
