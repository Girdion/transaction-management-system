# Implementation roadmap

Begin after explicit approval of the planning documents. Every unchecked row below is mandatory. Each phase depends on a small, reviewable deliverable.

| Phase | Task | Description | Depends on | Deliverable | Acceptance criteria |
| --- | --- | --- | --- | --- | --- |
| 1. Project initialization | INIT-01 | Confirm runtime versions and repository basics | Plan approval | Version record and Git ignore rules | Java 21 and Node 24 are available. Build output, local dependencies, and the runtime CSV are ignored. |
| 2. Backend scaffolding | BE-01 | Bootstrap Spring Boot MVC with Maven Wrapper | INIT-01 | Backend module, POM, wrapper scripts and configuration | Wrapper resolves the selected Maven and Spring versions. The application starts and builds on Java 21. Record resolved versions and any changes. |
| 3. Domain models and DTOs | BE-02 | Define domain, status labels, and API records | BE-01 | Transaction record, enum, and DTOs | Java types and serialized field names follow the data model. The creation DTO has four string fields and the response has five. |
| 4. CSV repository | CSV-01 | Implement parsing, validation, and initialization | BE-02 | Repository interface, CSV reader, path configuration, and bundled sample | Fresh startup seeds all 12 rows. Existing files remain intact. Exact headers and quoting are handled, and malformed records fail visibly. |
| 4. CSV repository | CSV-02 | Add synchronized, atomic writes | CSV-01 | CSV create operation and temporary-file publication | Write success appends one row in order. Failed publication reports a storage error and leaves the previous CSV intact on the supported filesystem. Reads and writes share the same monitor. |
| 5. Service layer | BE-03 | Implement listing and creation | CSV-02 | Service with constructor injection | Conversion uses strict date and exact decimal rules. The service assigns one of the three statuses and returns the saved row. |
| 6. Controller and API | API-01 | Implement GET and POST | BE-03 | MVC controller and OpenAPI contract | GET returns 200 and an array. POST returns 201 and the persisted row. Swagger UI describes both endpoints, including exact JSON field types and status labels. |
| 7. Validation and exception handling | API-02 | Enforce request rules and consistent errors | API-01 | Bean Validation constraints, Jackson settings, and controller advice | Bad JSON, unexpected fields, wrong data types, invalid values, and unsupported content types map to the documented responses. Storage and unexpected failures map to safe 500 responses. |
| 8. Backend testing | BT-01 | Test the CSV repository | CSV-02 | JUnit tests with temporary files | Cover sample loading, header-only data, exact headers, quoting, precision, initialization, missing/inaccessible/malformed files, append and reload, failed publication, and concurrent writes. |
| 8. Backend testing | BT-02 | Test service rules and HTTP behavior | API-02, BT-01 | Service, MockMvc, and temporary-file integration tests | Verify repository calls and error propagation, both success responses, strict request rejection, and error envelopes. Assert enum membership or control the random choice. At least one real temporary-file test verifies POST followed by GET. |
| 9. Frontend scaffolding | FE-01 | Initialize React, TypeScript, Vite, Tailwind, and test tooling | INIT-01, BE-01 | Frontend config, lockfile, and project entry point | A clean npm install from the lockfile builds. Vite renders the entry page and proxies the transaction path to the backend. |
| 10. UI components | FE-02 | Build the dashboard, table, badges, and modal | FE-01 | Page and presentation components | All five columns display with the specified badge colors. The four inputs have correct types and labels. The layout works on small screens and modal focus, Escape, and keyboard submission work. |
| 11. State management and API | FE-03 | Connect Fetch client, hook, and form | FE-02, API-02 | API service, shared types, and transaction hook | The frontend renders loading, empty, and error states, preserves form input on failure, disables repeated submission in flight, and appends and announces the saved server row. Amount stays a string. |
| 12. Frontend testing | FT-01 | Test rendering and interactions | FE-03 | Vitest and React Testing Library tests | Cover columns, statuses, modal interactions, submission payload, loading, errors, and successful creation. Verify failure preserves input and repeat submission is blocked. |
| 13. End-to-end verification | E2E-01 | Run both apps with a disposable CSV | BT-02, FT-01 | Recorded manual walkthrough | Starting with an absent runtime file displays 12 rows. Modal creation shows a valid backend status. Page refresh and backend restart retain the new row. Confirm keyboard behavior, narrow layout, and API failure feedback. |
| 14. Documentation | DOC-01 | Write the beginner-friendly final README | E2E-01 | README and updated AI usage log | A new reviewer can follow the documented prerequisites, install, run, configure, test, and troubleshoot. Include Windows and macOS/Linux commands, examples, and Swagger links. |
| 15. Final review and submission | REL-01 | Verify from a clean checkout and prepare submission | DOC-01 | Reviewed deliverables and verification record | Both builds and test suites pass, the README commands work, the CSV format and sample match the assessment, generated data is excluded, and AI usage is disclosed. |

## Completion checklist

- [x] INIT-01
- [x] BE-01
- [x] BE-02
- [x] CSV-01
- [x] CSV-02
- [x] BE-03
- [x] API-01
- [x] API-02
- [x] BT-01
- [x] BT-02
- [x] FE-01
- [x] FE-02
- [x] FE-03
- [x] FT-01
- [x] E2E-01
- [x] DOC-01
- [x] REL-01

## Final verification record

- Clean source copy on Java 21 and Node.js 24. Maven verify passed 16 backend tests. npm ci, five frontend tests, and the frontend production build passed.
- Vite and Spring Boot served the app from the clean copy. A fresh CSV matched all 12 bundled sample rows and the required header. Creating a row through the proxy returned 201 and a valid status. Invalid input returned 400. The row was still present after a backend restart.
- An isolated Chromium test verified all 12 sample rows, both table scroll directions at a 390 px viewport, sticky headers, keyboard focus and Escape, validation feedback, and successful form submission. The saved row appeared after a browser refresh and again after restarting Spring Boot with the same CSV.
- The tracked files exclude generated CSV data, editor settings, and build output. Final publication remains pending.

## Optional enhancements

Search, filtering, sorting, summary cards, and pagination are candidates after the mandatory work. They require a separate scope decision and are excluded from the definition of done.

## Definition of done

The assessment is ready to submit when both endpoints work against the exact CSV format, all 12 sample rows load on first run, a new row appears with a backend-assigned status and survives a restart, and error and accessibility checks pass. Automated suites, a fresh-checkout run, beginner-friendly documentation, and an accurate AI usage disclosure are required. Keep test fixtures and runtime data separate.
