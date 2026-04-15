package br.com.zenon;

import java.util.List;

public class FraudAnalyzerMain {

    static final String RAIZ = "/home/administrador/kdi/git/github/unipds";

    static void main() {

        List<Resultado<Transaction>> lista = new TransactionIngestor(RAIZ + "/modulo1-projeto-zenon-bank/data/PS_20174392719_1491204439457_log.csv").ler(100_000);
        fraudAnalyzer(lista);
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
