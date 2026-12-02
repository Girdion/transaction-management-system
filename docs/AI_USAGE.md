# AI usage

## Purpose and planning activity

AI assistance was used to turn the assessment into a design and reviewable roadmap. The developer supplied the assessment, selected Java and Spring Boot after resetting the earlier Kotlin approach, and specified the desired layers, tools, and constraints.

| Date | Tool | Assistance | Verification |
| --- | --- | --- | --- |
| 2026-12-02 | OpenAI Codex | Inspected the reset repository, consulted dependency compatibility documentation, and drafted the architecture, data model, API contract, implementation roadmap, AI log, and README outline. | Planning documents checked for consistency. Dependency resolution and application behavior remain to be verified after approval. |

Codex proposed decimal strings on the wire, exact Java money and date types, strict JSON and CSV validation, a single-process lock with atomic publication, and a same-origin development proxy. The positive-amount and scale rules are proposals for the developer to review.

## Developer review and verification

The developer reviews the assumptions, chooses which suggestions to adopt, and checks that all submitted code can be explained. Check AI-generated changes against the assessment, inspect diffs, verify framework behavior against primary documentation, and run targeted tests before accepting changes.

## Implementation log template

| Date | Tool | Task or files | Assistance used | Developer edits or decisions | Verification and result |
| --- | --- | --- | --- | --- | --- |
| | | | | | |

## Testing AI-generated code

Record the actual command or manual steps, the edge cases covered, and the observed results. Confirm CSV write failure and concurrent access behavior against isolated test files. Verify the UI retains data across a real restart and handles validation and network errors. Mark any checks that remain pending.
