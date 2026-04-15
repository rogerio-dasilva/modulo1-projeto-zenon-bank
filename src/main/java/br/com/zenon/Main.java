package br.com.zenon;

import java.util.List;

public class Main {

    static final String RAIZ = "/home/administrador/kdi/git/github/unipds";

    static void main() {

//        List<Resultado<Transaction>> lista = new TransactionIngestor(RAIZ + "/modulo1-projeto-zenon-bank/data/PS_20174392719_1491204439457_log.csv").ler(100_000);
//        benchmarkFirst(lista, "C1231006815");
//        benchmarkFirst(lista, "C12345");
//        benchmarkLast(lista, "C1868032458");
//        fraudAnalyzer(lista);

            report();
    }

    private static void report() {
        TransactionReport report = new TransactionReport(RAIZ + "/modulo1-projeto-zenon-bank/data/PS_20174392719_1491204439457_log.csv");
        report.relatorio(0);
    }

    private static void benchmarkLast(List<Resultado<Transaction>> lista, String cliente) {
//        var tr =new ListTransactionListRepository(lista);
//        var transaction = tr.getTransactionLastPorNomeOrigem(cliente);
//
//        if(transaction.isEmpty()){
//            IO.println("Transação não encontrada para o cliente: " + cliente);
//        } else {
//            IO.println(transaction.get());
//        }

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
//        var listaRepo = new ListTransactionListRepository(lista);
//        var transaction = listaRepo.getTransactionFirstPorNomeOrigem(cliente);
//
//        if(transaction.isEmpty()){
//            IO.println("Transação não encontrada para o cliente: " + cliente);
//        } else {
//            IO.println(transaction.get());
//        }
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

    private static void fraudAnalyzer(List<Resultado<Transaction>> lista) {
        IO.println(lista.size());

        var fraude = new FraudAnalyzer(lista);
        fraude.quantidadeFraudes();
        fraude.maioresValoresFraudes();
        fraude.clientesSuspeitos();
        fraude.prejuizoTotal();
        fraude.prejuizoPorTipo();
    }
}
