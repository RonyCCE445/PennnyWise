
import { motion } from 'framer-motion'

import { useMonthlyReport } from '../hooks/useMonthlyReport'
import { useTransactions } from '../hooks/useTransactions'

import {
  ArrowDownRight,
  ArrowUpRight,
  Wallet,
  PiggyBank,
  TrendingUp,
  Utensils,
  Receipt,
} from 'lucide-react'

import {
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
  Tooltip,
} from 'recharts'

const CHART_COLORS = [
  '#55D6A3',
  '#48C9B0',
  '#F28B82',
  '#F6C177',
  '#A78BFA',
  '#60A5FA',
]

// Dashboard entrance animation
const containerVariants = {
  hidden: { opacity: 0 },
  visible: {
    opacity: 1,
    transition: {
      staggerChildren: 0.1,
    },
  },
}

const cardVariants = {
  hidden: {
    opacity: 0,
    y: 14,
  },
  visible: {
    opacity: 1,
    y: 0,
    transition: {
      duration: 0.35,
      ease: 'easeOut',
    },
  },
}

function formatCurrency(amount) {
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 0,
  }).format(amount ?? 0)
}

function formatDate(dateString) {
  return new Date(`${dateString}T00:00:00`).toLocaleDateString(
    'en-IN',
    {
      day: 'numeric',
      month: 'short',
      year: 'numeric',
    }
  )
}

function SummaryCard({ title, amount, icon: Icon, color, description }) {
  return (
    <motion.div
      variants={cardVariants}
      className="rounded-2xl border border-border bg-surface p-5"
    >
      <div className="flex items-center justify-between">
        <p className="text-sm text-text-secondary">{title}</p>

        <div className={`rounded-xl p-2 ${color}`}>
          <Icon size={20} />
        </div>
      </div>

      <h2 className="mt-5 text-2xl font-semibold text-text-primary">
        {formatCurrency(amount)}
      </h2>

      <p className="mt-2 text-xs text-text-secondary">{description}</p>
    </motion.div>
  )
}

