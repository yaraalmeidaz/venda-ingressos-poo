package venda_ingresso.exceptions;

// R09 - excecao de dominio: lancada quando o limite de ingressos por setor e atingido
// tambem unchecked (extends RuntimeException) - mesma justificativa da QuantidadeInvalidaException
public class SetorEsgotadoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    // guarda o nome do setor que esgotou - util para exibir na mensagem de erro
    private final String setor;

    public SetorEsgotadoException(String setor) {
        super("o setor '" + setor + "' atingiu o limite de ingressos disponiveis.");
        this.setor = setor;
    }

    // permite que quem capturar a excecao saiba qual setor estava esgotado
    public String getSetor() {
        return setor;
    }
}
