
import { useEffect, useState } from 'react'

const getInitialForm = (category) => ({
  name: category?.name || '',
  type: category?.type || 'EXPENSE',
  description: category?.description || '',
})

function CategoryForm({
  category,
  onSubmit,
  onCancel,
  isSubmitting,
}) {
  const [form, setForm] = useState(() => getInitialForm(category))
  const [error, setError] = useState('')

  useEffect(() => {
    setForm(getInitialForm(category))
    setError('')
  }, [category])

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

    if (!form.name.trim()) {
      setError('Please enter a category name.')
      return
    }

    try {
      await onSubmit({
        name: form.name.trim(),
        type: form.type,
        description: form.description.trim(),
      })
    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to save category. Please try again.'
      )
    }
  }

  const inputClass =
    'w-full rounded-lg border border-border bg-background px-3 py-2.5 text-text-primary outline-none focus:border-primary'

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <div>
        <label className="mb-1.5 block text-sm text-text-secondary">
          Category name
        </label>
        <input
          name="name"
          value={form.name}
          onChange={handleChange}
          placeholder="e.g. Food, Salary, Travel"
          className={inputClass}
          required
        />
      </div>

      <div>
        <label className="mb-1.5 block text-sm text-text-secondary">
          Category type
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

      <div>
        <label className="mb-1.5 block text-sm text-text-secondary">
          Description (optional)
        </label>
        <textarea
          name="description"
          value={form.description}
          onChange={handleChange}
          placeholder="Describe this category..."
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
          disabled={isSubmitting}
          className="rounded-lg border border-border px-4 py-2.5 text-sm text-text-secondary hover:bg-elevated disabled:opacity-50"
        >
          Cancel
        </button>

        <button
          type="submit"
          disabled={isSubmitting}
          className="rounded-lg bg-primary px-5 py-2.5 text-sm font-semibold text-background disabled:opacity-50"
        >
          {isSubmitting
            ? 'Saving...'
            : category
              ? 'Update Category'
              : 'Save Category'}
        </button>
      </div>
    </form>
  )
}

export default CategoryForm
