import { useEffect, useRef, useState, type FormEvent } from 'react'
import { TransactionApiError } from '../services/transactionService'
import type { CreateTransactionRequest, TransactionFieldErrors } from '../types/transaction'

const fields = [
  { name: 'transactionDate', label: 'Transaction Date', type: 'date' },
  { name: 'accountNumber', label: 'Account Number', type: 'text' },
  { name: 'accountHolderName', label: 'Account Holder Name', type: 'text' },
  { name: 'amount', label: 'Amount', type: 'number' },
] as const

interface Props {
  isSaving: boolean
  onClose: () => void
  onSave: (request: CreateTransactionRequest) => Promise<boolean>
}

export function AddTransactionModal({ isSaving, onClose, onSave }: Props) {
  const dialog = useRef<HTMLDialogElement>(null)
  const firstField = useRef<HTMLInputElement>(null)
  const [error, setError] = useState<TransactionApiError | null>(null)

  useEffect(() => {
    const element = dialog.current
    const opener = document.activeElement
    element?.showModal()
    firstField.current?.focus()
    return () => {
      element?.close()
      if (opener instanceof HTMLElement) opener.focus()
    }
  }, [])

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (isSaving) return

    const data = new FormData(event.currentTarget)
    const request = {
      transactionDate: String(data.get('transactionDate')),
      accountNumber: String(data.get('accountNumber')),
      accountHolderName: String(data.get('accountHolderName')),
      amount: String(data.get('amount')),
    }
    setError(null)
    try {
      if (await onSave(request)) onClose()
    } catch (failure) {
      setError(failure instanceof TransactionApiError
        ? failure
        : new TransactionApiError('Could not add the transaction. Check your connection and try again.'))
    }
  }

  const fieldErrors: TransactionFieldErrors = error?.fieldErrors ?? {}

  return (
    <dialog
      ref={dialog}
      aria-labelledby="add-transaction-title"
      onCancel={(event) => {
        event.preventDefault()
        if (!isSaving) onClose()
      }}
      className="fixed inset-0 m-auto max-h-[calc(100%-2rem)] w-[calc(100%-2rem)] max-w-md overflow-y-auto rounded-2xl bg-white p-0 text-slate-900 shadow-2xl backdrop:bg-slate-950/45"
    >
      <form onSubmit={submit} aria-busy={isSaving}>
        <div className="border-b border-slate-200 px-6 py-5">
          <h2 id="add-transaction-title" className="text-xl font-semibold tracking-tight">Add transaction</h2>
        </div>
        <div className="grid gap-4 px-6 py-5">
          {error && <p role="alert" className="rounded-lg bg-red-50 p-3 text-sm text-red-800">{error.message}</p>}
          {fields.map(({ name, label, type }) => (
            <div key={name}>
              <label htmlFor={name} className="mb-1.5 block text-sm font-medium">{label}</label>
              <input
                ref={name === 'transactionDate' ? firstField : undefined}
                id={name}
                name={name}
                type={type}
                required
                readOnly={isSaving}
                min={name === 'amount' ? '0.01' : undefined}
                step={name === 'amount' ? '0.01' : undefined}
                aria-invalid={fieldErrors[name] ? true : undefined}
                aria-describedby={fieldErrors[name] ? `${name}-error` : undefined}
                className="w-full rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm outline-offset-2 focus-visible:outline-2 focus-visible:outline-teal-700 aria-invalid:border-red-600"
              />
              {fieldErrors[name] && <p id={`${name}-error`} className="mt-1.5 text-sm text-red-800">{fieldErrors[name]}</p>}
            </div>
          ))}
        </div>
        <div className="flex justify-end gap-3 border-t border-slate-200 bg-slate-50 px-6 py-4">
          <button type="button" onClick={onClose} disabled={isSaving} className="button button-secondary">Cancel</button>
          <button type="submit" disabled={isSaving} className="button button-primary">
            {isSaving ? 'Saving…' : 'Save transaction'}
          </button>
        </div>
      </form>
    </dialog>
  )
}
