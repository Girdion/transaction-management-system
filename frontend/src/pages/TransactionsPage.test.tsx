import { cleanup, fireEvent, render, screen, waitFor, within } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import type { Transaction } from '../types/transaction'
import { TransactionsPage } from './TransactionsPage'

const draft = {
  transactionDate: '2025-03-11',
  accountNumber: '0042',
  accountHolderName: 'Alex Rivera',
  amount: '125.50',
}

function json(body: unknown, status = 200) {
  return new Response(JSON.stringify(body), { status, headers: { 'Content-Type': 'application/json' } })
}

function fillForm() {
  const form = screen.getByRole('dialog')
  fireEvent.change(within(form).getByLabelText('Transaction Date'), { target: { value: draft.transactionDate } })
  fireEvent.change(within(form).getByLabelText('Account Number'), { target: { value: draft.accountNumber } })
  fireEvent.change(within(form).getByLabelText('Account Holder Name'), { target: { value: draft.accountHolderName } })
  fireEvent.change(within(form).getByLabelText('Amount'), { target: { value: draft.amount } })
}

const fetchMock = vi.fn<typeof fetch>()

beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)

  // jsdom lacks the dialog lifecycle methods. The browser provides modal focus and Escape.
  Object.defineProperties(HTMLDialogElement.prototype, {
    showModal: { configurable: true, value(this: HTMLDialogElement) { this.open = true } },
    close: { configurable: true, value(this: HTMLDialogElement) { this.open = false } },
  })
})

afterEach(() => {
  cleanup()
  vi.unstubAllGlobals()
})

describe('TransactionsPage', () => {
  it('shows loading, the required columns, and all three status labels', async () => {
    const rows: Transaction[] = (['Pending', 'Settled', 'Failed'] as const)
      .map((status) => ({ ...draft, status }))
    fetchMock.mockResolvedValueOnce(json(rows))
    render(<TransactionsPage />)

    expect(screen.getByText('Loading transactions…')).toBeTruthy()
    expect(await screen.findAllByRole('columnheader')).toHaveLength(5)
    for (const name of ['Transaction Date', 'Account Number', 'Account Holder Name', 'Amount', 'Status']) {
      expect(screen.getByRole('columnheader', { name })).toBeTruthy()
    }
    for (const status of ['Pending', 'Settled', 'Failed']) {
      expect(screen.getByText(status)).toBeTruthy()
    }
  })

  it('offers retry after a load error and shows an empty result', async () => {
    fetchMock.mockRejectedValueOnce(new TypeError('Network unavailable')).mockResolvedValueOnce(json([]))
    render(<TransactionsPage />)

    expect((await screen.findByRole('alert')).textContent).toContain('Could not load')
    fireEvent.click(screen.getByRole('button', { name: 'Retry' }))
    expect(await screen.findByText('No transactions yet.')).toBeTruthy()
  })

  it('opens and cancels the modal, restoring focus to the Add button', async () => {
    fetchMock.mockResolvedValueOnce(json([]))
    render(<TransactionsPage />)
    await screen.findByText('No transactions yet.')
    const add = screen.getByRole('button', { name: 'Add transaction' })
    fireEvent.click(add)
    expect(document.activeElement).toBe(screen.getByLabelText('Transaction Date'))
    fireEvent.click(screen.getByRole('button', { name: 'Cancel' }))
    expect(screen.queryByRole('dialog')).toBeNull()
    expect(document.activeElement).toBe(add)
  })

  it('posts a decimal string once and appends the server response', async () => {
    let resolveSave: ((response: Response) => void) | undefined
    fetchMock.mockResolvedValueOnce(json([]))
      .mockImplementationOnce(() => new Promise((resolve) => { resolveSave = resolve }))
    render(<TransactionsPage />)
    await screen.findByText('No transactions yet.')
    fireEvent.click(screen.getByRole('button', { name: 'Add transaction' }))
    fillForm()
    const save = screen.getByRole('button', { name: 'Save transaction' })
    const form = (save as HTMLButtonElement).form!
    fireEvent.submit(form)
    fireEvent.submit(form)

    expect(fetchMock).toHaveBeenCalledTimes(2)
    expect(fetchMock).toHaveBeenLastCalledWith('/transactions', expect.objectContaining({
      method: 'POST',
      body: JSON.stringify(draft),
    }))
    expect((screen.getByRole('button', { name: 'Saving…' }) as HTMLButtonElement).disabled).toBe(true)
    resolveSave?.(json({ ...draft, status: 'Failed' }, 201))
    expect(await screen.findByText('Failed')).toBeTruthy()
    expect(screen.getByText('Transaction added.')).toBeTruthy()
    await waitFor(() => expect(screen.queryByRole('dialog')).toBeNull())
  })

  it('keeps values and shows field feedback after a failed save', async () => {
    fetchMock.mockResolvedValueOnce(json([])).mockResolvedValueOnce(json({
      code: 'VALIDATION_ERROR',
      message: 'Check the transaction fields.',
      fieldErrors: { amount: 'Enter a valid amount.' },
    }, 400))
    render(<TransactionsPage />)
    await screen.findByText('No transactions yet.')
    fireEvent.click(screen.getByRole('button', { name: 'Add transaction' }))
    fillForm()
    fireEvent.click(screen.getByRole('button', { name: 'Save transaction' }))

    expect(await screen.findByText('Enter a valid amount.')).toBeTruthy()
    expect((screen.getByLabelText('Amount') as HTMLInputElement).value).toBe('125.50')
    expect(screen.getByLabelText('Amount').getAttribute('aria-invalid')).toBe('true')
    expect(screen.getByRole('dialog')).toBeTruthy()
  })
})
