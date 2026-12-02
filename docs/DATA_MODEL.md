# Data model

## Domain record and status

| Java field | Type | Rationale |
| --- | --- | --- |
| `transactionDate` | `LocalDate` | Represents a calendar day without a time zone. |
| `accountNumber` | `String` | Preserves leading zeros and separators. |
| `accountHolderName` | `String` | Supports Unicode text, spaces, and punctuation. |
| `amount` | `BigDecimal` | Represents decimal values exactly and supports explicit scale. |
| `status` | `TransactionStatus` | Limits the domain to three statuses. |

Use an immutable Java `Transaction` record. Define explicit labels on `TransactionStatus` and use them in JSON and CSV.

| Enum constant | Serialized label | Badge color |
| --- | --- | --- |
| `PENDING` | Pending | Yellow |
| `SETTLED` | Settled | Green |
| `FAILED` | Failed | Red |

The service chooses each status with equal probability on creation. Stored transactions retain their status on read. A saved transaction with status Failed is still a successful API creation.

## DTOs and frontend types

`CreateTransactionRequest` is a Java record with four required `String` fields. Keeping date and amount as text at the HTTP boundary allows validation of their original representation. `TransactionResponse` is a separate record containing the same four fields as formatted strings and a fifth string, `status`, mapped from the enum. Match JSON and TypeScript on lower camel case.

```typescript
type TransactionStatus = 'Pending' | 'Settled' | 'Failed'

interface CreateTransactionRequest {
  transactionDate: string
  accountNumber: string
  accountHolderName: string
  amount: string
}

interface TransactionResponse extends CreateTransactionRequest {
  status: TransactionStatus
}

interface ApiErrorResponse {
  code: string
  message: string
  fieldErrors?: Partial<Record<keyof CreateTransactionRequest, string>>
}
```

The number input supplies its string `value`. Submit it directly and render the server's formatted amount directly. Dates also stay strings in the UI to avoid time-zone shifts.

## Validation and formatting

| Field | Rule |
| --- | --- |
| `transactionDate` | Require exactly four year digits, two month digits, and two day digits separated by hyphens. Parse strictly into `LocalDate` using the proleptic year pattern `uuuu-MM-dd`. Accept years 0001–9999 and valid past and future dates. |
| `accountNumber` | Strip surrounding whitespace and require nonblank text. Preserve the remaining value, including leading zeros and hyphens. Reject embedded carriage returns or newlines. |
| `accountHolderName` | Strip surrounding whitespace and require nonblank text. Allow Unicode, commas, and quotes. Reject embedded carriage returns or newlines. |
| `amount` | Require a positive plain decimal with at least one digit before the optional decimal point and one or two digits after it when present. Accept `125`, `125.5`, and `125.50`. Reject whitespace, signs, grouping separators, exponent notation, zero, and excess fractional digits. Parse from text into `BigDecimal`, set scale to two with `RoundingMode.UNNECESSARY`, and output using `toPlainString()`. |
| `status` | Required in persisted and response records. Reject it as an unsupported POST field. |

Reject unknown request keys and wrong JSON value types. Treat missing and null required values as field validation failures when the rest of the JSON shape is valid. Use Jakarta Bean Validation for required fields and simple format checks and service logic for strict date parsing and amount normalization. Collect field failures from the same validation pass so a request with both an invalid date and amount can report both. The assessment leaves currency, allowed signs, maximum amounts, account format, and date range open. The plan assumes positive amounts, scale two, no separate business maximum, and no currency symbol. Account numbers and rows may repeat. There is no persisted ID.

## CSV mapping and integrity

Use this exact header and column order. A header by itself is a valid empty dataset.

```csv
Transaction Date,Account Number,Account Holder Name,Amount,Status
2025-03-01,7289-3445-1121,Maria Johnson,150.00,Settled
2025-03-11,0042-5678-9012,"Rivera, Alex ""AJ""",125.50,Pending
```

| CSV column | Domain field | Encoding |
| --- | --- | --- |
| Transaction Date | `transactionDate` | `YYYY-MM-DD` calendar date |
| Account Number | `accountNumber` | Text with standard CSV escaping when needed |
| Account Holder Name | `accountHolderName` | UTF-8 text with standard CSV escaping when needed |
| Amount | `amount` | Plain decimal with two fractional digits for new rows |
| Status | `status` | Exact title-case label |

During reads, parse amounts with zero, one, or two fractional digits and normalize them for API output. Preserve existing valid field values and row order when rewriting, including their decimal text. Check the exact header, five fields per record, nonblank account text, strict dates, amounts, and recognized statuses. Apache Commons CSV handles quoted fields and doubled quotes. A malformed record fails the operation. The repository keeps existing field values until a complete validated replacement is ready to publish. See the [persistence design](ARCHITECTURE.md#csv-lifecycle-and-concurrency) and [JSON examples](API_SPEC.md).
