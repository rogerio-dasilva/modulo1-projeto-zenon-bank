package br.com.zenon;

import java.math.BigDecimal;
import java.util.List;

public class Main {

    static final String RAIZ = "/home/administrador/kdi/git/github/unipds";

    static void main() {

        List<Resultado<Transaction>> listaRuim = new TransactionIngestor(RAIZ + "/modulo1-projeto-zenon-bank/data/paysim_with_bad_data.csv").ler(100);
        List<Resultado<Transaction>> lista = new TransactionIngestor(RAIZ + "/modulo1-projeto-zenon-bank/data/PS_20174392719_1491204439457_log.csv").ler(10);

        IO.println(listaRuim.size());
        listaRuim.forEach(r -> System.out.println(r.getResultado()));
    }
}
