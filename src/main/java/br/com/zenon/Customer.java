package br.com.zenon;

import java.math.BigDecimal;

public record Customer(String name,
                       BigDecimal oldbalance,
                       BigDecimal newbalance) {
}
