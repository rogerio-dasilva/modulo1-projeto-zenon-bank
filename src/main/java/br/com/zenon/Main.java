package br.com.zenon;

import java.util.List;

public class Main {

    static final String RAIZ = "/home/administrador/kdi/git/github/unipds";

    static void main() {

//        List<Resultado<Transaction>> listaRuim = new TransactionIngestor(RAIZ + "/modulo1-projeto-zenon-bank/data/paysim_with_bad_data.csv").ler(100);
        List<Resultado<Transaction>> lista = new TransactionIngestor(RAIZ + "/modulo1-projeto-zenon-bank/data/PS_20174392719_1491204439457_log.csv").ler(50_000);
//        List<Resultado<Transaction>> fraud = new TransactionIngestor(RAIZ + "/modulo1-projeto-zenon-bank/data/paysim_fraud.csv").ler(50_000);

        IO.println(lista.size());

//        lista.forEach(r -> System.out.println(r.getResultado()));
        var fraude = new FraudAnalyzer(lista);
        fraude.quantidadeFraudes();
        fraude.maioresValoresFraudes();
        fraude.clientesSuspeitos();
        fraude.prejuizoTotal();
        fraude.prejuizoPorTipo();
    }
}
