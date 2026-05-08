package br.com.zenon;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class IngestionMain {

    static final String RAIZ = "/home/administrador/kdi/git/github/unipds";
    static TransactionSQLRepository sqlRepository = new TransactionSQLRepository();

    static void main() {
        var eficiente = new EfficientTransactionIngestor(RAIZ + "/modulo1-projeto-zenon-bank/data/PS_20174392719_1491204439457_log.csv");

//        List<Transaction> lista = new TransactionIngestor(RAIZ + "/modulo1-projeto-zenon-bank/data/PS_20174392719_1491204439457_log.csv")
//                .ler(10_000).stream().map(t -> t.getResultado()).toList();


        incluir(eficiente);
//        buscar("C1231006815");
//        buscar("C12345");
    }

    // Primeiro: 1 hora e meia (SAVE. Tempo gasto: 5646,705666 segundos)
    // Segundo: 7 minutos (SAVE. Tempo gasto: 441,142330 segundos)
    // Terceiro:

    private static void buscar(String nome) {
        var resp = sqlRepository.getTransactionFirstPorNomeOrigem(nome);
        resp.ifPresentOrElse(
                t -> IO.println("Encontrou: " + t),
                () -> IO.println("Não encontrou")
        );
    }

    private static void incluir(EfficientTransactionIngestor efficientTransactionIngestor) {
        IO.println(LocalDateTime.now());
        long inicio = System.nanoTime();
        efficientTransactionIngestor.readBatch(10_000, t -> sqlRepository.saveAll(t));
        IO.println(String.format("SAVE. Tempo gasto: %f segundos", (System.nanoTime() - inicio) / 1_000_000_000D));
        IO.println(LocalDateTime.now());
    }

    private static void incluirService(EfficientTransactionIngestor efficientTransactionIngestor) {
        IO.println(LocalDateTime.now());
        long inicio = System.nanoTime();
        efficientTransactionIngestor.readBatchThread(10_000, t -> sqlRepository.saveAll(t));
        IO.println(String.format("SAVE. Tempo gasto: %f segundos", (System.nanoTime() - inicio) / 1_000_000_000D));
        IO.println(LocalDateTime.now());
    }
}
