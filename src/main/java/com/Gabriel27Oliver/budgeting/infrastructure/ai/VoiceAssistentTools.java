package com.Gabriel27Oliver.budgeting.infrastructure.ai;

import com.Gabriel27Oliver.budgeting.application.usecase.CreateTransactionUseCase;
import com.Gabriel27Oliver.budgeting.application.usecase.GetBalanceUseCase;
import com.Gabriel27Oliver.budgeting.application.usecase.ListTransactionUseCase;
import com.Gabriel27Oliver.budgeting.domain.model.Transaction;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionCategory;
import com.Gabriel27Oliver.budgeting.domain.model.TransactionType;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class VoiceAssistentTools {

    private final CreateTransactionUseCase createTransactionUseCase;
    private final ListTransactionUseCase listTransactionUseCase;
    private final GetBalanceUseCase getBalanceUseCase;

    @Tool(description = "Registra uma nova transação financeira (receita ou despesa) informada pelo usuário por voz")
    public String registrarTransacao(
            @ToolParam(description = "Valor da transação, sempre um número positivo") BigDecimal valor,
            @ToolParam(description = "Tipo da transação: INCOME para receita, EXPENSE para despesa") TransactionType tipo,
            @ToolParam(description = "Categoria da transação: CONTAS, ALIMENTACAO, FARMACIA, LAZER, STREAMING, JOGOS, SALARIO, FREELANCE ou OUTROS", required = false) TransactionCategory categoria,
            @ToolParam(description = "Descrição livre da transação, se houver", required = false) String descricao) {

        Transaction transaction = createTransactionUseCase.execute(valor, tipo, categoria, descricao, LocalDateTime.now());

        return "Transação registrada com sucesso: %s de R$ %.2f em %s".formatted(
                tipo == TransactionType.EXPENSE ? "despesa" : "receita",
                transaction.getAmount(),
                transaction.getCategory() != null ? transaction.getCategory() : "sem categoria");
    }

    @Tool(description = "Lista as transações financeiras já registradas, podendo opcionalmente filtrar por tipo")
    public String listarTransacoes(
            @ToolParam(description = "Tipo para filtrar: INCOME, EXPENSE, ou deixe vazio para listar todas", required = false) TransactionType tipo) {

        List<Transaction> transactions = listTransactionUseCase.execute(tipo);
        if (transactions.isEmpty()) {
            return "Nenhuma transação encontrada.";
        }

        return transactions.stream()
                .map(t -> "- %s: R$ %.2f (%s)".formatted(
                        t.getType() == TransactionType.EXPENSE ? "despesa" : "receita",
                        t.getAmount(),
                        t.getCategory() != null ? t.getCategory() : "sem categoria"))
                .collect(Collectors.joining("\n"));
    }

    @Tool(description = "Lista as transações financeiras filtradas por uma categoria específica, ex: 'quanto eu gastei com alimentação'")
    public String listarTransacoesPorCategoria(
            @ToolParam(description = "Categoria para filtrar: CONTAS, ALIMENTACAO, FARMACIA, LAZER, STREAMING, JOGOS, SALARIO, FREELANCE ou OUTROS") TransactionCategory categoria) {

        List<Transaction> transactions = listTransactionUseCase.execute(categoria);
        if (transactions.isEmpty()) {
            return "Nenhuma transação encontrada na categoria %s.".formatted(categoria);
        }

        BigDecimal total = transactions.stream()
                .map(Transaction::signedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String detalhes = transactions.stream()
                .map(t -> "- %s: R$ %.2f".formatted(
                        t.getType() == TransactionType.EXPENSE ? "despesa" : "receita",
                        t.getAmount()))
                .collect(Collectors.joining("\n"));

        return "Categoria %s — total: R$ %.2f\n%s".formatted(categoria, total, detalhes);
    }

    @Tool(description = "Consulta o saldo atual (receitas menos despesas), opcionalmente restrito a um tipo")
    public String consultarSaldo(
            @ToolParam(description = "Tipo para restringir o cálculo, ou deixe vazio para o saldo geral", required = false) TransactionType tipo) {

        BigDecimal saldo = tipo != null ? getBalanceUseCase.executeForType(tipo) : getBalanceUseCase.execute();
        return "O saldo atual é de R$ %.2f".formatted(saldo);
    }
}