
import { useState } from 'react'
import { useMonthlyReport } from '../hooks/useMonthlyReport'
import {
  downloadMonthlyReportCsv,
  downloadMonthlyReportPdf,
} from '../api/reportApi'

function getCurrentMonth() {
  const now = new Date()
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`
}

function formatCurrency(value) {
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 2,
  }).format(value ?? 0)
}

function formatMonth(month) {
  return new Date(`${month}-01T00:00:00`).toLocaleDateString('en-IN', {
    month: 'long',
    year: 'numeric',
  })
}

function Reports() {
  const [selectedMonth, setSelectedMonth] = useState(getCurrentMonth)
  const [exporting, setExporting] = useState('')

  // Backend expects the first day of the selected month.
  const monthParam = `${selectedMonth}-01`

  const { data, isLoading, isError, error } = useMonthlyReport(monthParam)

  async function handleExport(format) {
    try {
      setExporting(format)

      const blob =
        format === 'csv'
          ? await downloadMonthlyReportCsv(monthParam)
          : await downloadMonthlyReportPdf(monthParam)

      const url = window.URL.createObjectURL(blob)
      const link = document.createElement('a')

      link.href = url
      link.download = `pennywise-report-${selectedMonth}.${format}`

      document.body.appendChild(link)
      link.click()
      link.remove()

      window.URL.revokeObjectURL(url)
    } catch (err) {
      console.error('Report export failed:', err)
      alert('Unable to export the report. Please try again.')
    } finally {
      setExporting('')
    }
  }

  return (
    <div className="space-y-8">
      {/* Header */}
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
        <div>
          <h1 className="text-2xl font-semibold text-white">
            Monthly Reports
          </h1>
          <p className="mt-1 text-sm text-text-secondary">
            Review your financial performance.
          </p>
        </div>

        <input
          type="month"
          value={selectedMonth}
          onChange={(e) => setSelectedMonth(e.target.value)}
          className="rounded-lg border border-border bg-surface px-4 py-2 text-white outline-none focus:border-primary"
        />
      </div>

      {/* Loading and error states */}
      {isLoading && (
        <p className="text-text-secondary">Loading monthly report...</p>
      )}

      {isError && (
        <div className="rounded-xl border border-expense/30 bg-surface p-5">
          <p className="font-medium text-expense">
            Unable to load the report.
          </p>
          <p className="mt-1 text-sm text-text-secondary">
            {error?.message || 'Please check your backend connection.'}
          </p>
        </div>
      )}

      {/* Report content */}
      {data && !isLoading && (
        <>
          {/* Summary cards */}
          <div>
            <h2 className="mb-4 text-lg font-medium text-white">
              {formatMonth(selectedMonth)} Overview
            </h2>

            <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
              <SummaryCard
                title="Total Income"
                value={formatCurrency(data.totalIncome)}
                color="text-income"
              />

              <SummaryCard
                title="Total Expenses"
                value={formatCurrency(data.totalExpenses)}
                color="text-expense"
              />

              <SummaryCard
                title="Net Balance"
                value={formatCurrency(data.balance)}
                color={data.balance >= 0 ? 'text-primary' : 'text-expense'}
              />
            </div>
          </div>

          {/* Budget summary */}
          <section className="rounded-xl border border-border bg-surface p-5">
            <h2 className="text-lg font-medium text-white">
              Budget Performance
            </h2>

            {data.budget ? (
              <div className="mt-5 space-y-4">
                <div className="grid gap-4 sm:grid-cols-3">
                  <SummaryCard
                    title="Budget Limit"
                    value={formatCurrency(data.budget.limit)}
                  />

                  <SummaryCard
                    title="Amount Spent"
                    value={formatCurrency(data.budget.spent)}
                    color="text-expense"
                  />

                  <SummaryCard
                    title="Remaining"
                    value={formatCurrency(data.budget.remaining)}
                    color={
                      data.budget.remaining >= 0
                        ? 'text-income'
                        : 'text-expense'
                    }
                  />
                </div>

                <div>
                  <div className="mb-2 flex justify-between text-sm">
                    <span className="text-text-secondary">
                      Budget utilisation
                    </span>
                    <span className="font-medium text-white">
                      {Number(data.budget.percentageUsed).toFixed(1)}%
                    </span>
                  </div>

                  <div className="h-3 overflow-hidden rounded-full bg-elevated">
                    <div
                      className={`h-full rounded-full ${
                        data.budget.percentageUsed > 100
                          ? 'bg-expense'
                          : 'bg-primary'
                      }`}
                      style={{
                        width: `${Math.min(
                          Math.max(data.budget.percentageUsed, 0),
                          100
                        )}%`,
                      }}
                    />
                  </div>

                  {data.budget.percentageUsed > 100 && (
                    <p className="mt-2 text-sm text-expense">
                      You have exceeded your monthly budget.
                    </p>
                  )}
                </div>
              </div>
            ) : (
              <p className="mt-4 text-sm text-text-secondary">
                No overall budget has been set for this month.
              </p>
            )}
          </section>

          {/* Highest spending category */}
          <section className="rounded-xl border border-border bg-surface p-5">
            <h2 className="text-lg font-medium text-white">
              Highest Spending Category
            </h2>

            {data.highestSpendingCategory ? (
              <div className="mt-4 flex items-center justify-between gap-4">
                <div>
                  <p className="font-medium text-white">
                    {data.highestSpendingCategory.categoryName}
                  </p>
                  <p className="mt-1 text-sm text-text-secondary">
                    Highest expense category this month
                  </p>
                </div>

                <p className="text-xl font-semibold text-expense">
                  {formatCurrency(data.highestSpendingCategory.amount)}
                </p>
              </div>
            ) : (
              <p className="mt-4 text-sm text-text-secondary">
                No categorized expenses found for this month.
              </p>
            )}
          </section>

          {/* Export actions */}
          <section className="rounded-xl border border-border bg-surface p-5">
            <h2 className="text-lg font-medium text-white">
              Export Report
            </h2>

            <p className="mt-1 text-sm text-text-secondary">
              Download your {formatMonth(selectedMonth)} financial report.
            </p>

            <div className="mt-5 flex flex-wrap gap-3">
              <button
                onClick={() => handleExport('csv')}
                disabled={Boolean(exporting)}
                className="rounded-lg bg-primary px-5 py-2.5 font-medium text-background transition hover:opacity-90 disabled:cursor-not-allowed disabled:opacity-50"
              >
                {exporting === 'csv' ? 'Exporting...' : 'Download CSV'}
              </button>

              <button
                onClick={() => handleExport('pdf')}
                disabled={Boolean(exporting)}
                className="rounded-lg border border-border px-5 py-2.5 font-medium text-white transition hover:bg-elevated disabled:cursor-not-allowed disabled:opacity-50"
              >
                {exporting === 'pdf' ? 'Exporting...' : 'Download PDF'}
              </button>
            </div>
          </section>
        </>
      )}
    </div>
  )
}

function SummaryCard({ title, value, color = 'text-white' }) {
  return (
    <div className="rounded-xl border border-border bg-surface p-5">
      <p className="text-sm text-text-secondary">{title}</p>
      <p className={`mt-3 text-2xl font-semibold ${color}`}>
        {value}
      </p>
    </div>
  )
}

export default Reports
