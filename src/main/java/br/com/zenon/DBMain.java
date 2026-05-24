package br.com.zenon;

import java.util.List;

public class DBMain {

    static final String RAIZ = "/home/administrador/kdi/git/github/unipds";
    static TransactionSQLRepository sqlRepository = new TransactionSQLRepository();

    static void main() {
        List<Transaction> lista = new TransactionIngestor(RAIZ + "/modulo1-projeto-zenon-bank/data/PS_20174392719_1491204439457_log.csv")
                .ler(10_000)
                .stream()
                .map(t -> t.getResultado())
                .toList();

        incluir(lista);
        buscar("C1231006815");
        buscar("C12345");
    }

    private static void buscar(String nome) {
        var resp = sqlRepository.getTransactionFirstPorNomeOrigem(nome);
        resp.ifPresentOrElse(
                t -> IO.println("Encontrou: " + t),
                () -> IO.println("Não encontrou")
        );
    }

    private static void incluir(List<Transaction> lista) {
        long inicio = System.nanoTime();
        boolean all = true;
        if (all) {
            sqlRepository.saveAll(lista);
        } else {
            lista.stream().forEach(sqlRepository::save);
        }

        IO.println(String.format("SAVE. Tempo gasto: %f segundos", (System.nanoTime() - inicio) / 1_000_000_000D));
    }
}
