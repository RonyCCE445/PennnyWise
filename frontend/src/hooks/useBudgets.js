
import { useQuery } from '@tanstack/react-query'
import { getBudgets } from '../api/budgetApi'

export function useBudgets(month) {
  return useQuery({
    queryKey: ['budgets', month],
    queryFn: () => getBudgets(month),
    enabled: Boolean(month),
  })
}
