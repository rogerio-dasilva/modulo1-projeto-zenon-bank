package br.com.zenon;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Gatherers;
import java.util.stream.Stream;

public class EfficientTransactionIngestor {

    private final File arquivo;

    public EfficientTransactionIngestor(String nomeArquivo) {
        arquivo = new File(nomeArquivo);
    }

    public void readAsStream(int linhas, Consumer<Transaction> transactionConsumer) {
        try {
            Stream<String> linhasArquivo = Files.lines(arquivo.toPath()).skip(1);
            if (linhas > 0) {
                linhasArquivo = linhasArquivo.limit(linhas);
            }
            linhasArquivo.map((linha) -> Transaction.parse(linha))
                    .filter(r -> r.isSucesso())
                    .forEach(r -> transactionConsumer.accept(r.getResultado()));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public void readBatch(int linhas, Consumer<List<Transaction>> transactionConsumer) {
        try {
            if (linhas <= 0) {
                throw new IllegalArgumentException("O número de linhas deve ser maior que zero para leitura em lote.");
            }
            Stream<String> linhasArquivo = Files.lines(arquivo.toPath()).skip(1);
            linhasArquivo.map((linha) -> Transaction.parse(linha))
                    .filter(r -> r.isSucesso())
                    .gather(Gatherers.windowFixed(linhas))
                    .forEach(r -> {
                        List<Transaction> l = r.stream().map(r2 -> r2.getResultado()).collect(Collectors.toList());
                        transactionConsumer.accept(l);
                    });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public void readBatchThread(int linhas, Consumer<List<Transaction>> transactionConsumer) {
//        try {
//            manualExecutor.submit(() -> {
//                try {
//                    Aguardar.umSegundo();
//                } catch (InterruptedException e) {
//                    Thread.currentThread().interrupt();
//                }
//                System.out.println("Tarefa no executor manual concluída.");
//            });
//        } finally {
//            shutdownAndAwaitTermination(manualExecutor);
//        }

        ExecutorService es = Executors.newFixedThreadPool(4);
        try {
            if (linhas <= 0) {
                throw new IllegalArgumentException("O número de linhas deve ser maior que zero para leitura em lote.");
            }
            Stream<String> linhasArquivo = Files.lines(arquivo.toPath()).skip(1);
            linhasArquivo.map((linha) -> Transaction.parse(linha))
                    .filter(r -> r.isSucesso())
                    .gather(Gatherers.windowFixed(linhas))
                    .forEach(r -> {
                        IO.println("save " + LocalDateTime.now());
                        List<Transaction> l = r.stream().map(r2 -> r2.getResultado()).collect(Collectors.toList());
                        es.submit(() -> transactionConsumer.accept(l));
                    });
//            shutdownAndAwaitTermination(es);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
//            shutdownAndAwaitTermination(es);
        }
    }

    static void shutdownAndAwaitTermination(ExecutorService pool) {
        // Desabilita novas tarefas de serem submetidas.
        pool.shutdown();
        try {
            // Espera um tempo razoável para as tarefas existentes terminarem.
            if (!pool.awaitTermination(60, TimeUnit.SECONDS)) {
                // Cancela tarefas em execução.
                pool.shutdownNow();
                // Espera um tempo razoável para as tarefas responderem ao cancelamento.
                if (!pool.awaitTermination(60, TimeUnit.SECONDS))
                    System.err.println("O pool não terminou.");
            }
        } catch (InterruptedException ie) {
            // (Re)Cancela se a thread atual for interrompida.
            pool.shutdownNow();
            // Preserva o status de interrupção.
            Thread.currentThread().interrupt();
        }
    }
}
