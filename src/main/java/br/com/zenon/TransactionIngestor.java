package br.com.zenon;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class TransactionIngestor {

    private final File arquivo;

    public TransactionIngestor(String nomeArquivo) {
        arquivo = new File(nomeArquivo);
    }

    public List<Resultado<Transaction>> ler(int linhas){
        try {
            Stream<String> linhasArquivo = Files.readAllLines(arquivo.toPath()).stream().skip(1);
            if(linhas > 0){
                linhasArquivo = linhasArquivo.limit(linhas);
            }
            return linhasArquivo.map((linha) -> Transaction.parse(linha))
                    .filter(r -> r.isSucesso())
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
