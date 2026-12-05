import { useState } from 'react'
import { AddTransactionModal } from '../components/AddTransactionModal'
import { TransactionTable } from '../components/TransactionTable'
import { useTransactions } from '../hooks/useTransactions'
import type { CreateTransactionRequest } from '../types/transaction'

export function TransactionsPage() {
  const { state, retry, addTransaction, isSaving } = useTransactions()
  const [modalOpen, setModalOpen] = useState(false)
  const [notice, setNotice] = useState('')

  async function save(request: CreateTransactionRequest) {
    const added = await addTransaction(request)
    if (added) setNotice('Transaction added.')
    return added
  }

  return (
    <>
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-6xl items-center gap-3 px-5 py-4 sm:px-8">
          <span aria-hidden="true" className="grid size-9 place-items-center rounded-lg bg-teal-900 text-white">
            <span className="grid gap-1">
              <span className="h-0.5 w-4 rounded bg-current" />
              <span className="h-0.5 w-4 rounded bg-current" />
              <span className="h-0.5 w-2.5 rounded bg-current" />
            </span>
          </span>
          <span className="text-sm font-semibold">Transaction Management</span>
        </div>
      </header>
      <main className="mx-auto max-w-6xl px-5 py-8 sm:px-8 sm:py-12">
        <div className="mb-6 flex flex-wrap items-end justify-between gap-4">
          <div>
            <h1 className="text-3xl font-semibold tracking-tight sm:text-4xl">Transactions</h1>
          </div>
          <button
            type="button"
            disabled={state.status !== 'ready'}
            onClick={(event) => {
              event.currentTarget.focus()
              setNotice('')
              setModalOpen(true)
            }}
            className="button button-primary"
          >
            <span aria-hidden="true" className="text-lg leading-none">+</span> Add transaction
          </button>
        </div>
        <div role="status" className={notice ? 'mb-4 rounded-lg bg-emerald-50 px-4 py-3 text-sm text-emerald-800' : 'sr-only'}>
          {notice}
        </div>
        <section aria-label="Transaction records" className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm">
          {state.status === 'loading' && <p role="status" className="px-6 py-12 text-center text-sm text-slate-600">Loading transactions…</p>}
          {state.status === 'error' && (
            <div className="px-6 py-12 text-center">
              <p role="alert" className="mb-4 text-sm text-red-800">{state.message}</p>
              <button type="button" onClick={retry} className="button button-secondary">Retry</button>
            </div>
          )}
          {state.status === 'ready' && (
            <>
              <div className="flex items-center justify-between gap-4 px-6 py-4">
                <h2 className="text-sm font-semibold">Transaction history</h2>
                <p className="text-xs text-slate-600">{state.transactions.length} {state.transactions.length === 1 ? 'record' : 'records'}</p>
              </div>
              {state.transactions.length === 0
                ? <p className="border-t border-slate-200 px-6 py-12 text-center text-sm text-slate-600">No transactions yet.</p>
                : <TransactionTable transactions={state.transactions} />}
            </>
          )}
        </section>
      </main>
      {modalOpen && <AddTransactionModal isSaving={isSaving} onClose={() => setModalOpen(false)} onSave={save} />}
    </>
  )
}
