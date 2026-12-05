import type { Transaction, TransactionStatus } from '../types/transaction'

const statusStyles: Record<TransactionStatus, string> = {
  Pending: 'bg-amber-50 text-amber-800 ring-amber-200',
  Settled: 'bg-emerald-50 text-emerald-800 ring-emerald-200',
  Failed: 'bg-red-50 text-red-800 ring-red-200',
}

export function TransactionTable({ transactions }: { transactions: Transaction[] }) {
  const hasMoreThanTenRows = transactions.length > 10

  return (
    <div
      className={`overflow-x-auto focus-visible:ring-2 focus-visible:ring-inset focus-visible:ring-teal-700 ${
        hasMoreThanTenRows ? 'max-h-[35rem] overflow-y-auto' : ''
      }`}
      tabIndex={0}
      role="region"
      aria-label="Transaction table"
    >
      <table className="w-full min-w-[690px] text-left text-sm">
        <caption className="sr-only">Transactions in CSV order</caption>
        <thead className="sticky top-0 z-10 h-10 border-y border-slate-200 bg-slate-50 text-xs font-semibold text-slate-600">
          <tr>
            <th scope="col" className="px-6">Transaction Date</th>
            <th scope="col" className="px-6">Account Number</th>
            <th scope="col" className="px-6">Account Holder Name</th>
            <th scope="col" className="px-6 text-right">Amount</th>
            <th scope="col" className="px-6">Status</th>
          </tr>
        </thead>
        <tbody className="divide-y divide-slate-100">
          {transactions.map((transaction, index) => (
            // CSV rows can be identical. Their positions stay stable when new rows are appended.
            <tr key={index} className="h-13 whitespace-nowrap hover:bg-slate-50">
              <td className="px-6 tabular-nums text-slate-600">
                <time dateTime={transaction.transactionDate}>{transaction.transactionDate}</time>
              </td>
              <td className="px-6 font-mono text-xs text-slate-600">{transaction.accountNumber}</td>
              <td className="px-6 font-medium">{transaction.accountHolderName}</td>
              <td className="px-6 text-right tabular-nums font-medium">{transaction.amount}</td>
              <td className="px-6">
                <span className={`inline-flex items-center gap-1.5 rounded-full px-2.5 py-1 text-xs font-semibold ring-1 ring-inset ${statusStyles[transaction.status]}`}>
                  <span aria-hidden="true" className="size-1.5 rounded-full bg-current" />
                  {transaction.status}
                </span>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
