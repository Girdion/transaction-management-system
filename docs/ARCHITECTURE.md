# Architecture

## Scope and requirements

The assessment requires a local dashboard that lists every CSV transaction and creates transactions through a modal. The table shows date, account number, holder name, amount, and status. The modal uses a date input, two text inputs, and a number input. The backend assigns Pending, Settled, or Failed and persists new rows across restarts. The dashboard uses yellow, green, and red badges respectively, with visible status text.

The design prioritizes exact decimal handling, safe concurrent file access within one process, accessible interaction, clear failure messages, and reproducible setup. The application has one backend and one frontend. Authentication, databases, JPA, Hibernate, Spring Security, Lombok, and additional infrastructure are outside scope.

## Planned versions and compatibility

These are planning selections based on published compatibility information and the earlier frontend toolchain. Resolve the dependencies and run both builds during initialization before calling them verified for this project.

| Area | Proposed versions and rationale |
| --- | --- |
| Backend runtime | Java 21 LTS and Spring Boot 3.5.16. Boot 3.5 supports Java 21 and brings Spring MVC 6.2 via `spring-boot-starter-web`. Use Boot dependency management for Jackson 2, Jakarta Validation via the validation starter, SLF4J and Logback, and JUnit 5 and Mockito via the test starter. This keeps related libraries aligned. [Boot system requirements](https://docs.spring.io/spring-boot/3.5/system-requirements.html) · [Managed coordinates](https://docs.spring.io/spring-boot/3.5/appendix/dependency-versions/coordinates.html) |
| Build and persistence | Maven 3.9.12 via Maven Wrapper 3.3.4 exceeds Boot's Maven 3.6.3 minimum. Commons CSV 1.14.1 supports Java 8 and later and handles escaping and structured parsing on Java 21. [Maven releases](https://maven.apache.org/docs/history.html) · [Maven Wrapper](https://maven.apache.org/wrapper/) · [Commons CSV release notes](https://commons.apache.org/proper/commons-csv/changes.html) |
| API documentation | springdoc-openapi 2.10.1 MVC UI starter exposes OpenAPI JSON and Swagger UI. The published matrix pairs Spring Boot 3.5 with springdoc 2.8 through 2.10. [springdoc compatibility](https://springdoc.org/v2/faq.html) |
| Frontend | Node.js 24 LTS with npm, React and React DOM 19.3.1, TypeScript 5.9.3, Vite 8.4.1, React Vite plugin 6.3.1, and Tailwind CSS and its Vite plugin 4.3.5. React hooks and native Fetch cover state and HTTP. Pin packages and commit the npm lockfile. [Vite runtime requirements](https://vite.dev/guide/) · [Tailwind Vite integration](https://tailwindcss.com/docs/installation/using-vite) |
| Frontend tests | Vitest 4.1.0 supports Vite 8. React Testing Library 16.3.0 with DOM Testing Library 10.4.1 and jsdom 27.0.1 supports DOM-based tests on Node 24. [Vitest 4.1](https://vitest.dev/blog/vitest-4-1) · [React Testing Library package](https://github.com/testing-library/react-testing-library/blob/v16.3.0/package.json) · [jsdom package](https://github.com/jsdom/jsdom/blob/27.0.1/package.json) |

The Boot 3.5.16 dependency list includes Spring Framework 6.2.19, Jackson Databind 2.21.4, Hibernate Validator 8.0.3.Final, JUnit Jupiter 5.12.2, Mockito 5.17.0, SLF4J 2.0.18, and Logback 1.5.34. Record the resolved versions and any adjustments during initialization. [Boot managed coordinates](https://docs.spring.io/spring-boot/3.5/appendix/dependency-versions/coordinates.html) Use Git and GitHub for review and submission.

## Backend responsibilities

| Package | Responsibility |
| --- | --- |
| `controller` | Register Spring MVC endpoints, apply `@Valid`, delegate to the service, and construct HTTP responses. |
| `service` | Coordinate reads and writes, normalize validated data, enforce business rules, uniformly choose one status per creation, and map DTOs to and from domain values. Keep HTTP status codes out of the service. |
| `repository` | Define a small `TransactionRepository` interface with list and create operations. One singleton CSV implementation owns the storage path, format, and lock. |
| `model` | Hold the transaction record and status enum. |
| `dto` | Define JSON request, response, and error records. |
| `config` | Bind CSV path configuration and define application-specific Jackson and OpenAPI configuration as needed. |
| `exception` | Translate justified storage errors and framework exceptions into the agreed JSON envelope through `@RestControllerAdvice`. |

Use constructor injection for Controller → Service → Repository. Keep one concrete controller and service. The repository interface is the seam between business logic and file I/O and allows focused service tests.

## Frontend responsibilities

| Directory | Responsibility |
| --- | --- |
| `pages/` | `TransactionsPage` composes the table and modal and presents page-level feedback. |
| `components/` | Table, status badge, and add modal. Keep loading, empty, and error markup on the page until reuse or complexity warrants extraction. |
| `hooks/` | `useTransactions` owns rows, initial loading, load errors, and submission state. |
| `services/` | Native Fetch client handles relative API URLs, JSON responses, and structured or network failures. |
| `types/` | Shared TypeScript types for transactions, requests, statuses, and errors. |
| `utils/`, `assets/` | Pure formatters and static assets when needed. |

Use local React state for the form and modal. Disable repeated submits while a request is active. Keep values on failure, show field errors, and append the returned row and announce success after HTTP 201. The modal supports labels, keyboard controls, focus containment and return, and screen reader feedback. The table stays readable on smaller screens with horizontal overflow when needed.

## Layout

```text
transaction-management-system/
├── backend/
│   ├── pom.xml, mvnw, mvnw.cmd, .mvn/
│   ├── data/transactions.csv             # runtime file, ignored by Git
│   └── src/
│       ├── main/
│       │   ├── java/com/example/transactions/
│       │   │   ├── TransactionApplication.java
│       │   │   └── controller/, service/, repository/, model/, dto/, config/, exception/
│       │   └── resources/                # application settings and immutable sample CSV
│       └── test/
├── frontend/
│   ├── package.json, package-lock.json, vite.config.ts
│   └── src/
│       ├── App.tsx, main.tsx
│       └── components/, pages/, hooks/, services/, types/, utils/, assets/
├── docs/
├── .gitignore
└── README.md
```

Create packages as responsibilities acquire code. Keep test files close to their respective layer.

## Request flow

```mermaid
flowchart LR
    Page["React page"] --> Hook["useTransactions"]
    Hook --> Client["Fetch client"]
    Client --> Proxy["Vite development proxy"]
    Proxy --> Controller["Spring MVC controller"]
    Controller --> Service["Transaction service"]
    Service --> Repo["CSV repository"]
    Repo --> File["UTF-8 CSV"]
```

- GET takes a consistent CSV snapshot under the repository lock. The service maps rows to response DTOs and the controller returns HTTP 200. The hook presents loading, empty, data, or an error with a retry action.
- POST parses and validates JSON. The service validates the date and amount, selects a status, and requests persistence. The repository publishes a complete new file. The controller sends HTTP 201 with the saved row after publication. The UI displays the assigned status immediately.

## CSV lifecycle and concurrency

1. Default to `data/transactions.csv` relative to the backend working directory, configured via `app.transactions.csv-path` or `TRANSACTIONS_CSV_PATH`. At startup, create the parent directory if needed. Seed all 12 assessment rows from an immutable bundled resource only when the target is absent. Use exclusive creation for seeding. If copying fails, clean up only the incomplete file created by that attempt where possible and fail startup clearly. Existing files are preserved. If someone removes the file during operation, return a storage failure. A subsequent startup can seed an absent file again.
2. Use Apache Commons CSV with UTF-8 and standard quoting. Validate the literal header order, record width, and field values. A header-only file is an empty collection. Wrong headers, zero-byte files, malformed records, and inaccessible files fail the request. Never discard faulty rows silently.
3. Use one private monitor on the singleton repository. Synchronize GET snapshot creation and the entire POST read–modify–replace sequence on that monitor. Perform these operations on the normal blocking Spring MVC request threads. Both paths acquire the same lock.
4. On POST, parse and validate existing rows, preserve their field values and order, append the new row in memory, and write a complete unique temporary file in the target directory. Close it before using an atomic filesystem move to replace the original. Fail with a storage error if replacement fails or atomic replacement is unsupported. Clean up the temporary file on failure where possible. Verify replacement on the intended filesystem because Java leaves atomic replacement of an existing target provider-dependent. [Java Files.move contract](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/file/Files.html#move(java.nio.file.Path,java.nio.file.Path,java.nio.file.CopyOption...))

The monitor protects one process. Multiple app instances and external writers are outside that protection. Run a single instance with exclusive ownership of the runtime file. Atomic replacement limits partial-file exposure during normal operation. It does not guarantee durability after power loss. A lost HTTP response can lead to duplicates on retry. A full read per GET and full rewrite per POST are linear in file size and appropriate for the sample dataset. A database could supply indexed queries, transactions, and cross-process coordination at larger scale, but CSV is an assessment requirement.

## Configuration and errors

Default development URLs are `http://localhost:8080` for Spring Boot and `http://localhost:5173` for Vite. Proxy `/transactions` through Vite for same-origin browser requests. Enable CORS only if a separate frontend origin is required, with an explicit origin allowlist. Keep Swagger UI and OpenAPI JSON available on the backend for local review.

Use Jakarta constraints for request shape and basic field checks, strict application parsing for calendar and monetary rules, and strict Jackson handling of unsupported keys and scalar types. Advice maps request failures to 400 or 415 and storage or unexpected failures to 500. Use SLF4J for diagnostics and omit stack traces, file paths, and raw records from API responses. Avoid logging raw transaction details. See the [API contract](API_SPEC.md) and [data model](DATA_MODEL.md).

## Testing and future scope

Use JUnit 5 repository tests with `@TempDir`, service tests with Mockito where helpful, and Spring Boot Test with MockMvc for HTTP behavior. Include at least one HTTP integration test with a real temporary CSV. Use Vitest and React Testing Library to cover interactions and async states. Verify real browser startup, proxying, persistence across restart, and keyboard behavior manually.

Assume file order, duplicate rows, positive amounts with up to two fractional digits, and unrestricted valid past or future dates. The brief provides no currency, identity, sorting, or account-number pattern. Search, sorting, filters, summary cards, and pagination are optional enhancements after assessment requirements are complete. Multi-instance storage and authentication would require a separate scope decision.
