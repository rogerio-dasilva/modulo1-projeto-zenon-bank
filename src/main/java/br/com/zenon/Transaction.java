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

    public static Resultado<Transaction> parse(String linha) {
        String[] campos = linha.split(",");

        try {
            return Resultado.sucesso(new Transaction(
                    parseStep(campos[0]),
                    Type.valueOf(campos[1].toUpperCase()),
                    parseValor("amount",campos[2]),
                    new TransactionCustomer(parseNome(campos[3]), parseValor("oldBalance", campos[4]), parseValor("newBalance", campos[5])),
                    new TransactionCustomer(parseNome(campos[6]), parseValor("oldBalance", campos[7]), parseValor("newBalance", campos[8])),
                    Integer.parseInt(campos[9]) == 0 ? false : true,
                    Integer.parseInt(campos[10]) == 0 ? false : true
            ));
        } catch (Exception e) {
            System.err.println("ERROR: " +linha + " | " + e);
            return Resultado.falha(e);
        }
    }

    private static int parseStep(String campo) {
        int r = Integer.parseInt(campo);
        if(r < 1){
            throw new IllegalArgumentException("step should be positive: " + campo);
        }
        return r;
    }
    private static String parseNome(String campo) {

        if(campo == null || campo.trim().isEmpty()){
            throw new IllegalArgumentException("name should not be empty");
        }
        return campo;
    }
    private static BigDecimal parseValor(String nome, String campo) {
        BigDecimal r = new BigDecimal(campo);
        if(r.compareTo(BigDecimal.ZERO) < 0){
            throw new IllegalArgumentException(nome + " should be positive: " + campo);
        }
        return r;
    }

}
