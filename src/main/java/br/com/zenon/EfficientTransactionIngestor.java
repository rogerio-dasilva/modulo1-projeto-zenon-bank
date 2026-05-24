package br.com.zenon;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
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
    public void readBatch(int linhas, int janela, Consumer<List<Transaction>> transactionConsumer) {
        try {
            if (janela <= 0) {
                throw new IllegalArgumentException("O número janela deve ser maior que zero para leitura em lote.");
            }

            Stream<String> linhasArquivo = Files.lines(arquivo.toPath()).skip(1);
            if (linhas > 0) {
                linhasArquivo = linhasArquivo.limit(linhas);
            }
            linhasArquivo.map((linha) -> Transaction.parse(linha))
                    .filter(r -> r.isSucesso())
                    .gather(Gatherers.windowFixed(janela))
                    .forEach(r -> {
                        List<Transaction> l = r.stream().map(r2 -> r2.getResultado()).collect(Collectors.toList());
                        transactionConsumer.accept(l);
                    });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    static final int LIMIT = 10_000;
    static final int BATCH_SIZE = 2_500;

    public void readAsBatch(Consumer<List<Transaction>> transactionConsumer) {
        try(Stream<String> lines = Files.lines(arquivo.toPath()).skip(1)
            //    .limit(LIMIT)
            ;) {
            var iterator = lines.iterator();
            List<String> lineBatch = new ArrayList<>(BATCH_SIZE);
            while (iterator.hasNext()) {
                lineBatch.add(iterator.next());

                if(lineBatch.size() >= BATCH_SIZE) {
//                    IO.println("Processando batch...");
                    executeBatch(lineBatch, transactionConsumer);
                    lineBatch.clear();
                }
            }

            if(!lineBatch.isEmpty()) {
                IO.println("Processando batch final...");
                executeBatch(lineBatch, transactionConsumer);
            }
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void readAsBatchService(Consumer<List<Transaction>> transactionConsumer) {
        try(ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor();
            Stream<String> lines = Files.lines(arquivo.toPath()).skip(1);) {
            var iterator = lines.iterator();
            List<String> lineBatch = new ArrayList<>(BATCH_SIZE);
            while (iterator.hasNext()) {
                lineBatch.add(iterator.next());

                if(lineBatch.size() >= BATCH_SIZE) {
                    IO.println("Processando batch...");
                    List<String> copy = List.copyOf(lineBatch);
                    executorService.execute(() -> executeBatch(copy, transactionConsumer));
                    lineBatch.clear();
                }
            }

            if(!lineBatch.isEmpty()) {
                IO.println("Processando batch final...");
                List<String> copy = List.copyOf(lineBatch);
                executorService.execute(() -> executeBatch(copy, transactionConsumer));
            }
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void executeBatch(List<String> lineBatch, Consumer<List<Transaction>> transactionConsumer) {
        List<Transaction> transactions = lineBatch
                .stream()
                .map(Transaction::parse)
                .filter(r -> r.isSucesso())
                .map(r -> r.getResultado())
                .collect(Collectors.toList());

        transactionConsumer.accept(transactions);
    }

    public void readBatchThread(int linhas, Consumer<List<Transaction>> transactionConsumer) {

        try(ExecutorService es = Executors.newFixedThreadPool(4);) {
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
        } catch (IOException e) {
            throw new RuntimeException(e);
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
