package br.com.zenon;

import java.math.BigDecimal;

public class Main {

    static void main() {
        var t1 = new Transaction(
                1,
                Type.PAYMENT,
                new java.math.BigDecimal("9839.64"),
                new Customer("C1231006815", new BigDecimal("170136.0"), new BigDecimal("160296.36")),
                new Customer("M1979787155", new BigDecimal("0.00"), new BigDecimal("0.00")),
                0,
                0
        );
        var t2 = new Transaction(
                743,
                Type.CASH_OUT,
                new java.math.BigDecimal("850002.52"),
                new Customer("C1280323807", new BigDecimal("850002.52"), new BigDecimal("0.0")),
                new Customer("C873221189", new BigDecimal("6510099.11"), new BigDecimal("7360101.63")),
                1,
                0
        );
        IO.println(t1);
        IO.println(t2);
    }
}
