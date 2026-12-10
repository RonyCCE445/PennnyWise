
import { useLocation } from 'react-router-dom'
import { CalendarDays } from 'lucide-react'

const pageTitles = {
  '/': 'Dashboard',
  '/transactions': 'Transactions',
  '/categories': 'Categories',
  '/budgets': 'Budgets',
  '/reports': 'Reports',
}

function Topbar() {
  const location = useLocation()
  const title = pageTitles[location.pathname] || 'PennyWise'

  const currentMonth = new Date().toISOString().slice(0, 7)

  return (
    <header className="flex min-h-20 items-center justify-between gap-4 border-b border-[var(--color-border)] px-5 md:px-9">

      <div>
        <p className="text-xs text-[var(--color-text-secondary)]">
          Workspace / {title}
        </p>
        <h2 className="mt-1 text-xl font-semibold text-white">
          {title}
        </h2>
      </div>

      <div className="flex items-center gap-2 rounded-xl border border-[var(--color-border)] bg-[var(--color-surface)] px-3 py-2">
        <CalendarDays
          size={17}
          className="text-[var(--color-primary)]"
        />

        <input
          type="month"
          defaultValue={currentMonth}
          className="w-32 bg-transparent text-sm text-white outline-none"
          aria-label="Select month"
        />
      </div>

    </header>
  )
}

export default Topbar
