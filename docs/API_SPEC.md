# API specification

## Contract

The backend defaults to `http://localhost:8080`. Override the port with Spring Boot's `SERVER_PORT` and point Vite's proxy at that port when it changes. The frontend uses relative `/transactions` URLs via the Vite development proxy. Success and application error responses use `application/json`. POST requires `Content-Type: application/json`. JSON properties use lower camel case, with dates and amounts encoded as strings. See the [data model](DATA_MODEL.md) for field-level rules.

The planned OpenAPI document is at `/v3/api-docs` and Swagger UI at `/swagger-ui.html` on the backend. The POST schema lists only the four accepted fields, with a string amount, and the response schema enumerates the three status labels.

## GET /health

This optional local startup check returns HTTP 200 with `{"status":"UP"}` when Spring Boot is serving requests. It checks application liveness only.

## GET /transactions

Return all rows in CSV order. There are no query parameters. A header-only file returns `[]`.

**200 OK** with one example row

```json
[
  {
    "transactionDate": "2025-03-01",
    "accountNumber": "7289-3445-1121",
    "accountHolderName": "Maria Johnson",
    "amount": "150.00",
    "status": "Settled"
  }
]
```

## POST /transactions

Accept the four required string fields below. Reject unknown properties, including `status`. Trim the two account text fields and reject blanks. Validate the calendar date and positive decimal before persistence. Return the saved row after the CSV replacement succeeds. There is no individual transaction URL or Location header because the assessment defines no transaction ID.

**Request**

```json
{
  "transactionDate": "2025-03-11",
  "accountNumber": "0042-5678-9012",
  "accountHolderName": "Alex Rivera",
  "amount": "125.5"
}
```

**201 Created** with an example backend-assigned status

```json
{
  "transactionDate": "2025-03-11",
  "accountNumber": "0042-5678-9012",
  "accountHolderName": "Alex Rivera",
  "amount": "125.50",
  "status": "Pending"
}
```

## HTTP status and error codes

| Method | Status | Condition |
| --- | --- | --- |
| GET | 200 OK | All rows returned |
| POST | 201 Created | New row persisted and returned |
| POST | 400 Bad Request | `INVALID_REQUEST` for missing body, malformed JSON, non-object root, wrong field types, or unknown properties |
| POST | 400 Bad Request | `VALIDATION_ERROR` for missing or null fields, blank account fields, invalid dates, or invalid amounts in an otherwise well-formed request |
| POST | 415 Unsupported Media Type | `UNSUPPORTED_MEDIA_TYPE` for absent or unsupported Content-Type when a body is sent |
| GET, POST | 500 Internal Server Error | `STORAGE_ERROR` for missing runtime file after initialization, malformed records, unreadable data, or a failed write |
| GET, POST | 500 Internal Server Error | `INTERNAL_ERROR` for unexpected server failures |

The error envelope has a stable `code`, a display-safe `message`, and optional `fieldErrors` keyed by request property. Spring MVC advice translates framework failures to the same contract. A browser network failure can occur without a JSON response.

```json
{
  "code": "VALIDATION_ERROR",
  "message": "Check the transaction fields and try again.",
  "fieldErrors": {
    "transactionDate": "Enter a valid date in YYYY-MM-DD format.",
    "amount": "Enter a positive amount with up to two decimal places."
  }
}
```

```json
{
  "code": "INVALID_REQUEST",
  "message": "Send a JSON object containing only the four supported fields."
}
```

```json
{
  "code": "STORAGE_ERROR",
  "message": "Transaction storage is unavailable. Try again later."
}
```

## CORS and manual API checks

The development proxy keeps browser requests same-origin. If running the frontend separately without that proxy, explicitly allow the frontend origin, GET, POST, and Content-Type and support the browser's OPTIONS preflight. Direct curl requests do not require CORS.

These example commands are planned checks for a running implementation. Use a disposable CSV when testing writes.

```sh
curl -i http://localhost:8080/transactions

curl -i http://localhost:8080/transactions \
  -H 'Content-Type: application/json' \
  --data '{"transactionDate":"2025-03-11","accountNumber":"0042-5678-9012","accountHolderName":"Alex Rivera","amount":"125.5"}'

curl -i http://localhost:8080/transactions \
  -H 'Content-Type: application/json' \
  --data '{"transactionDate":"2025-02-30","accountNumber":"0042","accountHolderName":"Alex Rivera","amount":"0.001"}'

curl -i http://localhost:8080/transactions
```

Expect 200, 201, 400 with two field errors, then 200 with the new row. On Windows PowerShell, use `curl.exe` or the equivalent PowerShell request syntax.
