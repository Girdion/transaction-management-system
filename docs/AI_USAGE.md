# AI usage

## Purpose and planning activity

AI assistance was used to turn the assessment into a design and reviewable roadmap. The developer supplied the assessment, selected Java and Spring Boot after resetting the earlier Kotlin approach, and specified the desired layers, tools, and constraints.

| Date | Tool | Assistance | Verification |
| --- | --- | --- | --- |
| 2026-12-02 | OpenAI Codex | Inspected the reset repository, consulted dependency compatibility documentation, and drafted the architecture, data model, API contract, implementation roadmap, AI log, and README outline. | Planning documents checked for consistency. Dependency resolution and application behavior remain to be verified after approval. |

Codex proposed decimal strings on the wire, exact Java money and date types, strict JSON and CSV validation, a single-process lock with atomic publication, and a same-origin development proxy. The positive-amount and scale rules are proposals for the developer to review.

## Developer review and verification

The developer reviews the assumptions, chooses which suggestions to adopt, and checks that all submitted code can be explained. Check AI-generated changes against the assessment, inspect diffs, verify framework behavior against primary documentation, and run targeted tests before accepting changes.

## Implementation log

| Date | Tool | Task or files | Assistance used | Developer edits or decisions | Verification and result |
| --- | --- | --- | --- | --- | --- |
| 2026-12-02 | OpenAI Codex | Backend and frontend scaffolding | Set up Spring Boot MVC, Maven Wrapper, React, Vite, Tailwind, the development proxy, and test tooling. Applied the Vitest patch identified by npm audit. | Developer authorized scaffolding both projects. | Codex verified both builds, local HTTP responses, Swagger UI, and proxy forwarding. A temporary Vitest and React Testing Library smoke test passed. |
| 2026-12-03 | OpenAI Codex | Domain models and DTOs (BE-02) | Added Java records for the domain and HTTP contracts, plus explicit status labels. | Developer requested BE-02. | Maven verify passed on Java 21. A temporary Jackson check confirmed field names, decimal strings, status labels, and optional field errors. |
| 2026-12-03 | OpenAI Codex | CSV reader and initialization (CSV-01) | Added the CSV repository, configurable path, bundled sample, and storage error reporting. | Developer authorized CSV-01. | Maven verify and a temporary Spring smoke check passed for seeding, restart preservation, quoted fields, decimal formatting, empty data, and invalid or missing CSV. |
| 2026-12-03 | OpenAI Codex | Atomic CSV writes (CSV-02) | Added repository saves that validate and copy existing rows before atomically replacing the CSV under the shared lock. | Developer authorized CSV-02. | Maven verify and a temporary smoke check passed for concurrent reads and writes, row preservation, failed replacement, and temporary-file cleanup. |
| 2026-12-03 | OpenAI Codex | Transaction service (BE-03) | Added request validation, field-specific errors, status assignment, and DTO mapping. | Developer authorized BE-03. | Maven verify and a temporary CSV smoke check passed for creation, normalization, persistence, validation, and storage failure propagation. |
| 2026-12-03 | OpenAI Codex | Transaction HTTP API and errors (API-01, API-02) | Connected GET and POST to the service and added strict JSON handling, structured error responses, and OpenAPI schemas. | Developer authorized the transaction endpoints and error handling. | Maven verify and local HTTP checks passed against a disposable CSV. |
| 2026-12-05 | OpenAI Codex | Backend tests (BT-01, BT-02) | Added JUnit repository, service, and MockMvc tests with isolated temporary CSVs. | Developer requested continuing the roadmap. | Maven verify passed all 16 backend tests. |
| 2026-12-05 | OpenAI Codex | Dashboard and frontend tests (FE-02, FE-03, FT-01) | Built the table and modal, connected the API, and added frontend interaction tests. | Developer requested frontend implementation. | Build and five frontend tests passed. A local proxy check listed and saved transactions against a disposable CSV. Native browser verification is pending. |
| 2026-12-05 | OpenAI Codex | Final documentation and verification | Rewrote the reviewer README, added a Vite proxy environment override, and checked the clean source copy and persistence. | Developer prioritized completing the take-home. | Both builds and all 21 tests passed. Local HTTP confirmed create, validation, and restart persistence. Browser walkthrough partially verified and still pending. |
| 2026-12-05 | OpenAI Codex | Browser walkthrough and final review (E2E-01, REL-01) | Ran isolated Chromium checks against the clean copy and a disposable CSV. | Developer requested continuing the final checks. | Verified narrow-screen scrolling, keyboard navigation, validation, browser submission, refresh, and persistence after restarting Spring Boot. The browser runner was installed temporarily outside the repository. |
| | | | | | |

## Testing AI-generated code

Record the actual command or manual steps, the edge cases covered, and the observed results. Confirm CSV write failure and concurrent access behavior against isolated test files. Verify the UI retains data across a real restart and handles validation and network errors. Mark any checks that remain pending.
