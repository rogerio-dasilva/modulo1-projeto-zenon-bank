package br.com.zenon;

import java.util.*;
import java.util.stream.Gatherers;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class FraudAnalyzerMain {

    static final String RAIZ = "/home/administrador/kdi/git/github/unipds";

    static void main() {

        List<String> list = List.of("a", "b", "c", "d", "e", "f");

//        list.stream()
//                .gather(Gatherers.windowFixed(3)) // Splits into chunks of 3
//                .forEach(System.out::println);

//        Stream<List<String>> s = chunk(list.stream(), 3);
//        s.forEach(System.out::println);

//        List<Resultado<Transaction>> lista = new TransactionIngestor(RAIZ + "/modulo1-projeto-zenon-bank/data/PS_20174392719_1491204439457_log.csv").ler(100_000);
//        fraudAnalyzer(lista);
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

    static <T> Stream<List<T>> chunk(Stream<T> stream, int size) {
        Iterator<T> iterator = stream.iterator();
        Iterator<List<T>> listIterator = new Iterator<>() {

            public boolean hasNext() {
                IO.println("next");
                return iterator.hasNext();
            }

            public List<T> next() {
                List<T> result = new ArrayList<>(size);
                for (int i = 0; i < size && iterator.hasNext(); i++) {
                    result.add(iterator.next());
                }
                return result;
            }
        };
        return StreamSupport.stream(Spliterators.spliteratorUnknownSize(listIterator, Spliterator.ORDERED), false);
    }


    static class Item {
        final String valor;

        public Item(String valor) {
            this.valor = valor;
        }

        @Override
        public String toString() {
            return super.toString();
        }
    }
}

