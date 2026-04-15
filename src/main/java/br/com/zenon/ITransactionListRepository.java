package br.com.zenon;

import java.util.Optional;

public interface ITransactionListRepository {
    Optional<Transaction> getTransactionFirstPorNomeOrigem(String nome);

    Optional<Transaction> getTransactionLastPorNomeOrigem(String nome);
}
