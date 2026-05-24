package br.com.zenon;

import java.time.LocalDateTime;

public class IngestionMain {

    static final String RAIZ = "/home/administrador/kdi/git/github/unipds";
    static TransactionSQLRepository sqlRepository = new TransactionSQLRepository();

    static void main() {
        var eficiente = new EfficientTransactionIngestor(RAIZ + "/modulo1-projeto-zenon-bank/data/PS_20174392719_1491204439457_log.csv");

//        List<Transaction> lista = new TransactionIngestor(RAIZ + "/modulo1-projeto-zenon-bank/data/PS_20174392719_1491204439457_log.csv")
//                .ler(10_000).stream().map(t -> t.getResultado()).toList();


//        incluirStream(eficiente);
//        incluirStreamBatch(eficiente);
//        incluirStreamAsBatch(eficiente);
        incluirStreamAsBatchService(eficiente);
//        incluirService(eficiente);
//        buscar("C1231006815");
//        buscar("C12345");
    }

    // Primeiro: 1 hora e meia (SAVE. Tempo gasto: 5646,705666 segundos)
    // Segundo: 7 minutos (SAVE. Tempo gasto: 441,142330 segundos);
    // Terceiro: 2 minutos (SAVE. Tempo gasto: 117,847125 segundos)

    private static void buscar(String nome) {
        var resp = sqlRepository.getTransactionFirstPorNomeOrigem(nome);
        resp.ifPresentOrElse(
                t -> IO.println("Encontrou: " + t),
                () -> IO.println("Não encontrou")
        );
    }

    private static void incluirStream(EfficientTransactionIngestor efficientTransactionIngestor) {
        IO.println(LocalDateTime.now());
        long inicio = System.nanoTime();
        efficientTransactionIngestor.readAsStream(10_000, t -> sqlRepository.save(t));
        IO.println(String.format("SAVE. Tempo gasto: %f segundos", (System.nanoTime() - inicio) / 1_000_000_000D));
        IO.println(LocalDateTime.now());
    }

    private static void incluirStreamBatch(EfficientTransactionIngestor efficientTransactionIngestor) {
        IO.println(LocalDateTime.now());
        long inicio = System.nanoTime();
        efficientTransactionIngestor.readBatch(0, 100, t -> sqlRepository.saveAll(t));
        IO.println(String.format("SAVE. Tempo gasto: %f segundos", (System.nanoTime() - inicio) / 1_000_000_000D));
        IO.println(LocalDateTime.now());
    }
    private static void incluirStreamAsBatch(EfficientTransactionIngestor efficientTransactionIngestor) {
        IO.println(LocalDateTime.now());
        long inicio = System.nanoTime();
        efficientTransactionIngestor.readAsBatch( t -> sqlRepository.saveAll(t));
        IO.println(String.format("SAVE. Tempo gasto: %f segundos", (System.nanoTime() - inicio) / 1_000_000_000D));
        IO.println(LocalDateTime.now());
    }
    private static void incluirStreamAsBatchService(EfficientTransactionIngestor efficientTransactionIngestor) {
        IO.println(LocalDateTime.now());
        long inicio = System.nanoTime();
        efficientTransactionIngestor.readAsBatchService( t -> sqlRepository.saveAll(t));
        IO.println(String.format("SAVE. Tempo gasto: %f segundos", (System.nanoTime() - inicio) / 1_000_000_000D));
        IO.println(LocalDateTime.now());
    }

    private static void incluirService(EfficientTransactionIngestor efficientTransactionIngestor) {
        IO.println(LocalDateTime.now());
        long inicio = System.nanoTime();
        efficientTransactionIngestor.readBatchThread(2_500, t -> sqlRepository.saveAll(t));
        IO.println(String.format("SAVE. Tempo gasto: %f segundos", (System.nanoTime() - inicio) / 1_000_000_000D));
        IO.println(LocalDateTime.now());
    }
}
