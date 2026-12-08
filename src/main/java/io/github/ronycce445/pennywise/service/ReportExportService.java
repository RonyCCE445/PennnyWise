package io.github.ronycce445.pennywise.service;


import io.github.ronycce445.pennywise.dto.MonthlyReportResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ReportExportService {

    private final MonthlyReportService monthlyReportService;

    public String generateMonthlyReportCsv(LocalDate month) {

        MonthlyReportResponse report = monthlyReportService.generateMonthlyReport(month);

        StringBuilder csv = new StringBuilder();

        csv.append("Field,Value\n");

        csv.append("Month,").append(report.getMonth()).append("\n");
        csv.append("Total Income,").append(report.getTotalIncome()).append("\n");
        csv.append("Total Expenses,").append(report.getTotalExpenses()).append("\n");
        csv.append("Balance,").append(report.getBalance()).append("\n");

        if (report.getBudget() != null) {
            csv.append("Budget Limit,").append(report.getBudget().getLimit()).append("\n");
            csv.append("Budget Spent,").append(report.getBudget().getSpent()).append("\n");
            csv.append("Budget Remaining,").append(report.getBudget().getRemaining()).append("\n");
            csv.append("Budget Used (%),").append(report.getBudget().getPercentageUsed()).append("\n");
        }

        if (report.getHighestSpendingCategory() != null) {
            csv.append("Highest Spending Category,")
                    .append(report.getHighestSpendingCategory().getCategoryName())
                    .append("\n");

            csv.append("Category Amount,")
                    .append(report.getHighestSpendingCategory().getAmount())
                    .append("\n");
        }

        return csv.toString();
    }

}

