package io.github.ronycce445.pennywise.controller;

import io.github.ronycce445.pennywise.service.MonthlyReportService;
import io.github.ronycce445.pennywise.service.ReportExportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.nio.charset.StandardCharsets;

import java.time.LocalDate;
import static org.mockito.Mockito.verify;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.http.MediaType.parseMediaType;

import io.github.ronycce445.pennywise.dto.MonthlyReportResponse;
import io.github.ronycce445.pennywise.dto.MonthlyBudgetSummary;
import io.github.ronycce445.pennywise.dto.CategorySpendingSummary;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;


@WebMvcTest(MonthlyReportController.class)
class MonthlyReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MonthlyReportService monthlyReportService;

    @MockitoBean
    private ReportExportService reportExportService;

    @Test
    void shouldDownloadMonthlyReportCsv() throws Exception {

        // Arrange
        LocalDate month = LocalDate.of(2026, 12, 1);

        String csv = """
            Field,Value
            Month,2026-12-01
            Total Income,45000.00
            Total Expenses,3500.00
            Balance,41500.00
            """;

        when(reportExportService.generateMonthlyReportCsv(month))
                .thenReturn(csv);

        // Act & Assert
        mockMvc.perform(get("/api/reports/monthly/export/csv")
                        .param("month", "2026-12-01"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(parseMediaType("text/csv")))
                .andExpect(header().string(
                        "Content-Disposition",
                        "attachment; filename=monthly-report-2026-12-01.csv"
                ))
                .andExpect(content().string(csv));
    }

    @Test
    void shouldDownloadMonthlyReportPdf() throws Exception {

        // Arrange
        LocalDate month = LocalDate.of(2026, 12, 1);

        byte[] pdf = "%PDF-1.7 test content"
                .getBytes(StandardCharsets.US_ASCII);

        when(reportExportService.generateMonthlyReportPdf(month))
                .thenReturn(pdf);

        // Act & Assert
        mockMvc.perform(get("/api/reports/monthly/export/pdf")
                        .param("month", "2026-12-01"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"))
                .andExpect(header().string(
                        "Content-Disposition",
                        "attachment; filename=monthly-report-2026-12-01.pdf"
                ))
                .andExpect(content().bytes(pdf));
    }


    @Test
    void shouldReturnMonthlyReport() throws Exception {

        // Arrange
        LocalDate month = LocalDate.of(2026, 12, 1);

        MonthlyBudgetSummary budget = new MonthlyBudgetSummary();
        budget.setLimit(new BigDecimal("20000.00"));
        budget.setSpent(new BigDecimal("3500.00"));
        budget.setRemaining(new BigDecimal("16500.00"));
        budget.setPercentageUsed(new BigDecimal("17.50"));

        CategorySpendingSummary highestCategory = new CategorySpendingSummary();
        highestCategory.setCategoryId(1L);
        highestCategory.setCategoryName("Food");
        highestCategory.setAmount(new BigDecimal("3500.00"));

        MonthlyReportResponse response = new MonthlyReportResponse();
        response.setMonth(month);
        response.setTotalIncome(new BigDecimal("45000.00"));
        response.setTotalExpenses(new BigDecimal("3500.00"));
        response.setBalance(new BigDecimal("41500.00"));
        response.setBudget(budget);
        response.setHighestSpendingCategory(highestCategory);

        when(monthlyReportService.generateMonthlyReport(month))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/api/reports/monthly")
                        .param("month", "2026-12-01"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.month").value("2026-12-01"))
                .andExpect(jsonPath("$.totalIncome").value(45000.00))
                .andExpect(jsonPath("$.totalExpenses").value(3500.00))
                .andExpect(jsonPath("$.balance").value(41500.00))
                .andExpect(jsonPath("$.budget.limit").value(20000.00))
                .andExpect(jsonPath("$.budget.spent").value(3500.00))
                .andExpect(jsonPath("$.budget.remaining").value(16500.00))
                .andExpect(jsonPath("$.budget.percentageUsed").value(17.50))
                .andExpect(jsonPath("$.highestSpendingCategory.categoryId").value(1))
                .andExpect(jsonPath("$.highestSpendingCategory.categoryName").value("Food"))
                .andExpect(jsonPath("$.highestSpendingCategory.amount").value(3500.00));

        verify(monthlyReportService).generateMonthlyReport(month);
    }


}