function Dashboard() {
  const today = new Date()

  const month = `${today.getFullYear()}-${String(
    today.getMonth() + 1
  ).padStart(2, '0')}-01`

  const {
    data: report,
    isLoading: reportLoading,
    isError: reportError,
    error: reportErrorMessage,
  } = useMonthlyReport(month)

  const {
    data: transactions,
    isLoading: transactionsLoading,
    isError: transactionsError,
    error: transactionsErrorMessage,
  } = useTransactions()

  if (reportLoading || transactionsLoading) {
    return (
      <p className="text-text-secondary">
        Loading your financial overview...
      </p>
    )
  }

  if (reportError || transactionsError) {
    return (
      <div className="rounded-xl border border-expense/30 bg-expense/10 p-5 text-expense">
        <h2 className="font-semibold">
          Unable to load dashboard
        </h2>

        <p className="mt-2 text-sm">
          {reportErrorMessage?.message ||
            transactionsErrorMessage?.message}
        </p>
      </div>
    )
  }

  const budget = report.budget
  const budgetPercentage = budget?.percentageUsed ?? 0
  const progressWidth = Math.min(
    Math.max(budgetPercentage, 0),
    100
  )

  // Sort all transactions by date, newest first.
  const sortedTransactions = [...transactions].sort(
    (a, b) => new Date(b.date) - new Date(a.date)
  )

  // Show the latest five transactions.
  const recentTransactions = sortedTransactions.slice(0, 5)

  // Only include expenses from the selected reporting month.
  const monthlyExpenses = transactions.filter(
    (transaction) =>
      transaction.type === 'EXPENSE' &&
      transaction.date.startsWith(month.slice(0, 7))
  )

  // Group expenses by category.
  const categoryTotals = monthlyExpenses.reduce((acc, transaction) => {
    const category = transaction.categoryName || 'Uncategorized'

    acc[category] =
      (acc[category] || 0) + Number(transaction.amount)

    return acc
  }, {})

  const expenseChartData = Object.entries(categoryTotals).map(
    ([name, amount]) => ({
      name,
      amount,
    })
  )

  const balanceColor =
    report.balance >= 0 ? 'text-income' : 'text-expense'

  return (
    <div className="space-y-7">

      {/* Welcome */}
      <motion.section
        variants={containerVariants}
        initial="hidden"
        animate="visible"
      >
        <motion.div variants={cardVariants}>
          <h1 className="text-2xl font-semibold text-text-primary">
            Your financial overview
          </h1>

          <p className="mt-1 text-sm text-text-secondary">
            Here's how your money is looking this month.
          </p>
        </motion.div>
      </motion.section>

      {/* Financial summary */}
      <motion.section
        variants={containerVariants}
        initial="hidden"
        animate="visible"
        className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-3"
      >
        <SummaryCard
          title="Total Income"
          amount={report.totalIncome}
          icon={ArrowDownRight}
          color="bg-income/10 text-income"
          description="Money received this month"
        />

        <SummaryCard
          title="Total Expenses"
          amount={report.totalExpenses}
          icon={ArrowUpRight}
          color="bg-expense/10 text-expense"
          description="Money spent this month"
        />

        <motion.div
          variants={cardVariants}
          className="rounded-2xl border border-border bg-surface p-5"
        >
          <div className="flex items-center justify-between">
            <p className="text-sm text-text-secondary">
              Current Balance
            </p>

            <div className="rounded-xl bg-primary/10 p-2 text-primary">
              <Wallet size={20} />
            </div>
          </div>

          <h2 className={`mt-5 text-2xl font-semibold ${balanceColor}`}>
            {formatCurrency(report.balance)}
          </h2>

          <p className="mt-2 text-xs text-text-secondary">
            Income minus expenses
          </p>
        </motion.div>
      </motion.section>

      {/* Budget and highest spending category */}
      <motion.section
        variants={containerVariants}
        initial="hidden"
        animate="visible"
        className="grid grid-cols-1 gap-4 xl:grid-cols-2"
      >
        {/* Monthly budget */}
        <motion.div
          variants={cardVariants}
          className="rounded-2xl border border-border bg-surface p-6"
        >
          <div className="flex items-center justify-between">
            <div>
              <p className="text-sm text-text-secondary">
                Monthly budget
              </p>

              <h2 className="mt-2 text-2xl font-semibold text-text-primary">
                {budget ? formatCurrency(budget.remaining) : 'Not set'}
              </h2>

              <p className="mt-1 text-xs text-text-secondary">
                {budget
                  ? 'Remaining budget'
                  : 'Set a budget to start tracking spending'}
              </p>
            </div>

            <div className="rounded-xl bg-primary/10 p-3 text-primary">
              <PiggyBank size={24} />
            </div>
          </div>

          {budget && (
            <>
              <div className="mt-7 flex items-center justify-between text-sm">
                <span className="text-text-secondary">
                  {formatCurrency(budget.spent)} spent
                </span>

                <span className="font-medium text-text-primary">
                  {budgetPercentage}% used
                </span>
              </div>

              <div className="mt-3 h-3 overflow-hidden rounded-full bg-elevated">
                <motion.div
                  initial={{ width: 0 }}
                  animate={{ width: `${progressWidth}%` }}
                  transition={{
                    duration: 0.8,
                    ease: 'easeOut',
                    delay: 0.3,
                  }}
                  className={`h-full rounded-full ${
                    budgetPercentage > 100
                      ? 'bg-expense'
                      : 'bg-primary'
                  }`}
                />
              </div>

              <div className="mt-3 flex justify-between text-xs text-text-secondary">
                <span>Budget: {formatCurrency(budget.limit)}</span>

                <span>
                  {budgetPercentage > 100
                    ? 'Budget exceeded'
                    : 'On track'}
                </span>
              </div>
            </>
          )}
        </motion.div>

        {/* Highest spending category */}
        <motion.div
          variants={cardVariants}
          className="rounded-2xl border border-border bg-surface p-6"
        >
          <div className="flex items-center justify-between">
            <div>
              <p className="text-sm text-text-secondary">
                Highest spending category
              </p>

              <h2 className="mt-2 text-2xl font-semibold text-text-primary">
                {report.highestSpendingCategory?.categoryName ??
                  'No expenses yet'}
              </h2>

              <p className="mt-1 text-xs text-text-secondary">
                Your biggest expense category this month
              </p>
            </div>

            <div className="rounded-xl bg-expense/10 p-3 text-expense">
              <Utensils size={24} />
            </div>
          </div>

          <div className="mt-7">
            <p className="text-3xl font-semibold text-text-primary">
              {formatCurrency(report.highestSpendingCategory?.amount)}
            </p>

            <p className="mt-2 text-xs text-text-secondary">
              Spending in this category
            </p>
          </div>
        </motion.div>
      </motion.section>

      {/* Charts and recent transactions */}
      <motion.section
        variants={containerVariants}
        initial="hidden"
        animate="visible"
        className="grid grid-cols-1 gap-4 xl:grid-cols-2"
      >

        {/* Expense breakdown */}
        <motion.div
          variants={cardVariants}
          className="rounded-2xl border border-border bg-surface p-6"
        >
          <div className="flex items-center gap-2">
            <TrendingUp size={18} className="text-primary" />

            <h2 className="font-semibold text-text-primary">
              Expense breakdown
            </h2>
          </div>

          {expenseChartData.length === 0 ? (
            <p className="mt-6 text-sm text-text-secondary">
              No expenses recorded this month.
            </p>
          ) : (
            <div className="mt-4">
              <div className="h-56">
                <ResponsiveContainer width="100%" height="100%">
                  <PieChart>
                    <Pie
                      data={expenseChartData}
                      dataKey="amount"
                      nameKey="name"
                      cx="50%"
                      cy="50%"
                      innerRadius={58}
                      outerRadius={85}
                      paddingAngle={4}
                      stroke="none"
                    >
                      {expenseChartData.map((entry, index) => (
                        <Cell
                          key={entry.name}
                          fill={CHART_COLORS[index % CHART_COLORS.length]}
                        />
                      ))}
                    </Pie>

                    <Tooltip
                      formatter={(value) => formatCurrency(value)}
                      contentStyle={{
                        backgroundColor: '#1A2230',
                        border: '1px solid #2B3545',
                        borderRadius: '12px',
                        color: '#F1F5F9',
                      }}
                    />
                  </PieChart>
                </ResponsiveContainer>
              </div>

              <div className="mt-4 space-y-3">
                {expenseChartData.map((category, index) => (
                  <div
                    key={category.name}
                    className="flex items-center justify-between text-sm"
                  >
                    <div className="flex items-center gap-2">
                      <span
                        className="h-3 w-3 rounded-full"
                        style={{
                          backgroundColor:
                            CHART_COLORS[index % CHART_COLORS.length],
                        }}
                      />

                      <span className="text-text-secondary">
                        {category.name}
                      </span>
                    </div>

                    <span className="font-medium text-text-primary">
                      {formatCurrency(category.amount)}
                    </span>
                  </div>
                ))}
              </div>
            </div>
          )}
        </motion.div>

        {/* Recent transactions */}
        <motion.div
          variants={cardVariants}
          className="rounded-2xl border border-border bg-surface p-6"
        >
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2">
              <Receipt size={18} className="text-primary" />

              <h2 className="font-semibold text-text-primary">
                Recent transactions
              </h2>
            </div>
          </div>

          {recentTransactions.length === 0 ? (
            <p className="mt-6 text-sm text-text-secondary">
              No transactions recorded yet.
            </p>
          ) : (
            <div className="mt-5 space-y-4">
              {recentTransactions.map((transaction) => {
                const isIncome = transaction.type === 'INCOME'

                return (
                  <div
                    key={transaction.id}
                    className="flex items-center justify-between gap-3"
                  >
                    <div className="flex min-w-0 items-center gap-3">
                      <div
                        className={`rounded-xl p-2 ${
                          isIncome
                            ? 'bg-income/10 text-income'
                            : 'bg-expense/10 text-expense'
                        }`}
                      >
                        {isIncome ? (
                          <ArrowDownRight size={18} />
                        ) : (
                          <ArrowUpRight size={18} />
                        )}
                      </div>

                      <div className="min-w-0">
                        <p className="truncate text-sm font-medium text-text-primary">
                          {transaction.title}
                        </p>

                        <p className="mt-1 truncate text-xs text-text-secondary">
                          {transaction.categoryName || 'Uncategorized'}
                          {' · '}
                          {formatDate(transaction.date)}
                        </p>
                      </div>
                    </div>

                    <p
                      className={`shrink-0 text-sm font-semibold ${
                        isIncome ? 'text-income' : 'text-expense'
                      }`}
                    >
                      {isIncome ? '+' : '-'}
                      {formatCurrency(transaction.amount)}
                    </p>
                  </div>
                )
              })}
            </div>
          )}
        </motion.div>
      </motion.section>
    </div>
  )
}

export default Dashboard
