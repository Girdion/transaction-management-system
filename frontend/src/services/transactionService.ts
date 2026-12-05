import type { CreateTransactionRequest, Transaction, TransactionFieldErrors } from '../types/transaction'

export class TransactionApiError extends Error {
  constructor(message: string, readonly fieldErrors: TransactionFieldErrors = {}) {
    super(message)
  }
}

async function request<T>(options: RequestInit, fallback: string): Promise<T> {
  const response = await fetch('/transactions', {
    ...options,
    headers: { Accept: 'application/json', ...options.headers },
  })

  if (!response.ok) {
    const error: unknown = await response.json().catch(() => null)
    if (error && typeof error === 'object' && 'message' in error && typeof error.message === 'string') {
      const fields = 'fieldErrors' in error && error.fieldErrors && typeof error.fieldErrors === 'object'
        ? error.fieldErrors as TransactionFieldErrors
        : {}
      throw new TransactionApiError(error.message, fields)
    }
    throw new TransactionApiError(fallback)
  }

  return response.json() as Promise<T>
}

export function listTransactions(signal: AbortSignal) {
  return request<Transaction[]>({ signal }, 'Could not load transactions. Try again.')
}

export function createTransaction(transaction: CreateTransactionRequest) {
  return request<Transaction>({
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(transaction),
  }, 'Could not add the transaction. Try again.')
}
