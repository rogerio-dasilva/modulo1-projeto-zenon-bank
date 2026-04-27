package br.com.zenon;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ListTransactionListRepository implements ITransactionListRepository {

    private final List<Transaction> lista;

    public ListTransactionListRepository(List<Resultado<Transaction>> lista) {
        this.lista = lista.stream().map(r -> r.getResultado()).collect(Collectors.toList());
    }

    @Override
    public Optional<Transaction> getTransactionFirstPorNomeOrigem(String nome) {
        long inicio = System.nanoTime();
        var op = lista.stream().filter(t -> t.origin().name().equals(nome) ).findFirst();
        IO.println(String.format("List First. Tempo gasto: %f segundos", (System.nanoTime() - inicio) / 1_000_000_000D));
        return op;
    }

    @Override
    public Optional<Transaction> getTransactionLastPorNomeOrigem(String nome) {
        long inicio = System.nanoTime();
        var op = Optional.ofNullable(lista.stream().filter(t -> t.origin().name().equals(nome)).toList().getLast());
        IO.println(String.format("List Last.  Tempo gasto: %f segundos", (System.nanoTime() - inicio) / 1_000_000_000D ));
        return op;
    }

    @Override
    public boolean save(Transaction transaction) {
        return false;
    }
}
