# Final README outline

Use this outline to write the root README after the software and instructions have been verified.

1. **Overview.** Describe the assessment and who the application is for.
2. **Features.** Explain the table, add modal, backend-assigned statuses, and CSV persistence.
3. **Technology stack.** List the verified Java, Spring Boot, Maven, Node, React, TypeScript, Vite, and Tailwind versions. Mention test and CSV libraries as needed.
4. **Prerequisites.** Explain how to obtain a JDK, Node.js with npm, and Git. Show how to confirm versions and explain what Maven Wrapper does.
5. **Installation.** Show how to clone or unpack the project, open a terminal at the repository root, and install frontend dependencies from the lockfile. Explain the wrapper's first-run download.
6. **Configuration.** List the default ports, development proxy, CSV path and override, seed behavior, and how to use a disposable file.
7. **Run the backend.** Give the exact working directory and verified Maven Wrapper startup commands for macOS/Linux and Windows. Show the expected URL and how to stop the server.
8. **Run the frontend.** Explain how to open a second terminal, choose the frontend directory, run Vite, use the displayed URL, and stop it.
9. **API documentation.** Link to Swagger UI and the API specification. Include GET and POST examples with expected responses.
10. **Testing.** Give verified commands for the backend and frontend suites and builds, followed by a browser walkthrough for refresh and restart persistence.
11. **Troubleshooting.** Cover unavailable Java or Node, occupied ports, proxy errors, and CSV path, permission, format, or filesystem failures.
12. **Architecture.** Briefly explain the backend layers, frontend hook and API service, and the CSV write strategy. Link to the detailed design.
13. **Known limitations.** Document one-process ownership, growth costs, and duplicate retry behavior.
14. **AI usage.** Summarize material assistance and link to the AI log.

Use copyable shell blocks with platform differences and working directories identified. Publish observed results after following the directions from a clean checkout.
