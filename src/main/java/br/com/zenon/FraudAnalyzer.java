package br.com.zenon;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public class FraudAnalyzer {

    private final List<Transaction> lista;

    public FraudAnalyzer(List<Resultado<Transaction>> transactions){
        lista = transactions.stream()
                .filter(r -> r.isSucesso())
                .filter(t -> t.getResultado().isFraud())
                .map(r -> r.getResultado()).toList();
    }

    public void quantidadeFraudes(){
        int total = lista.stream()
                .toList()
                .size();
        IO.println("1. Total de Fraudes: " + total);
    }

    public void maioresValoresFraudes(){
        var r = lista.stream()
                .sorted((t1, t2) -> t2.amount().compareTo(t1.amount()))
                .limit(3)
                .toList();


        IO.println("2. Top 3 Fraudes de Maior Valor:");
        r.stream().forEach(t -> System.out.println(t.amount().setScale(2).toPlainString()));
    }

//    public void clientesSuspeitosQuantidade(){
//        var suspeitos = lista.stream()
//                .collect(Collectors.groupingBy(t -> t.origin().name(), Collectors.counting()))
//                .entrySet().stream()
//                .sorted((e1, e2) -> Long.compare(e2.getValue(), e1.getValue()))
//                .limit(5)
//                .toList();
//        IO.println("3. Clientes Suspeitos (Quantidade):");
//        suspeitos.forEach(System.out::println);
//    }

    public void clientesSuspeitos(){
        var suspeitos = lista.stream()
                .sorted((o1, o2) ->  o2.amount().compareTo(o1.amount()))
                .limit(5)
                .map(c -> c.origin().name())
                .distinct()
                .toList();
        IO.println("3. Clientes Suspeitos:");
        suspeitos.forEach(System.out::println);
    }

    public void prejuizoTotal(){
        var prejuizo = lista.stream()
                .map(t -> t.amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        IO.println("4. Prejuízo Total: " + prejuizo);
    }
    public void prejuizoPorTipo(){
        var tipos = lista.stream()
                .collect(Collectors.groupingBy(Transaction::type, Collectors.counting()));
        IO.println("5. Prejuízo por Tipo:");
        tipos.forEach((tipo, valor) -> System.out.println(" - " + tipo + ": " + valor));
    }
}
