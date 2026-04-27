package br.com.zenon;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class MapTransactionListRepository implements ITransactionListRepository {

    private final Map<String, Transaction> mapa;

    public MapTransactionListRepository(List<Resultado<Transaction>> lista) {
        this.mapa = lista.stream().collect(Collectors.toMap(
                r -> r.getResultado().origin().name(),
                r -> r.getResultado(),
                (t1, t2) -> t1
        ));
    }

    @Override
    public Optional<Transaction> getTransactionFirstPorNomeOrigem(String nome) {
        long inicio = System.nanoTime();
        var op = Optional.ofNullable(mapa.get(nome));
        IO.println(String.format("Map First. Tempo gasto: %f segundos", (System.nanoTime() - inicio) / 1_000_000_000D));
        return op;
    }

    @Override
    public Optional<Transaction> getTransactionLastPorNomeOrigem(String nome) {
        long inicio = System.nanoTime();
        var op = Optional.ofNullable(mapa.get(nome));
        IO.println(String.format("Map Last.  Tempo gasto: %f segundos", (System.nanoTime() - inicio) / 1_000_000_000D ));
        return op;
    }

    @Override
    public boolean save(Transaction transaction) {
        return false;
    }
}
