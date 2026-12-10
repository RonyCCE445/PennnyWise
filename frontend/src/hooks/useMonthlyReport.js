
import { useQuery } from '@tanstack/react-query'
import { getMonthlyReport } from '../api/reportApi'

export function useMonthlyReport(month) {
  return useQuery({
    queryKey: ['monthlyReport', month],
    queryFn: () => getMonthlyReport(month),
    enabled: Boolean(month),
  })
}
