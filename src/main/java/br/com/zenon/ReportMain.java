package br.com.zenon;

import java.util.Locale;

public class ReportMain {

    static final String RAIZ = "/home/administrador/kdi/git/github/unipds";

    static void main(String[] args) throws Exception {
        String a1 = "pt";
        String a2 = "BR";
        if (args.length == 2) {
            a1 = args[0];
            a2 = args[1];
        }
        Locale locale = new Locale(a1, a2);
        TransactionReport report = new TransactionReport(RAIZ + "/modulo1-projeto-zenon-bank/data/PS_20174392719_1491204439457_log.csv", locale);
        report.relatorio(0);
    }
}
