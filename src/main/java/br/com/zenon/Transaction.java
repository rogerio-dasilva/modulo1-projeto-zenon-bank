package br.com.zenon;

import java.math.BigDecimal;

public record Transaction(
        int step,
        Type type,
        BigDecimal amount,
        TransactionCustomer origin,
        TransactionCustomer recipient,
        boolean isFraud,
        boolean isFlaggedFraud) {

    public static Transaction parse(String line) {
        String[] fields = line.split(",");

        return new Transaction(
                Integer.parseInt(fields[0]),
                Type.valueOf(fields[1].toUpperCase()),
                new BigDecimal(fields[2]),
                new TransactionCustomer(fields[3], new BigDecimal(fields[4]), new BigDecimal(fields[5])),
                new TransactionCustomer(fields[6], new BigDecimal(fields[7]), new BigDecimal(fields[8])),
                Integer.parseInt(fields[9]) == 0 ? false : true,
                Integer.parseInt(fields[10]) == 0 ? false : true
        );
    }
}
