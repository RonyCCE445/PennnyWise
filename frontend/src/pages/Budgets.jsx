
import { useState } from 'react'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { AnimatePresence, motion } from 'framer-motion'
import {
  Plus,
  Pencil,
  Trash2,
  X,
  Wallet,
  TrendingUp,
  AlertTriangle,
} from 'lucide-react'

import { useBudgets } from '../hooks/useBudgets'
import {
  createBudget,
  updateBudget,
  deleteBudget,
} from '../api/budgetApi'
import BudgetForm from '../components/budgets/BudgetForm'

const backdropVariants = {
  hidden: { opacity: 0 },
  visible: { opacity: 1 },
  exit: { opacity: 0 },
}

const modalVariants = {
  hidden: { opacity: 0, scale: 0.95, y: 12 },
  visible: {
    opacity: 1,
    scale: 1,
    y: 0,
    transition: { duration: 0.2, ease: 'easeOut' },
  },
  exit: {
    opacity: 0,
    scale: 0.97,
    y: 8,
    transition: { duration: 0.15, ease: 'easeIn' },
  },
}

function Budgets() {
  const queryClient = useQueryClient()

  const [month, setMonth] = useState(() => {
    const now = new Date()
    const year = now.getFullYear()
    const monthNumber = String(now.getMonth() + 1).padStart(2, '0')

    return `${year}-${monthNumber}`
  })

  const selectedMonth = `${month}-01`

  const { data: budgets = [], isLoading, isError } =
    useBudgets(selectedMonth)

  const [isFormOpen, setIsFormOpen] = useState(false)
  const [editingBudget, setEditingBudget] = useState(null)
  const [deletingBudget, setDeletingBudget] = useState(null)
  const [actionError, setActionError] = useState('')

  const refreshBudgets = () => {
    queryClient.invalidateQueries({ queryKey: ['budgets'] })
    queryClient.invalidateQueries({ queryKey: ['monthlyReport'] })
  }

  const createMutation = useMutation({
    mutationFn: createBudget,
    onSuccess: () => {
      refreshBudgets()
      setIsFormOpen(false)
      setActionError('')
    },
  })

  const updateMutation = useMutation({
    mutationFn: updateBudget,
    onSuccess: () => {
      refreshBudgets()
      setEditingBudget(null)
      setActionError('')
    },
  })

  const deleteMutation = useMutation({
    mutationFn: deleteBudget,
    onSuccess: () => {
      refreshBudgets()
      setDeletingBudget(null)
      setActionError('')
    },
    onError: (error) => {
      setActionError(
        error.response?.data?.message ||
        'Unable to delete budget. Please try again.'
      )
    },
  })

  const overallBudget = budgets.find(
    (budget) => budget.categoryId == null
  )

  const categoryBudgets = budgets.filter(
    (budget) => budget.categoryId != null
  )

  const formatCurrency = (amount = 0) =>
    new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      maximumFractionDigits: 2,
    }).format(amount)

  const formatPercentage = (percentage = 0) =>
    `${Number(percentage).toFixed(1)}%`

  const handleCreate = async (payload) => {
    await createMutation.mutateAsync(payload)
  }

  const handleUpdate = async (payload) => {
    await updateMutation.mutateAsync({
      id: editingBudget.id,
      budget: payload,
    })
  }

  const handleDelete = async () => {
    if (!deletingBudget) return
    await deleteMutation.mutateAsync(deletingBudget.id)
  }

  const closeDeleteModal = () => {
    if (!deleteMutation.isPending) {
      setDeletingBudget(null)
      setActionError('')
    }
  }

  const getProgressWidth = (percentage) =>
    `${Math.min(Math.max(Number(percentage) || 0, 0), 100)}%`

  const getProgressColor = (percentage) => {
    if (percentage >= 100) return 'bg-expense'
    if (percentage >= 80) return 'bg-yellow-400'
    return 'bg-primary'
  }

  const renderBudgetCard = (budget, isOverall = false) => {
    const percentage = Number(budget.percentageUsed) || 0
    const isOverspent = percentage > 100

    return (
      <div
        key={budget.id}
        className="rounded-xl border border-border bg-surface p-5"
      >
        <div className="flex items-start justify-between gap-3">
          <div className="flex items-center gap-3">
            <div
              className={`rounded-lg p-3 ${
                isOverspent
                  ? 'bg-expense/10 text-expense'
                  : 'bg-primary/10 text-primary'
              }`}
            >
              {isOverall ? (
                <Wallet size={20} />
              ) : (
                <TrendingUp size={20} />
              )}
            </div>

            <div>
              <p className="font-semibold text-text-primary">
                {isOverall
                  ? 'Overall Monthly Budget'
                  : budget.categoryName || 'Category Budget'}
              </p>

              <p className="mt-1 text-xs text-text-secondary">
                {isOverall ? 'All expenses' : 'Category spending limit'}
              </p>
            </div>
          </div>

          <div className="flex gap-1">
            <button
              onClick={() => {
                setActionError('')
                setEditingBudget(budget)
              }}
              title="Edit budget"
              className="rounded-lg p-2 text-text-secondary hover:bg-primary/10 hover:text-primary"
            >
              <Pencil size={16} />
            </button>

            <button
              onClick={() => {
                setActionError('')
                setDeletingBudget(budget)
              }}
              title="Delete budget"
              className="rounded-lg p-2 text-text-secondary hover:bg-expense/10 hover:text-expense"
            >
              <Trash2 size={16} />
            </button>
          </div>
        </div>

        <div className="mt-6">
          <div className="flex items-end justify-between gap-2">
            <div>
              <p className="text-xs text-text-secondary">
                Amount spent
              </p>
              <p className="mt-1 text-xl font-bold text-text-primary">
                {formatCurrency(budget.spent)}
              </p>
            </div>

            <p className="text-sm text-text-secondary">
              of {formatCurrency(budget.amount)}
            </p>
          </div>

          <div className="mt-4 h-2 overflow-hidden rounded-full bg-elevated">
            <div
              className={`h-full rounded-full transition-all ${getProgressColor(percentage)}`}
              style={{ width: getProgressWidth(percentage) }}
            />
          </div>

          <div className="mt-2 flex justify-between text-xs">
            <span
              className={
                isOverspent ? 'text-expense' : 'text-text-secondary'
              }
            >
              {formatPercentage(percentage)} used
            </span>

            <span className="text-text-secondary">
              {isOverspent ? 'Over budget' : 'Budget utilization'}
            </span>
          </div>
        </div>

        <div className="mt-5 flex items-center justify-between border-t border-border pt-4">
          <span className="text-sm text-text-secondary">
            {Number(budget.remaining) < 0
              ? 'Amount overspent'
              : 'Remaining'}
          </span>

          <span
            className={`text-sm font-semibold ${
              Number(budget.remaining) < 0
                ? 'text-expense'
                : 'text-income'
            }`}
          >
            {formatCurrency(Math.abs(Number(budget.remaining) || 0))}
          </span>
        </div>

        {isOverspent && (
          <div className="mt-3 flex items-center gap-2 rounded-lg bg-expense/10 p-3 text-xs text-expense">
            <AlertTriangle size={15} />
            Budget limit exceeded.
          </div>
        )}
      </div>
    )
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
        <div>
          <h1 className="text-2xl font-bold text-text-primary">
            Budgets
          </h1>
          <p className="mt-1 text-sm text-text-secondary">
            Plan and monitor your monthly spending limits.
          </p>
        </div>

        <button
          onClick={() => {
            setActionError('')
            setIsFormOpen(true)
          }}
          className="flex items-center justify-center gap-2 rounded-lg bg-primary px-4 py-2.5 text-sm font-semibold text-background"
        >
          <Plus size={18} />
          Add Budget
        </button>
      </div>

      {/* Month Selector */}
      <div className="flex flex-col gap-2 rounded-xl border border-border bg-surface p-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <p className="font-medium text-text-primary">
            Budget Period
          </p>
          <p className="mt-1 text-xs text-text-secondary">
            Select the month you want to manage.
          </p>
        </div>

        <input
          type="month"
          value={month}
          onChange={(event) => setMonth(event.target.value)}
          className="rounded-lg border border-border bg-background px-3 py-2.5 text-sm text-text-primary outline-none focus:border-primary"
        />
      </div>

      {isLoading ? (
        <div className="py-12 text-center text-text-secondary">
          Loading budgets...
        </div>
      ) : isError ? (
        <div className="rounded-xl border border-border bg-surface p-6 text-center text-expense">
          Unable to load budgets. Please try again.
        </div>
      ) : (
        <>
          {/* Overall Budget */}
          <section className="space-y-3">
            <h2 className="text-lg font-semibold text-text-primary">
              Overall Budget
            </h2>

            {overallBudget ? (
              renderBudgetCard(overallBudget, true)
            ) : (
              <div className="rounded-xl border border-dashed border-border bg-surface p-8 text-center">
                <Wallet
                  size={28}
                  className="mx-auto mb-3 text-text-secondary"
                />
                <p className="font-medium text-text-primary">
                  No overall budget set
                </p>
                <p className="mt-1 text-sm text-text-secondary">
                  Create an overall monthly spending limit to track your expenses.
                </p>
              </div>
            )}
          </section>

          {/* Category Budgets */}
          <section className="space-y-3">
            <div className="flex items-center justify-between">
              <h2 className="text-lg font-semibold text-text-primary">
                Category Budgets
              </h2>

              <span className="text-xs text-text-secondary">
                {categoryBudgets.length} budgets
              </span>
            </div>

            {categoryBudgets.length > 0 ? (
              <div className="grid gap-4 lg:grid-cols-2">
                {categoryBudgets.map((budget) =>
                  renderBudgetCard(budget)
                )}
              </div>
            ) : (
              <div className="rounded-xl border border-dashed border-border bg-surface p-8 text-center">
                <TrendingUp
                  size={28}
                  className="mx-auto mb-3 text-text-secondary"
                />
                <p className="font-medium text-text-primary">
                  No category budgets yet
                </p>
                <p className="mt-1 text-sm text-text-secondary">
                  Set individual limits for categories such as Food or Travel.
                </p>
              </div>
            )}
          </section>
        </>
      )}

      {/* Add Budget Modal */}
      <AnimatePresence>
        {isFormOpen && (
          <motion.div
            variants={backdropVariants}
            initial="hidden"
            animate="visible"
            exit="exit"
            className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
          >
            <motion.div
              variants={modalVariants}
              initial="hidden"
              animate="visible"
              exit="exit"
              className="w-full max-w-xl rounded-2xl border border-border bg-surface p-6 shadow-2xl"
            >
              <div className="mb-6 flex items-center justify-between">
                <h2 className="text-xl font-semibold text-text-primary">
                  Add Budget
                </h2>

                <button
                  onClick={() => setIsFormOpen(false)}
                  disabled={createMutation.isPending}
                  className="text-text-secondary hover:text-text-primary"
                >
                  <X size={20} />
                </button>
              </div>

              <BudgetForm
                selectedMonth={selectedMonth}
                onSubmit={handleCreate}
                onCancel={() => setIsFormOpen(false)}
                isSubmitting={createMutation.isPending}
              />
            </motion.div>
          </motion.div>
        )}
      </AnimatePresence>

      {/* Edit Budget Modal */}
      <AnimatePresence>
        {editingBudget && (
          <motion.div
            variants={backdropVariants}
            initial="hidden"
            animate="visible"
            exit="exit"
            className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
          >
            <motion.div
              variants={modalVariants}
              initial="hidden"
              animate="visible"
              exit="exit"
              className="w-full max-w-xl rounded-2xl border border-border bg-surface p-6 shadow-2xl"
            >
              <div className="mb-6 flex items-center justify-between">
                <h2 className="text-xl font-semibold text-text-primary">
                  Edit Budget
                </h2>

                <button
                  onClick={() => setEditingBudget(null)}
                  disabled={updateMutation.isPending}
                  className="text-text-secondary hover:text-text-primary"
                >
                  <X size={20} />
                </button>
              </div>

              <BudgetForm
                key={editingBudget.id}
                budget={editingBudget}
                selectedMonth={selectedMonth}
                onSubmit={handleUpdate}
                onCancel={() => setEditingBudget(null)}
                isSubmitting={updateMutation.isPending}
              />
            </motion.div>
          </motion.div>
        )}
      </AnimatePresence>

      {/* Delete Confirmation */}
      <AnimatePresence>
        {deletingBudget && (
          <motion.div
            variants={backdropVariants}
            initial="hidden"
            animate="visible"
            exit="exit"
            className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
          >
            <motion.div
              variants={modalVariants}
              initial="hidden"
              animate="visible"
              exit="exit"
              className="w-full max-w-md rounded-2xl border border-border bg-surface p-6 shadow-2xl"
            >
              <div className="mb-4 flex items-center justify-between">
                <h2 className="text-lg font-semibold text-text-primary">
                  Delete Budget?
                </h2>

                <button
                  onClick={closeDeleteModal}
                  disabled={deleteMutation.isPending}
                  className="text-text-secondary hover:text-text-primary"
                >
                  <X size={20} />
                </button>
              </div>

              <p className="text-sm leading-6 text-text-secondary">
                Are you sure you want to delete this{' '}
                {deletingBudget.categoryId == null
                  ? 'overall monthly budget'
                  : `${deletingBudget.categoryName || 'category'} budget`}
                ? This action cannot be undone.
              </p>

              {actionError && (
                <p className="mt-4 rounded-lg bg-expense/10 p-3 text-sm text-expense">
                  {actionError}
                </p>
              )}

              <div className="mt-6 flex justify-end gap-3">
                <button
                  onClick={closeDeleteModal}
                  disabled={deleteMutation.isPending}
                  className="rounded-lg border border-border px-4 py-2.5 text-sm text-text-secondary hover:bg-elevated"
                >
                  Cancel
                </button>

                <button
                  onClick={handleDelete}
                  disabled={deleteMutation.isPending}
                  className="flex items-center gap-2 rounded-lg bg-expense px-4 py-2.5 text-sm font-semibold text-white disabled:opacity-50"
                >
                  <Trash2 size={16} />
                  {deleteMutation.isPending ? 'Deleting...' : 'Delete'}
                </button>
              </div>
            </motion.div>
          </motion.div>
        )}
      </AnimatePresence>
    </div>
  )
}

export default Budgets
