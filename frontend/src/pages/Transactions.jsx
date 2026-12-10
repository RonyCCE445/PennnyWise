
import { useState } from 'react'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { AnimatePresence, motion } from 'framer-motion'
import {
  Search,
  ArrowDownLeft,
  ArrowUpRight,
  Wallet,
  Plus,
  X,
  Pencil,
  Trash2,
} from 'lucide-react'

import { useTransactions } from '../hooks/useTransactions'
import {
  createTransaction,
  updateTransaction,
  deleteTransaction,
} from '../api/transactionApi'
import TransactionForm from '../components/transactions/TransactionForm'

// Modal backdrop animation
const backdropVariants = {
  hidden: { opacity: 0 },
  visible: { opacity: 1 },
  exit: { opacity: 0 },
}

// Modal content animation
const modalVariants = {
  hidden: {
    opacity: 0,
    scale: 0.95,
    y: 12,
  },
  visible: {
    opacity: 1,
    scale: 1,
    y: 0,
    transition: {
      duration: 0.2,
      ease: 'easeOut',
    },
  },
  exit: {
    opacity: 0,
    scale: 0.97,
    y: 8,
    transition: {
      duration: 0.15,
      ease: 'easeIn',
    },
  },
}

function Transactions() {
  const queryClient = useQueryClient()

  const { data: transactions = [], isLoading, isError } = useTransactions()

  const [searchTerm, setSearchTerm] = useState('')
  const [typeFilter, setTypeFilter] = useState('ALL')
  const [categoryFilter, setCategoryFilter] = useState('ALL')

  const [isFormOpen, setIsFormOpen] = useState(false)
  const [editingTransaction, setEditingTransaction] = useState(null)
  const [deletingTransaction, setDeletingTransaction] = useState(null)

  const refreshTransactionData = () => {
    queryClient.invalidateQueries({ queryKey: ['transactions'] })
    queryClient.invalidateQueries({ queryKey: ['monthlyReport'] })
  }

  const createMutation = useMutation({
    mutationFn: createTransaction,
    onSuccess: () => {
      refreshTransactionData()
      setIsFormOpen(false)
    },
  })

  const updateMutation = useMutation({
    mutationFn: updateTransaction,
    onSuccess: () => {
      refreshTransactionData()
      setEditingTransaction(null)
    },
  })

  const deleteMutation = useMutation({
    mutationFn: deleteTransaction,
    onSuccess: () => {
      refreshTransactionData()
      setDeletingTransaction(null)
    },
  })

  const categories = [
    ...new Set(
      transactions
        .map((transaction) => transaction.categoryName)
        .filter(Boolean)
    ),
  ]

  const filteredTransactions = transactions
    .filter((transaction) => {
      const matchesSearch =
        transaction.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
        (transaction.description || '')
          .toLowerCase()
          .includes(searchTerm.toLowerCase())

      const matchesType =
        typeFilter === 'ALL' || transaction.type === typeFilter

      const matchesCategory =
        categoryFilter === 'ALL' ||
        (categoryFilter === 'UNCATEGORIZED'
          ? !transaction.categoryName
          : transaction.categoryName === categoryFilter)

      return matchesSearch && matchesType && matchesCategory
    })
    .sort((a, b) => new Date(b.date) - new Date(a.date))

  const formatCurrency = (amount) =>
    new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      maximumFractionDigits: 2,
    }).format(amount)

  const handleCreate = async (payload) => {
    await createMutation.mutateAsync(payload)
  }

  const handleUpdate = async (payload) => {
    await updateMutation.mutateAsync({
      id: editingTransaction.id,
      transaction: payload,
    })
  }

  const handleDelete = async () => {
    if (!deletingTransaction) return

    await deleteMutation.mutateAsync(deletingTransaction.id)
  }

  const closeEditModal = () => {
    if (!updateMutation.isPending) {
      setEditingTransaction(null)
    }
  }

  const closeDeleteModal = () => {
    if (!deleteMutation.isPending) {
      setDeletingTransaction(null)
    }
  }

  if (isLoading) {
    return (
      <div className="p-6 text-text-secondary">
        Loading transactions...
      </div>
    )
  }

  if (isError) {
    return (
      <div className="p-6 text-expense">
        Unable to load transactions. Please try again.
      </div>
    )
  }

  return (
    <div className="space-y-6">
      {/* Page Header */}
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
        <div>
          <h1 className="text-2xl font-bold text-text-primary">
            Transactions
          </h1>
          <p className="mt-1 text-sm text-text-secondary">
            Manage your income and expenses.
          </p>
        </div>

        <button
          onClick={() => setIsFormOpen(true)}
          className="flex items-center justify-center gap-2 rounded-lg bg-primary px-4 py-2.5 text-sm font-semibold text-background"
        >
          <Plus size={18} />
          Add Transaction
        </button>
      </div>

      {/* Filters */}
      <div className="flex flex-col gap-3 rounded-xl border border-border bg-surface p-4 lg:flex-row">
        <div className="relative flex-1">
          <Search
            size={18}
            className="absolute left-3 top-1/2 -translate-y-1/2 text-text-secondary"
          />
          <input
            type="text"
            placeholder="Search transactions..."
            value={searchTerm}
            onChange={(event) => setSearchTerm(event.target.value)}
            className="w-full rounded-lg border border-border bg-background py-2.5 pl-10 pr-4 text-sm text-text-primary outline-none focus:border-primary"
          />
        </div>

        <select
          value={typeFilter}
          onChange={(event) => setTypeFilter(event.target.value)}
          className="rounded-lg border border-border bg-background px-3 py-2.5 text-sm text-text-primary outline-none"
        >
          <option value="ALL">All Types</option>
          <option value="INCOME">Income</option>
          <option value="EXPENSE">Expense</option>
        </select>

        <select
          value={categoryFilter}
          onChange={(event) => setCategoryFilter(event.target.value)}
          className="rounded-lg border border-border bg-background px-3 py-2.5 text-sm text-text-primary outline-none"
        >
          <option value="ALL">All Categories</option>
          <option value="UNCATEGORIZED">Uncategorized</option>
          {categories.map((category) => (
            <option key={category} value={category}>
              {category}
            </option>
          ))}
        </select>
      </div>

      {/* Transactions Table */}
      <div className="overflow-hidden rounded-xl border border-border bg-surface">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-border bg-elevated text-text-secondary">
              <tr>
                <th className="px-5 py-4 font-medium">Transaction</th>
                <th className="px-5 py-4 font-medium">Category</th>
                <th className="px-5 py-4 font-medium">Date</th>
                <th className="px-5 py-4 font-medium">Type</th>
                <th className="px-5 py-4 text-right font-medium">Amount</th>
                <th className="px-5 py-4 text-right font-medium">Actions</th>
              </tr>
            </thead>

            <tbody className="divide-y divide-border">
              {filteredTransactions.map((transaction) => (
                <tr
                  key={transaction.id}
                  className="transition-colors hover:bg-elevated/50"
                >
                  <td className="px-5 py-4">
                    <div className="flex items-center gap-3">
                      <div
                        className={`rounded-lg p-2 ${
                          transaction.type === 'INCOME'
                            ? 'bg-income/10 text-income'
                            : 'bg-expense/10 text-expense'
                        }`}
                      >
                        {transaction.type === 'INCOME' ? (
                          <ArrowDownLeft size={18} />
                        ) : (
                          <ArrowUpRight size={18} />
                        )}
                      </div>

                      <div>
                        <p className="font-medium text-text-primary">
                          {transaction.title}
                        </p>
                        <p className="text-xs text-text-secondary">
                          {transaction.description || 'No description'}
                        </p>
                      </div>
                    </div>
                  </td>

                  <td className="px-5 py-4 text-text-secondary">
                    {transaction.categoryName || 'Uncategorized'}
                  </td>

                  <td className="px-5 py-4 text-text-secondary">
                    {transaction.date}
                  </td>

                  <td className="px-5 py-4">
                    <span
                      className={`rounded-full px-2.5 py-1 text-xs font-medium ${
                        transaction.type === 'INCOME'
                          ? 'bg-income/10 text-income'
                          : 'bg-expense/10 text-expense'
                      }`}
                    >
                      {transaction.type}
                    </span>
                  </td>

                  <td
                    className={`px-5 py-4 text-right font-semibold ${
                      transaction.type === 'INCOME'
                        ? 'text-income'
                        : 'text-expense'
                    }`}
                  >
                    {transaction.type === 'INCOME' ? '+' : '-'}
                    {formatCurrency(transaction.amount)}
                  </td>

                  <td className="px-5 py-4">
                    <div className="flex justify-end gap-2">
                      <button
                        onClick={() => setEditingTransaction(transaction)}
                        title="Edit transaction"
                        className="rounded-lg p-2 text-text-secondary transition-colors hover:bg-primary/10 hover:text-primary"
                      >
                        <Pencil size={16} />
                      </button>

                      <button
                        onClick={() => setDeletingTransaction(transaction)}
                        title="Delete transaction"
                        className="rounded-lg p-2 text-text-secondary transition-colors hover:bg-expense/10 hover:text-expense"
                      >
                        <Trash2 size={16} />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}

              {filteredTransactions.length === 0 && (
                <tr>
                  <td
                    colSpan={6}
                    className="px-5 py-12 text-center text-text-secondary"
                  >
                    <Wallet size={28} className="mx-auto mb-3 opacity-50" />
                    No transactions found.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>

        <div className="border-t border-border px-5 py-3 text-xs text-text-secondary">
          Showing {filteredTransactions.length} of {transactions.length} transactions
        </div>
      </div>

      {/* Add Transaction Modal */}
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
                  Add Transaction
                </h2>

                <button
                  onClick={() => setIsFormOpen(false)}
                  disabled={createMutation.isPending}
                  className="text-text-secondary transition-colors hover:text-text-primary disabled:opacity-50"
                >
                  <X size={20} />
                </button>
              </div>

              <TransactionForm
                onSubmit={handleCreate}
                onCancel={() => setIsFormOpen(false)}
                isSubmitting={createMutation.isPending}
              />
            </motion.div>
          </motion.div>
        )}
      </AnimatePresence>

      {/* Edit Transaction Modal */}
      <AnimatePresence>
        {editingTransaction && (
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
                  Edit Transaction
                </h2>

                <button
                  onClick={closeEditModal}
                  className="text-text-secondary transition-colors hover:text-text-primary"
                >
                  <X size={20} />
                </button>
              </div>

              <TransactionForm
                key={editingTransaction.id}
                transaction={editingTransaction}
                onSubmit={handleUpdate}
                onCancel={closeEditModal}
                isSubmitting={updateMutation.isPending}
              />
            </motion.div>
          </motion.div>
        )}
      </AnimatePresence>

      {/* Delete Confirmation Modal */}
      <AnimatePresence>
        {deletingTransaction && (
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
                  Delete Transaction?
                </h2>

                <button
                  onClick={closeDeleteModal}
                  disabled={deleteMutation.isPending}
                  className="text-text-secondary transition-colors hover:text-text-primary disabled:opacity-50"
                >
                  <X size={20} />
                </button>
              </div>

              <p className="text-sm leading-6 text-text-secondary">
                Are you sure you want to delete{' '}
                <span className="font-semibold text-text-primary">
                  {deletingTransaction.title}
                </span>
                ? This action cannot be undone.
              </p>

              <div className="mt-6 flex justify-end gap-3">
                <button
                  onClick={closeDeleteModal}
                  disabled={deleteMutation.isPending}
                  className="rounded-lg border border-border px-4 py-2.5 text-sm text-text-secondary transition-colors hover:bg-elevated disabled:opacity-50"
                >
                  Cancel
                </button>

                <button
                  onClick={handleDelete}
                  disabled={deleteMutation.isPending}
                  className="flex items-center gap-2 rounded-lg bg-expense px-4 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-expense/90 disabled:opacity-50"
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

export default Transactions
