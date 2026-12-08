package io.github.ronycce445.pennywise.service;

import io.github.ronycce445.pennywise.dto.TransactionRequest;
import io.github.ronycce445.pennywise.dto.TransactionResponse;
import io.github.ronycce445.pennywise.entity.Category;
import io.github.ronycce445.pennywise.entity.Transaction;
import io.github.ronycce445.pennywise.enums.TransactionType;
import io.github.ronycce445.pennywise.exception.CategoryNotFoundException;
import io.github.ronycce445.pennywise.exception.CategoryTypeMismatchException;
import io.github.ronycce445.pennywise.exception.TransactionNotFoundException;
import io.github.ronycce445.pennywise.repository.CategoryRepository;
import io.github.ronycce445.pennywise.repository.TransactionRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void testServiceInitialization() {
        assertNotNull(transactionService);
    }
    @Test
    void shouldCreateTransactionWithValidCategory() {

        // Arrange: Prepare the request
        TransactionRequest request = new TransactionRequest();

        request.setTitle("Grocery Shopping");
        request.setAmount(new BigDecimal("3500.00"));
        request.setType(TransactionType.EXPENSE);
        request.setDate(LocalDate.of(2026, 12, 4));
        request.setDescription("Monthly groceries");
        request.setCategoryId(3L);

        // Arrange: Prepare a mock category
        Category category = mock(Category.class);

        when(category.getId()).thenReturn(3L);
        when(category.getName()).thenReturn("Food");
        when(category.getType()).thenReturn(TransactionType.EXPENSE);

        when(categoryRepository.findById(3L))
                .thenReturn(Optional.of(category));

        // Arrange: Simulate saving the transaction
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act: Execute the service method
        TransactionResponse response =
                transactionService.createTransaction(request);

        // Assert: Verify the response
        assertEquals("Grocery Shopping", response.getTitle());
        assertEquals(new BigDecimal("3500.00"), response.getAmount());
        assertEquals(3L, response.getCategoryId());
        assertEquals("Food", response.getCategoryName());

        // Assert: Verify the category was actually associated
        ArgumentCaptor<Transaction> captor =
                ArgumentCaptor.forClass(Transaction.class);

        verify(transactionRepository).save(captor.capture());

        assertSame(category, captor.getValue().getCategory());
    }

    @Test
    void shouldCreateTransactionWithoutCategory() {

        // Arrange
        TransactionRequest request = new TransactionRequest();
        request.setTitle("Uncategorized purchase");
        request.setAmount(new BigDecimal("250.00"));
        request.setType(TransactionType.EXPENSE);
        request.setDate(LocalDate.of(2026, 12, 9));
        request.setDescription("Testing optional category");
        request.setCategoryId(null);

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        TransactionResponse response =
                transactionService.createTransaction(request);

        // Assert
        assertEquals("Uncategorized purchase", response.getTitle());
        assertEquals(new BigDecimal("250.00"), response.getAmount());
        assertNull(response.getCategoryId());
        assertNull(response.getCategoryName());

        ArgumentCaptor<Transaction> captor =
                ArgumentCaptor.forClass(Transaction.class);

        verify(transactionRepository).save(captor.capture());
        assertNull(captor.getValue().getCategory());

        verifyNoInteractions(categoryRepository);
    }



    @Test
    void shouldThrowExceptionWhenCategoryDoesNotExist() {
        // Arrange
        TransactionRequest request = new TransactionRequest();
        request.setCategoryId(999L);
        request.setType(TransactionType.EXPENSE);

        when(categoryRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                CategoryNotFoundException.class,
                () -> transactionService.createTransaction(request)
        );

        verify(transactionRepository, never()).save(any(Transaction.class));
    }
    @Test
    void shouldThrowExceptionWhenCategoryTypeDoesNotMatch() {
        // Arrange
        TransactionRequest request = new TransactionRequest();
        request.setCategoryId(3L);
        request.setType(TransactionType.INCOME);

        Category category = mock(Category.class);
        when(category.getType()).thenReturn(TransactionType.EXPENSE);

        when(categoryRepository.findById(3L))
                .thenReturn(Optional.of(category));

        // Act & Assert
        assertThrows(
                CategoryTypeMismatchException.class,
                () -> transactionService.createTransaction(request)
        );

        verify(transactionRepository, never()).save(any(Transaction.class));
    }


    @Test
    void shouldReturnTransactionWhenIdExists() {
        // Arrange
        Transaction transaction = new Transaction();
        transaction.setTitle("Monthly Salary");
        transaction.setAmount(new BigDecimal("45000.00"));
        transaction.setType(TransactionType.INCOME);
        transaction.setDate(LocalDate.of(2026, 12, 1));
        transaction.setDescription("December salary");

        when(transactionRepository.findById(2L))
                .thenReturn(Optional.of(transaction));

        // Act
        TransactionResponse response =
                transactionService.getTransactionById(2L);

        // Assert
        assertEquals("Monthly Salary", response.getTitle());
        assertEquals(new BigDecimal("45000.00"), response.getAmount());
        assertEquals(TransactionType.INCOME, response.getType());

        verify(transactionRepository).findById(2L);
    }

    @Test
    void shouldThrowExceptionWhenTransactionDoesNotExist() {
        // Arrange
        when(transactionRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                TransactionNotFoundException.class,
                () -> transactionService.getTransactionById(999L)
        );
    }

    @Test
    void shouldReturnAllTransactionsAsResponseDtos() {
        // Arrange
        Transaction first = new Transaction();
        first.setTitle("Monthly Salary");
        first.setAmount(new BigDecimal("45000.00"));
        first.setType(TransactionType.INCOME);
        first.setDate(LocalDate.of(2026, 12, 1));

        Transaction second = new Transaction();
        second.setTitle("Grocery Shopping");
        second.setAmount(new BigDecimal("3500.00"));
        second.setType(TransactionType.EXPENSE);
        second.setDate(LocalDate.of(2026, 12, 4));

        when(transactionRepository.findAll())
                .thenReturn(List.of(first, second));

        // Act
        List<TransactionResponse> responses =
                transactionService.getAllTransactions();

        // Assert
        assertEquals(2, responses.size());
        assertEquals("Monthly Salary", responses.get(0).getTitle());
        assertEquals("Grocery Shopping", responses.get(1).getTitle());

        verify(transactionRepository).findAll();
    }

    @Test
    void shouldUpdateExistingTransaction() {
        // Arrange
        Transaction existing = new Transaction();
        existing.setTitle("Old Title");
        existing.setAmount(new BigDecimal("1000.00"));
        existing.setType(TransactionType.EXPENSE);
        existing.setDate(LocalDate.of(2026, 12, 1));

        Category category = mock(Category.class);
        when(category.getId()).thenReturn(3L);
        when(category.getName()).thenReturn("Food");
        when(category.getType()).thenReturn(TransactionType.EXPENSE);

        TransactionRequest request = new TransactionRequest();
        request.setTitle("Updated Grocery Shopping");
        request.setAmount(new BigDecimal("3500.00"));
        request.setType(TransactionType.EXPENSE);
        request.setDate(LocalDate.of(2026, 12, 4));
        request.setDescription("Updated groceries");
        request.setCategoryId(3L);

        when(transactionRepository.findById(2L))
                .thenReturn(Optional.of(existing));
        when(categoryRepository.findById(3L))
                .thenReturn(Optional.of(category));
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        TransactionResponse response =
                transactionService.updateTransaction(2L, request);

        // Assert
        assertEquals("Updated Grocery Shopping", response.getTitle());
        assertEquals(new BigDecimal("3500.00"), response.getAmount());
        assertEquals(3L, response.getCategoryId());
        assertEquals("Food", response.getCategoryName());

        verify(transactionRepository).save(existing);
    }

    @Test
    void shouldUpdateTransactionWithoutCategory() {

        // Arrange
        Transaction existing = new Transaction();
        existing.setTitle("Old Title");
        existing.setAmount(new BigDecimal("1000.00"));
        existing.setType(TransactionType.EXPENSE);
        existing.setDate(LocalDate.of(2026, 12, 1));

        TransactionRequest request = new TransactionRequest();
        request.setTitle("Updated uncategorized purchase");
        request.setAmount(new BigDecimal("300.00"));
        request.setType(TransactionType.EXPENSE);
        request.setDate(LocalDate.of(2026, 12, 9));
        request.setDescription("Testing optional category during update");
        request.setCategoryId(null);

        when(transactionRepository.findById(2L))
                .thenReturn(Optional.of(existing));

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        TransactionResponse response =
                transactionService.updateTransaction(2L, request);

        // Assert
        assertEquals("Updated uncategorized purchase", response.getTitle());
        assertEquals(new BigDecimal("300.00"), response.getAmount());
        assertNull(response.getCategoryId());
        assertNull(response.getCategoryName());

        verify(transactionRepository).save(existing);
        assertNull(existing.getCategory());

        verifyNoInteractions(categoryRepository);
    }



    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingTransaction() {
        // Arrange
        TransactionRequest request = new TransactionRequest();

        when(transactionRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                TransactionNotFoundException.class,
                () -> transactionService.updateTransaction(999L, request)
        );

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void shouldDeleteTransactionWhenIdExists() {
        // Arrange
        Transaction transaction = new Transaction();

        when(transactionRepository.findById(2L))
                .thenReturn(Optional.of(transaction));

        // Act
        transactionService.deleteTransaction(2L);

        // Assert
        verify(transactionRepository).delete(transaction);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingTransaction() {
        // Arrange
        when(transactionRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                TransactionNotFoundException.class,
                () -> transactionService.deleteTransaction(999L)
        );

        verify(transactionRepository, never()).delete(any(Transaction.class));
    }
}

