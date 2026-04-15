package br.com.zenon;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class TransactionReport {

    private ResourceBundle resource;
    private Locale locale;
    private final File arquivo;

    public TransactionReport(String nomeArquivo, Locale locale) throws IOException {
        arquivo = new File(nomeArquivo);
        this.locale = locale;
        resource = ResourceBundle.getBundle("report", locale);
    }

    public void relatorio(int linhas){
        try {
            long contador = preparar(linhas).count();
            NumberFormat formatter = NumberFormat.getInstance(locale);
            NumberFormat currencyF = NumberFormat.getCurrencyInstance(locale);
            IO.println(resource.getString("LINHAS") + ": " + formatter.format(contador));

            long fraudes = preparar(linhas).map((linha) -> Transaction.parse(linha))
                    .filter(r -> r.getResultado().isFraud())
                    .count();
            IO.println(resource.getString("FRAUDES") + ": " +  formatter.format(fraudes));

            BigDecimal total = preparar(linhas).map((linha) -> Transaction.parse(linha))
                    .filter(r -> r.isSucesso())
                    .collect(Collectors.reducing(BigDecimal.ZERO, r -> r.getResultado().amount(), BigDecimal::add));
            IO.println(resource.getString("TOTAL") + ": "  + currencyF.format(total));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Stream<String> preparar(int linhas) throws IOException {
        Stream<String> linhasArquivo = Files.lines(arquivo.toPath()).skip(1);
        if(linhas > 0){
            linhasArquivo = linhasArquivo.limit(linhas);
        }
        return linhasArquivo;
    }
}
