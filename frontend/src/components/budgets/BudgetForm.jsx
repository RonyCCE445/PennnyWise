
import { useEffect, useState } from 'react'
import { useCategories } from '../../hooks/useCategories'

const getInitialForm = (budget) => ({
  amount: budget?.amount?.toString() || '',
  categoryId: budget?.categoryId?.toString() || '',
})

function BudgetForm({
  budget,
  selectedMonth,
  onSubmit,
  onCancel,
  isSubmitting,
}) {
  const {
    data: categories = [],
    isLoading: categoriesLoading,
  } = useCategories()

  const [form, setForm] = useState(() => getInitialForm(budget))
  const [error, setError] = useState('')

  useEffect(() => {
    setForm(getInitialForm(budget))
    setError('')
  }, [budget])

  const expenseCategories = categories.filter(
    (category) => category.type === 'EXPENSE'
  )

  const handleChange = (event) => {
    const { name, value } = event.target

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }))

    setError('')
  }

  const handleSubmit = async (event) => {
    event.preventDefault()

    if (!form.amount || Number(form.amount) <= 0) {
      setError('Budget amount must be greater than zero.')
      return
    }

    try {
      await onSubmit({
        amount: Number(form.amount),
        month: selectedMonth,
        categoryId: form.categoryId
          ? Number(form.categoryId)
          : null,
      })
    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to save budget. Please try again.'
      )
    }
  }

  const inputClass =
    'w-full rounded-lg border border-border bg-background px-3 py-2.5 text-text-primary outline-none focus:border-primary'

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <div>
        <label className="mb-1.5 block text-sm text-text-secondary">
          Budget amount (₹)
        </label>

        <input
          name="amount"
          type="number"
          min="0.01"
          step="0.01"
          value={form.amount}
          onChange={handleChange}
          placeholder="e.g. 20000"
          className={inputClass}
          required
        />
      </div>

      <div>
        <label className="mb-1.5 block text-sm text-text-secondary">
          Budget category
        </label>

        <select
          name="categoryId"
          value={form.categoryId}
          onChange={handleChange}
          className={inputClass}
          disabled={categoriesLoading}
        >
          <option value="">Overall monthly budget</option>

          {expenseCategories.map((category) => (
            <option key={category.id} value={category.id}>
              {category.name}
            </option>
          ))}
        </select>

        <p className="mt-1.5 text-xs text-text-secondary">
          Leave this as overall monthly budget to set a limit across all expenses.
        </p>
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
          disabled={isSubmitting}
          className="rounded-lg border border-border px-4 py-2.5 text-sm text-text-secondary hover:bg-elevated disabled:opacity-50"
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
            : budget
              ? 'Update Budget'
              : 'Save Budget'}
        </button>
      </div>
    </form>
  )
}

export default BudgetForm
