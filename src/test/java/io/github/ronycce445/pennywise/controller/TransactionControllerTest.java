
package io.github.ronycce445.pennywise.controller;

import io.github.ronycce445.pennywise.dto.TransactionRequest;
import io.github.ronycce445.pennywise.dto.TransactionResponse;
import io.github.ronycce445.pennywise.enums.TransactionType;
import io.github.ronycce445.pennywise.exception.GlobalExceptionHandler;
import io.github.ronycce445.pennywise.exception.TransactionNotFoundException;
import io.github.ronycce445.pennywise.service.TransactionService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
@Import(GlobalExceptionHandler.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransactionService transactionService;

    @Test
    void shouldCreateTransactionAndReturn201() throws Exception {

        TransactionResponse response = new TransactionResponse();
        response.setId(1L);
        response.setTitle("Groceries");
        response.setAmount(new BigDecimal("500.00"));
        response.setType(TransactionType.EXPENSE);
        response.setDate(LocalDate.of(2026, 12, 9));
        response.setDescription("Monthly groceries");
        response.setCategoryId(null);
        response.setCategoryName(null);

        when(transactionService.createTransaction(any(TransactionRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Groceries",
                                    "amount": 500.00,
                                    "type": "EXPENSE",
                                    "date": "2026-12-09",
                                    "description": "Monthly groceries"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Groceries"))
                .andExpect(jsonPath("$.amount").value(500.00))
                .andExpect(jsonPath("$.type").value("EXPENSE"))
                .andExpect(jsonPath("$.categoryId").doesNotExist());

        verify(transactionService).createTransaction(any(TransactionRequest.class));
    }

    @Test
    void shouldRejectInvalidTransactionRequest() throws Exception {

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "",
                                    "amount": 0,
                                    "type": "EXPENSE"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation Failed"))
                .andExpect(jsonPath("$.details.title").exists())
                .andExpect(jsonPath("$.details.amount").exists())
                .andExpect(jsonPath("$.details.date").exists());

        verifyNoInteractions(transactionService);
    }

    @Test
    void shouldReturn404WhenTransactionDoesNotExist() throws Exception {

        when(transactionService.getTransactionById(99999L))
                .thenThrow(new TransactionNotFoundException(99999L));

        mockMvc.perform(get("/api/transactions/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Transaction not found with ID: 99999"));
    }

    @Test
    void shouldDeleteTransactionAndReturn204() throws Exception {

        doNothing().when(transactionService).deleteTransaction(1L);

        mockMvc.perform(delete("/api/transactions/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(transactionService).deleteTransaction(1L);
    }
}
