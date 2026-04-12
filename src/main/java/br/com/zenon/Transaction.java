package br.com.zenon;

import java.math.BigDecimal;

public record Transaction(
        int step,
        Type type,
        BigDecimal amount,
        Customer orig,
        Customer dest,
        int isFraud,
        int isFlaggedFraud) {

}
