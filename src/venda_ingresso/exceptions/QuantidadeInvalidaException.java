package venda_ingresso.exceptions;

// R08 - excecao de dominio: estende RuntimeException (unchecked)
// unchecked = compilador nao obriga try-catch, mas podemos capturar quando quisermos
// representa a regra de negocio: quantidade de ingressos nao pode ser zero ou negativa
public class QuantidadeInvalidaException extends RuntimeException {

    // sempre declare serialVersionUID em classes que podem ser serializadas
    private static final long serialVersionUID = 1L;

    public QuantidadeInvalidaException(String mensagem) {
        // repassa a mensagem para a superclasse - acessivel via getMessage()
        super(mensagem);
    }
}
