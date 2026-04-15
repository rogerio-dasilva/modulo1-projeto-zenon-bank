package br.com.zenon;

import java.util.List;

public class BenchmarkMain {

    static final String RAIZ = "/home/administrador/kdi/git/github/unipds";

    static void main() {

        List<Resultado<Transaction>> lista = new TransactionIngestor(RAIZ + "/modulo1-projeto-zenon-bank/data/PS_20174392719_1491204439457_log.csv").ler(100_000);
        benchmarkFirst(lista, "C1231006815");
        benchmarkFirst(lista, "C12345");
        benchmarkLast(lista, "C1868032458");
    }


    private static void benchmarkLast(List<Resultado<Transaction>> lista, String cliente) {
        new ListTransactionListRepository(lista).getTransactionLastPorNomeOrigem(cliente)
                .ifPresentOrElse(
                        t -> IO.println(t),
                        () -> IO.println("Transação não encontrada para o cliente: " + cliente)
                );

        new MapTransactionListRepository(lista).getTransactionLastPorNomeOrigem(cliente)
                .ifPresentOrElse(
                        t -> IO.println(t),
                        () -> IO.println("Transação não encontrada para o cliente: " + cliente)
                );
    }
    private static void benchmarkFirst(List<Resultado<Transaction>> lista, String cliente) {
        new ListTransactionListRepository(lista).getTransactionFirstPorNomeOrigem(cliente)
                .ifPresentOrElse(
                        t -> IO.println(t),
                        () -> IO.println("Transação não encontrada para o cliente: " + cliente)
                );

        new MapTransactionListRepository(lista).getTransactionFirstPorNomeOrigem(cliente)
                .ifPresentOrElse(
                        t -> IO.println(t),
                        () -> IO.println("Transação não encontrada para o cliente: " + cliente)
                );

    }

}
