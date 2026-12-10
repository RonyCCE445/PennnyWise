
import { useQuery } from '@tanstack/react-query'
import { getTransactions } from '../api/transactionApi'

export function useTransactions() {
  return useQuery({
    queryKey: ['transactions'],
    queryFn: getTransactions,
  })
}
