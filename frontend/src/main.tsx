import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { TransactionsPage } from './pages/TransactionsPage'
import './styles.css'

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <TransactionsPage />
  </StrictMode>,
)
