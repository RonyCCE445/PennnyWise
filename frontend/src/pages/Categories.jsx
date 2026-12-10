
import { useState } from 'react'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { AnimatePresence, motion } from 'framer-motion'

import {
  Plus,
  Pencil,
  Trash2,
  X,
  Search,
  Wallet,
  TrendingUp,
  TrendingDown,
} from 'lucide-react'

import { useCategories } from '../hooks/useCategories'
import {
  createCategory,
  updateCategory,
  deleteCategory,
} from '../api/categoryApi'
import CategoryForm from '../components/categories/CategoryForm'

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

function Categories() {
  const queryClient = useQueryClient()

  const {
    data: categories = [],
    isLoading,
    isError,
  } = useCategories()

  const [searchTerm, setSearchTerm] = useState('')
  const [typeFilter, setTypeFilter] = useState('ALL')

  const [isFormOpen, setIsFormOpen] = useState(false)
  const [editingCategory, setEditingCategory] = useState(null)
  const [deletingCategory, setDeletingCategory] = useState(null)
  const [actionError, setActionError] = useState('')

  const refreshCategories = () => {
    queryClient.invalidateQueries({ queryKey: ['categories'] })
    queryClient.invalidateQueries({ queryKey: ['transactions'] })
    queryClient.invalidateQueries({ queryKey: ['monthlyReport'] })
  }

  const createMutation = useMutation({
    mutationFn: createCategory,
    onSuccess: () => {
      refreshCategories()
      setIsFormOpen(false)
      setActionError('')
    },
  })

  const updateMutation = useMutation({
    mutationFn: updateCategory,
    onSuccess: () => {
      refreshCategories()
      setEditingCategory(null)
      setActionError('')
    },
  })

  const deleteMutation = useMutation({
    mutationFn: deleteCategory,
    onSuccess: () => {
      refreshCategories()
      setDeletingCategory(null)
      setActionError('')
    },
    onError: (error) => {
      setActionError(
        error.response?.data?.message ||
        'Unable to delete category. It may be in use.'
      )
    },
  })

  const filteredCategories = categories.filter((category) => {
    const matchesSearch =
      category.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
      (category.description || '')
        .toLowerCase()
        .includes(searchTerm.toLowerCase())

    const matchesType =
      typeFilter === 'ALL' || category.type === typeFilter

    return matchesSearch && matchesType
  })

  const handleCreate = async (payload) => {
    await createMutation.mutateAsync(payload)
  }

  const handleUpdate = async (payload) => {
    await updateMutation.mutateAsync({
      id: editingCategory.id,
      category: payload,
    })
  }

  const handleDelete = async () => {
    if (!deletingCategory) return
    await deleteMutation.mutateAsync(deletingCategory.id)
  }

  const closeDeleteModal = () => {
    if (!deleteMutation.isPending) {
      setDeletingCategory(null)
      setActionError('')
    }
  }

  if (isLoading) {
    return (
      <div className="p-6 text-text-secondary">
        Loading categories...
      </div>
    )
  }

  if (isError) {
    return (
      <div className="p-6 text-expense">
        Unable to load categories. Please try again.
      </div>
    )
  }

  return (
    <div className="space-y-6">

      {/* Header */}
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
        <div>
          <h1 className="text-2xl font-bold text-text-primary">
            Categories
          </h1>
          <p className="mt-1 text-sm text-text-secondary">
            Organize your income and expenses.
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
          Add Category
        </button>
      </div>

      {/* Summary */}
      <div className="grid gap-4 sm:grid-cols-3">
        <div className="rounded-xl border border-border bg-surface p-5">
          <div className="mb-3 flex items-center gap-2 text-text-secondary">
            <Wallet size={18} />
            <span className="text-sm">Total Categories</span>
          </div>
          <p className="text-2xl font-bold text-text-primary">
            {categories.length}
          </p>
        </div>

        <div className="rounded-xl border border-border bg-surface p-5">
          <div className="mb-3 flex items-center gap-2 text-expense">
            <TrendingDown size={18} />
            <span className="text-sm">Expense Categories</span>
          </div>
          <p className="text-2xl font-bold text-text-primary">
            {categories.filter((c) => c.type === 'EXPENSE').length}
          </p>
        </div>

        <div className="rounded-xl border border-border bg-surface p-5">
          <div className="mb-3 flex items-center gap-2 text-income">
            <TrendingUp size={18} />
            <span className="text-sm">Income Categories</span>
          </div>
          <p className="text-2xl font-bold text-text-primary">
            {categories.filter((c) => c.type === 'INCOME').length}
          </p>
        </div>
      </div>

      {/* Search and Filter */}
      <div className="flex flex-col gap-3 rounded-xl border border-border bg-surface p-4 sm:flex-row">
        <div className="relative flex-1">
          <Search
            size={18}
            className="absolute left-3 top-1/2 -translate-y-1/2 text-text-secondary"
          />
          <input
            type="text"
            placeholder="Search categories..."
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
          <option value="EXPENSE">Expense</option>
          <option value="INCOME">Income</option>
        </select>
      </div>

      {/* Category List */}
      <div className="overflow-hidden rounded-xl border border-border bg-surface">
        <div className="border-b border-border px-5 py-4">
          <h2 className="font-semibold text-text-primary">
            All Categories
          </h2>
        </div>

        <div className="divide-y divide-border">
          {filteredCategories.map((category) => (
            <div
              key={category.id}
              className="flex flex-col justify-between gap-4 px-5 py-4 transition-colors hover:bg-elevated/50 sm:flex-row sm:items-center"
            >
              <div className="flex items-center gap-3">
                <div
                  className={`rounded-lg p-3 ${
                    category.type === 'INCOME'
                      ? 'bg-income/10 text-income'
                      : 'bg-expense/10 text-expense'
                  }`}
                >
                  {category.type === 'INCOME' ? (
                    <TrendingUp size={20} />
                  ) : (
                    <TrendingDown size={20} />
                  )}
                </div>

                <div>
                  <p className="font-medium text-text-primary">
                    {category.name}
                  </p>
                  <p className="mt-1 text-xs text-text-secondary">
                    {category.description || 'No description'}
                  </p>
                </div>
              </div>

              <div className="flex items-center justify-between gap-4 sm:justify-end">
                <span
                  className={`rounded-full px-3 py-1 text-xs font-medium ${
                    category.type === 'INCOME'
                      ? 'bg-income/10 text-income'
                      : 'bg-expense/10 text-expense'
                  }`}
                >
                  {category.type}
                </span>

                <div className="flex gap-2">
                  <button
                    onClick={() => {
                      setActionError('')
                      setEditingCategory(category)
                    }}
                    title="Edit category"
                    className="rounded-lg p-2 text-text-secondary transition-colors hover:bg-primary/10 hover:text-primary"
                  >
                    <Pencil size={16} />
                  </button>

                  <button
                    onClick={() => {
                      setActionError('')
                      setDeletingCategory(category)
                    }}
                    title="Delete category"
                    className="rounded-lg p-2 text-text-secondary transition-colors hover:bg-expense/10 hover:text-expense"
                  >
                    <Trash2 size={16} />
                  </button>
                </div>
              </div>
            </div>
          ))}

          {filteredCategories.length === 0 && (
            <div className="px-5 py-12 text-center text-text-secondary">
              <Wallet size={28} className="mx-auto mb-3 opacity-50" />
              No categories found.
            </div>
          )}
        </div>

        <div className="border-t border-border px-5 py-3 text-xs text-text-secondary">
          Showing {filteredCategories.length} of {categories.length} categories
        </div>
      </div>

      {/* Add Modal */}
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
                  Add Category
                </h2>

                <button
                  onClick={() => setIsFormOpen(false)}
                  disabled={createMutation.isPending}
                  className="text-text-secondary transition-colors hover:text-text-primary disabled:opacity-50"
                >
                  <X size={20} />
                </button>
              </div>

              <CategoryForm
                onSubmit={handleCreate}
                onCancel={() => setIsFormOpen(false)}
                isSubmitting={createMutation.isPending}
              />
            </motion.div>
          </motion.div>
        )}
      </AnimatePresence>

      {/* Edit Modal */}
      <AnimatePresence>
        {editingCategory && (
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
                  Edit Category
                </h2>

                <button
                  onClick={() => setEditingCategory(null)}
                  disabled={updateMutation.isPending}
                  className="text-text-secondary transition-colors hover:text-text-primary disabled:opacity-50"
                >
                  <X size={20} />
                </button>
              </div>

              <CategoryForm
                key={editingCategory.id}
                category={editingCategory}
                onSubmit={handleUpdate}
                onCancel={() => setEditingCategory(null)}
                isSubmitting={updateMutation.isPending}
              />
            </motion.div>
          </motion.div>
        )}
      </AnimatePresence>

      {/* Delete Confirmation */}
      <AnimatePresence>
        {deletingCategory && (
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
                  Delete Category?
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
                  {deletingCategory.name}
                </span>
                ?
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

export default Categories
