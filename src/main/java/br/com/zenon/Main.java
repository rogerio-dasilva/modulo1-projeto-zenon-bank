package br.com.zenon;

import java.math.BigDecimal;
import java.util.List;

public class Main {

    static final String RAIZ = "/home/administrador/kdi/git/github/unipds";

    static void main() {

        List<Transaction> lista = new TransactionIngestor(RAIZ + "/modulo1-projeto-zenon-bank/data/PS_20174392719_1491204439457_log.csv").ler(10);

        lista.forEach(System.out::println);
    }
}
