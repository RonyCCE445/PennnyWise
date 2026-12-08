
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;

    public TransactionService(
            TransactionRepository transactionRepository,
            CategoryRepository categoryRepository) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
    }

    // CREATE
    public TransactionResponse createTransaction(TransactionRequest request) {

        Transaction transaction = new Transaction();

        transaction.setTitle(request.getTitle());
        transaction.setAmount(request.getAmount());
        transaction.setType(request.getType());
        transaction.setDate(request.getDate());
        transaction.setDescription(request.getDescription());

        Category category = getValidatedCategory(
                request.getCategoryId(),
                request.getType()
        );

        transaction.setCategory(category);

        Transaction savedTransaction = transactionRepository.save(transaction);

        return mapToResponse(savedTransaction);
    }

    // READ ALL
    @Transactional(readOnly = true)
    public List<TransactionResponse> getAllTransactions() {
        return transactionRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // READ BY ID
    @Transactional(readOnly = true)
    public TransactionResponse getTransactionById(Long id) {

        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException(id));

        return mapToResponse(transaction);
    }

    // UPDATE
    public TransactionResponse updateTransaction(
            Long id,
            TransactionRequest request) {

        Transaction existingTransaction = transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException(id));

        Category category = getValidatedCategory(
                request.getCategoryId(),
                request.getType()
        );

        existingTransaction.setTitle(request.getTitle());
        existingTransaction.setAmount(request.getAmount());
        existingTransaction.setType(request.getType());
        existingTransaction.setDate(request.getDate());
        existingTransaction.setDescription(request.getDescription());
        existingTransaction.setCategory(category);

        Transaction updatedTransaction =
                transactionRepository.save(existingTransaction);

        return mapToResponse(updatedTransaction);
    }

    // DELETE
    public void deleteTransaction(Long id) {

        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException(id));

        transactionRepository.delete(transaction);
    }

    // CATEGORY VALIDATION
    private Category getValidatedCategory(Long categoryId, TransactionType type) {

        if (categoryId == null) {
            return null;
        }

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId));

        if (category.getType() != type) {
            throw new CategoryTypeMismatchException();
        }

        return category;
    }

    // ENTITY TO RESPONSE DTO MAPPING
    private TransactionResponse mapToResponse(Transaction transaction) {

        TransactionResponse response = new TransactionResponse();

        response.setId(transaction.getId());
        response.setTitle(transaction.getTitle());
        response.setAmount(transaction.getAmount());
        response.setType(transaction.getType());
        response.setDate(transaction.getDate());
        response.setDescription(transaction.getDescription());

        if (transaction.getCategory() != null) {
            response.setCategoryId(transaction.getCategory().getId());
            response.setCategoryName(transaction.getCategory().getName());
        }

        return response;
    }
}
