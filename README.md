# Transaction Management System

A take-home assessment app for listing and adding transactions. The dashboard shows the date, account number, account holder, amount, and status for each row. **Add transaction** opens a form. Spring Boot assigns Pending, Settled, or Failed and saves the new row to a CSV file.

## Prerequisites

- **JDK 21** for Spring Boot 3.5.16. Install the JDK so both `java` and `javac` are available.
- **Node.js 24** with npm for React 19.3.1, TypeScript 5.9.3, Vite 8.4.1, and Tailwind CSS 4.3.5.
- **Git** to clone the repository, or download and extract the repository ZIP.
- Internet access on first setup. The included Maven Wrapper downloads Maven 3.9.12 and the backend dependencies. npm downloads the frontend dependencies from the committed lockfile.

Verify your tools in a terminal:

```sh
java -version
javac -version
node --version
npm --version
```

On macOS with multiple JDKs, select JDK 21 before running Maven:

```sh
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
export PATH="$JAVA_HOME/bin:$PATH"
```

## Install and run

Clone the repository or open the extracted project folder:

```sh
git clone https://github.com/Girdion/transaction-management-system.git
cd transaction-management-system
```

1. In the first terminal, start the backend:

   ```sh
   cd backend
   ./mvnw spring-boot:run
   ```

   In Windows PowerShell, use `.\mvnw.cmd spring-boot:run`. Leave the terminal open. Spring Boot listens on port 8080. [Backend health check](http://localhost:8080/health)

2. In a second terminal opened at the project root, install dependencies and start the frontend:

   ```sh
   cd frontend
   npm ci
   npm run dev
   ```

3. Open the **Local** URL printed by Vite, usually `http://localhost:5173/`. Press **Ctrl+C** in each terminal to stop its server.

## Configuration

| Setting | Where to set it | Default |
| --- | --- | --- |
| `TRANSACTIONS_CSV_PATH` | Backend environment | `data/transactions.csv` relative to the backend working directory |
| `SERVER_PORT` | Backend environment | `8080` |
| `TRANSACTIONS_API_TARGET` | Frontend environment | `http://127.0.0.1:8080` |

On the first start, Spring Boot creates the working CSV from the bundled 12 sample rows if the file is missing. When started from `backend/`, the working file is `backend/data/transactions.csv`. Existing files survive restarts. For a fresh test dataset, point `TRANSACTIONS_CSV_PATH` at a new file path. Browser requests go through Vite’s proxy.

If port 8080 is occupied, set `SERVER_PORT=8081` in the backend terminal and `TRANSACTIONS_API_TARGET=http://127.0.0.1:8081` in the frontend terminal before starting the servers. On macOS/Linux, use `export NAME=value`. In PowerShell, use `$env:NAME = "value"`. If Vite chooses another port, use the URL it prints.

## API

| Endpoint | Successful response |
| --- | --- |
| `GET /health` | **200** with `{"status":"UP"}` |
| `GET /transactions` | **200** with all stored transactions in CSV order |
| `POST /transactions` | **201** with the saved row and its assigned status |

In Swagger UI, expand an endpoint, choose **Try it out**, and select **Execute**. For POST, send the four fields shown below. Amounts travel as decimal strings, and account numbers stay strings to preserve leading zeros. [Swagger UI](http://localhost:8080/swagger-ui.html) · [API requests, responses, errors, and curl examples](docs/API_SPEC.md)

```json
{
  "transactionDate": "2025-03-11",
  "accountNumber": "0042-5678-9012",
  "accountHolderName": "Alex Rivera",
  "amount": "125.50"
}
```

## Testing

Run the automated tests and builds:

| From | Tests | Build |
| --- | --- | --- |
| `backend/` | `./mvnw test` | `./mvnw verify` |
| `frontend/` | `npm test` | `npm run build` |

Use `.\mvnw.cmd` in place of `./mvnw` on Windows PowerShell. The backend tests use temporary CSV files. The frontend tests simulate API responses, so both suites can run without starting the servers.

For a manual end-to-end check, start both servers with a fresh CSV path. Confirm the page displays 12 sample rows, then add one transaction through the modal. Check that the new row and one of the three status labels appear. Refresh the page and restart the backend with the same CSV path. Confirm the row still appears. Use **Tab** to reach **Add transaction**, open it with **Enter**, and press **Escape** to dismiss it. On a narrow screen, the table can scroll horizontally. When there are more than ten records, scroll within the table to see later rows.

## Architecture and limits

The React page uses a hook and a Fetch client to call Spring MVC. The controller delegates to the service for business rules and status assignment. The repository keeps the exact CSV header and coordinates file access with a lock and atomic replacement. Run a single backend instance per CSV file. Each save rewrites the small CSV, so the storage design suits the assessment dataset. [Architecture](docs/ARCHITECTURE.md) · [Data model](docs/DATA_MODEL.md)

If the table cannot load, check the health endpoint and the Vite proxy target. If storage fails, confirm the CSV directory is writable and the file has the required header and valid rows. For an occupied port, use the overrides above.

## AI usage

OpenAI Codex assisted with planning, implementation, tests, and documentation. The [AI usage log](docs/AI_USAGE.md) records the changes and verification performed.
