package com.Gabriel27Oliver.budgeting.infrastructure.http;

import com.Gabriel27Oliver.budgeting.application.usecase.CreateTransactionUseCase;
import com.Gabriel27Oliver.budgeting.application.usecase.GetBalanceUseCase;
import com.Gabriel27Oliver.budgeting.application.usecase.GetTransactionUseCase;
import com.Gabriel27Oliver.budgeting.application.usecase.ListTransactionUseCase;
import com.Gabriel27Oliver.budgeting.domain.model.Transaction;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionCategory;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionId;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionType;
import com.Gabriel27Oliver.budgeting.infrastructure.http.dto.CreateTransactionRequest;
import com.Gabriel27Oliver.budgeting.infrastructure.http.dto.TransactionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final CreateTransactionUseCase createTransactionUseCase;
    private final ListTransactionUseCase listTransactionUseCase;
    private final GetTransactionUseCase getTransactionUseCase;
    private final GetBalanceUseCase getBalanceUseCase;

    @PostMapping
    public ResponseEntity<TransactionResponse> create(@RequestBody CreateTransactionRequest request) {
        Transaction transaction = createTransactionUseCase.execute(
                request.amount(), request.type(), request.category(),
                request.description(), LocalDateTime.now());
        return ResponseEntity.ok(TransactionResponse.fromDomain(transaction));
    }

    @GetMapping
    public ResponseEntity<List<TransactionResponse>> list(
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) TransactionCategory category) {

        List<Transaction> transactions = category != null
                ? listTransactionUseCase.execute(category)
                : listTransactionUseCase.execute(type);

        List<TransactionResponse> response = transactions.stream()
                .map(TransactionResponse::fromDomain)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/categories")
    public ResponseEntity<TransactionCategory[]> categories() {
        return ResponseEntity.ok(TransactionCategory.values());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> getById(@PathVariable String id) {
        Transaction transaction = getTransactionUseCase.execute(TransactionId.of(id));
        return ResponseEntity.ok(TransactionResponse.fromDomain(transaction));
    }

    @GetMapping("/balance")
    public ResponseEntity<BigDecimal> balance(@RequestParam(required = false) TransactionType type) {
        BigDecimal balance = type != null ? getBalanceUseCase.executeForType(type) : getBalanceUseCase.execute();
        return ResponseEntity.ok(balance);
    }
}