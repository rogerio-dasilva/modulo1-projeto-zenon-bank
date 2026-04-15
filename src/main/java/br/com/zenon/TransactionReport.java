package br.com.zenon;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class TransactionReport {

    private final File arquivo;

    public TransactionReport(String nomeArquivo) {
        arquivo = new File(nomeArquivo);
    }

    public void relatorio(int linhas){
        try {
            long contador = preparar(linhas).count();
            IO.println("Total de linhas: " + contador);

            long fraudes = preparar(linhas).map((linha) -> Transaction.parse(linha))
                    .filter(r -> r.getResultado().isFraud())
                    .count();
            IO.println("Total de fraudes: " +  fraudes);

            BigDecimal total = preparar(linhas).map((linha) -> Transaction.parse(linha))
                    .filter(r -> r.isSucesso())
                    .collect(Collectors.reducing(BigDecimal.ZERO, r -> r.getResultado().amount(), BigDecimal::add));
            IO.println("Valor total transacionado: " +  total);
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
