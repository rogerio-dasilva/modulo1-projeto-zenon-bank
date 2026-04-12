package br.com.zenon;

public class Resultado<T> {

    private final T resultado;
    private final Throwable exception;

    public Resultado(T resultado, Throwable exception) {
        this.resultado = resultado;
        this.exception = exception;
    }

    public static <T> Resultado<T> sucesso(T resultado) {
        return new Resultado<>(resultado, null);
    }

    public static <T> Resultado<T> falha(Throwable exception) {
        return new Resultado<>(null, exception);
    }

    public boolean isSucesso() {
        return exception == null;
    }

    public T getResultado() {
        return resultado;
    }

    public Throwable getException() {
        return exception;
    }

    @Override
    public String toString() {
        return  isSucesso() ? "Resultado: " + resultado : "Erro: " + exception.getMessage();
    }
}
