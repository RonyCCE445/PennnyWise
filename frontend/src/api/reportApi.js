
import api from './axios'

export const getMonthlyReport = async (month) => {
  const response = await api.get('/reports/monthly', {
    params: { month },
  })

  return response.data
}

export const downloadMonthlyReportCsv = async (month) => {
  const response = await api.get('/reports/monthly/export/csv', {
    params: { month },
    responseType: 'blob',
  })

  return response.data
}

export const downloadMonthlyReportPdf = async (month) => {
  const response = await api.get('/reports/monthly/export/pdf', {
    params: { month },
    responseType: 'blob',
  })

  return response.data
}
