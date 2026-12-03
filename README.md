# Transaction Management System

A software engineering assessment project for listing and adding transactions.

The planned stack is Java and Spring Boot for the API, React and TypeScript with Vite and Tailwind CSS for the frontend, and a CSV file for persistence.

## Run the starter projects

Use JDK 21 and Node.js 24 with npm. Check that your terminal is using them:

```sh
java --version
javac --version
node --version
npm --version
```

On macOS with multiple JDKs, select JDK 21 in the backend terminal before starting:

```sh
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
export PATH="$JAVA_HOME/bin:$PATH"
```

From the repository root, start Spring Boot:

```sh
cd backend
./mvnw spring-boot:run
```

Use `.\mvnw.cmd spring-boot:run` in Windows PowerShell. Maven Wrapper downloads Maven 3.9.12 on the first run. The backend uses port 8080. Open [the health endpoint](http://localhost:8080/health) to check startup. It returns HTTP 200 with `{"status":"UP"}`. [Swagger UI](http://localhost:8080/swagger-ui.html) lists the available endpoints.

In a second terminal, start Vite from the repository root:

```sh
cd frontend
npm ci
npm run dev
```

Open the local URL printed by Vite. Press Ctrl+C to stop either server.

From `backend/`, run `./mvnw verify` to build the backend. From `frontend/`, run `npm run build` to type-check and build the frontend. The starter page displays the project title. Try `GET /transactions` and `POST /transactions` in Swagger UI. See the [API specification](docs/API_SPEC.md) for example requests and error responses. The [implementation plan](docs/TASK_BREAKDOWN.md) tracks the remaining dashboard and testing work.

Spring Boot seeds the 12 sample transactions into `backend/data/transactions.csv` on first startup when run from `backend/`. To use a different file, set `TRANSACTIONS_CSV_PATH` before starting the backend. An existing file is preserved on restart.
