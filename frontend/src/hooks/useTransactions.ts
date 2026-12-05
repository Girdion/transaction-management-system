import { useEffect, useRef, useState } from 'react'
import { createTransaction, listTransactions, TransactionApiError } from '../services/transactionService'
import type { CreateTransactionRequest, Transaction } from '../types/transaction'

type LoadState =
  | { status: 'loading' }
  | { status: 'error'; message: string }
  | { status: 'ready'; transactions: Transaction[] }

export function useTransactions() {
  const [state, setState] = useState<LoadState>({ status: 'loading' })
  const [attempt, setAttempt] = useState(0)
  const [isSaving, setIsSaving] = useState(false)
  const saving = useRef(false)

  useEffect(() => {
    const controller = new AbortController()
    listTransactions(controller.signal).then(
      (transactions) => {
        if (!controller.signal.aborted) setState({ status: 'ready', transactions })
      },
      (error: unknown) => {
        if (controller.signal.aborted) return
        setState({
          status: 'error',
          message: error instanceof TransactionApiError ? error.message : 'Could not load transactions. Try again.',
        })
      },
    )
    return () => controller.abort()
  }, [attempt])

  function retry() {
    setState({ status: 'loading' })
    setAttempt((current) => current + 1)
  }

  async function addTransaction(request: CreateTransactionRequest) {
    if (saving.current) return false
    saving.current = true
    setIsSaving(true)
    try {
      const saved = await createTransaction(request)
      setState((current) => current.status === 'ready'
        ? { status: 'ready', transactions: [...current.transactions, saved] }
        : current)
      return true
    } finally {
      saving.current = false
      setIsSaving(false)
    }
  }

  return { state, retry, isSaving, addTransaction }
}
