import api from './axios'

export const getMonthlyReport = async (month) => {
  const response = await api.get('/reports/monthly', {
    params: { month },
  })

  return response.data
}