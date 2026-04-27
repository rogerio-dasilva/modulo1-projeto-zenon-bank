package br.com.zenon;

import java.util.List;
import java.util.Optional;

public interface ITransactionListRepository {

    Optional<Transaction> getTransactionFirstPorNomeOrigem(String nome);

    Optional<Transaction> getTransactionLastPorNomeOrigem(String nome);

    boolean save(Transaction transaction);

    default boolean saveAll(List<Transaction> lista){
        lista.stream().forEach(t -> save(t));
        return true;
    }
}
