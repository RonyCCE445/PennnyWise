
import { useEffect, useState } from 'react'
import { useCategories } from '../../hooks/useCategories'

const getInitialForm = (transaction) => ({
  title: transaction?.title || '',
  amount: transaction?.amount ?? '',
  type: transaction?.type || 'EXPENSE',
  date: transaction?.date || new Date().toISOString().slice(0, 10),
  description: transaction?.description || '',
  categoryId: transaction?.categoryId?.toString() || '',
})

function TransactionForm({
  transaction,
  onSubmit,
  onCancel,
  isSubmitting,
}) {
  const { data: categories = [], isLoading: categoriesLoading } =
    useCategories()

  const [form, setForm] = useState(() => getInitialForm(transaction))
  const [error, setError] = useState('')

  useEffect(() => {
    setForm(getInitialForm(transaction))
    setError('')
  }, [transaction])

  const filteredCategories = categories.filter(
    (category) => category.type === form.type
  )

  const handleChange = (event) => {
    const { name, value } = event.target

    setForm((previous) => ({
      ...previous,
      [name]: value,
      ...(name === 'type' ? { categoryId: '' } : {}),
    }))

    setError('')
  }

  const handleSubmit = async (event) => {
    event.preventDefault()

    if (!form.title.trim()) {
      setError('Please enter a transaction title.')
      return
    }

    if (!form.amount || Number(form.amount) <= 0) {
      setError('Amount must be greater than zero.')
      return
    }

    const payload = {
      ...form,
      title: form.title.trim(),
      amount: Number(form.amount),
      categoryId: form.categoryId ? Number(form.categoryId) : null,
      description: form.description.trim(),
    }

    try {
      await onSubmit(payload)
    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to save transaction. Please try again.'
      )
    }
  }

  const inputClass =
    'w-full rounded-lg border border-border bg-background px-3 py-2.5 text-text-primary outline-none focus:border-primary'

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <div>
        <label className="mb-1.5 block text-sm text-text-secondary">
          Transaction title
        </label>
        <input
          name="title"
          value={form.title}
          onChange={handleChange}
          placeholder="e.g. Grocery Shopping"
          className={inputClass}
          required
        />
      </div>

      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="mb-1.5 block text-sm text-text-secondary">
            Amount (₹)
          </label>
          <input
            name="amount"
            type="number"
            min="0.01"
            step="0.01"
            value={form.amount}
            onChange={handleChange}
            placeholder="0.00"
            className={inputClass}
            required
          />
        </div>

        <div>
          <label className="mb-1.5 block text-sm text-text-secondary">
            Type
          </label>
          <select
            name="type"
            value={form.type}
            onChange={handleChange}
            className={inputClass}
          >
            <option value="EXPENSE">Expense</option>
            <option value="INCOME">Income</option>
          </select>
        </div>
      </div>

      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="mb-1.5 block text-sm text-text-secondary">
            Date
          </label>
          <input
            name="date"
            type="date"
            value={form.date}
            onChange={handleChange}
            className={inputClass}
            required
          />
        </div>

        <div>
          <label className="mb-1.5 block text-sm text-text-secondary">
            Category
          </label>
          <select
            name="categoryId"
            value={form.categoryId}
            onChange={handleChange}
            className={inputClass}
            disabled={categoriesLoading}
          >
            <option value="">Uncategorized</option>
            {filteredCategories.map((category) => (
              <option key={category.id} value={category.id}>
                {category.name}
              </option>
            ))}
          </select>
        </div>
      </div>

      <div>
        <label className="mb-1.5 block text-sm text-text-secondary">
          Description (optional)
        </label>
        <textarea
          name="description"
          value={form.description}
          onChange={handleChange}
          placeholder="Add some details..."
          rows={3}
          className={inputClass}
        />
      </div>

      {error && (
        <p className="rounded-lg bg-expense/10 p-3 text-sm text-expense">
          {error}
        </p>
      )}

      <div className="flex justify-end gap-3 pt-2">
        <button
          type="button"
          onClick={onCancel}
          className="rounded-lg border border-border px-4 py-2.5 text-sm text-text-secondary hover:bg-elevated"
        >
          Cancel
        </button>

        <button
          type="submit"
          disabled={isSubmitting || categoriesLoading}
          className="rounded-lg bg-primary px-5 py-2.5 text-sm font-semibold text-background disabled:opacity-50"
        >
          {isSubmitting
            ? 'Saving...'
            : transaction
              ? 'Update Transaction'
              : 'Save Transaction'}
        </button>
      </div>
    </form>
  )
}

export default TransactionForm
