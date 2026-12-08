
package io.github.ronycce445.pennywise.controller;

import io.github.ronycce445.pennywise.dto.BudgetRequest;
import io.github.ronycce445.pennywise.dto.BudgetResponse;
import io.github.ronycce445.pennywise.exception.BudgetNotFoundException;
import io.github.ronycce445.pennywise.exception.GlobalExceptionHandler;
import io.github.ronycce445.pennywise.service.BudgetService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BudgetController.class)
@Import(GlobalExceptionHandler.class)
class BudgetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BudgetService budgetService;

    @Test
    void shouldCreateBudgetAndReturn201() throws Exception {

        BudgetResponse response = new BudgetResponse();
        response.setId(1L);
        response.setAmount(new BigDecimal("20000.00"));
        response.setMonth(LocalDate.of(2026, 12, 1));
        response.setSpent(new BigDecimal("3500.00"));
        response.setRemaining(new BigDecimal("16500.00"));
        response.setPercentageUsed(new BigDecimal("17.50"));

        when(budgetService.createBudget(any(BudgetRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/budgets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "amount": 20000.00,
                                    "month": "2026-12-01"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.amount").value(20000.00))
                .andExpect(jsonPath("$.month").value("2026-12-01"))
                .andExpect(jsonPath("$.spent").value(3500.00))
                .andExpect(jsonPath("$.remaining").value(16500.00))
                .andExpect(jsonPath("$.percentageUsed").value(17.50));

        verify(budgetService).createBudget(any(BudgetRequest.class));
    }

    @Test
    void shouldRejectInvalidBudgetRequest() throws Exception {

        mockMvc.perform(post("/api/budgets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "amount": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation Failed"))
                .andExpect(jsonPath("$.details.amount").exists())
                .andExpect(jsonPath("$.details.month").exists());

        verifyNoInteractions(budgetService);
    }

    @Test
    void shouldReturnBudgetsForMonth() throws Exception {

        BudgetResponse response = new BudgetResponse();
        response.setId(1L);
        response.setAmount(new BigDecimal("20000.00"));
        response.setMonth(LocalDate.of(2026, 12, 1));
        response.setSpent(new BigDecimal("3500.00"));
        response.setRemaining(new BigDecimal("16500.00"));
        response.setPercentageUsed(new BigDecimal("17.50"));

        when(budgetService.getBudgetsByMonth(LocalDate.of(2026, 12, 1)))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/budgets")
                        .param("month", "2026-12-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].amount").value(20000.00))
                .andExpect(jsonPath("$[0].month").value("2026-12-01"))
                .andExpect(jsonPath("$[0].percentageUsed").value(17.50));

        verify(budgetService).getBudgetsByMonth(LocalDate.of(2026, 12, 1));
    }

    @Test
    void shouldReturn404WhenBudgetDoesNotExist() throws Exception {

        when(budgetService.getBudgetById(99999L))
                .thenThrow(new BudgetNotFoundException(99999L));

        mockMvc.perform(get("/api/budgets/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Budget not found with id: 99999"));
    }
}
