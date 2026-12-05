export type TransactionStatus = 'Pending' | 'Settled' | 'Failed'

export interface CreateTransactionRequest {
  transactionDate: string
  accountNumber: string
  accountHolderName: string
  amount: string
}

export interface Transaction extends CreateTransactionRequest {
  status: TransactionStatus
}

export type TransactionFieldErrors = Partial<Record<keyof CreateTransactionRequest, string>>
