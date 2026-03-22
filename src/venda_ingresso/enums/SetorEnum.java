package venda_ingresso.enums;

// E01 - enum com os quatro setores do estadio
// cada constante guarda tres informacoes: nome de exibicao, preco e limite de ingressos
// a vantagem do enum e que se precisar mudar o limite do setor azul, por exemplo,
// muda so aqui nessa linha, nao precisa cacar o numero 10 espalhado pelo codigo
public enum SetorEnum {

    // E01 - cada setor tem: nome, valor unitario e quantidade maxima disponivel
    AMARELO("Amarelo", 180.00, 10),
    AZUL("Azul", 100.00, 15),
    BRANCO("Branco", 60.00, 20),
    VERDE("Verde", 350.00, 5); // verde e o vip, menos ingressos disponiveis

    private final String nomeExibicao;    // nome que aparece na tela
    private final double valor;           // preco do ingresso inteira
    private final int limiteIngressos;    // E01 - maximo de ingressos vendaveis nesse setor

    // construtor do enum - chamado internamente quando a JVM carrega a classe
    SetorEnum(String nomeExibicao, double valor, int limiteIngressos) {
        this.nomeExibicao = nomeExibicao;
        this.valor = valor;
        this.limiteIngressos = limiteIngressos;
    }

    public String getNomeExibicao() {
        return nomeExibicao;
    }

    // E02 - esse metodo substitui todos os if-else de preco que estavam na UI
    public double getValor() {
        return valor;
    }

    // E03 - usado pelo GerenciadorIngresso para checar disponibilidade por setor
    // sem numero fixo no codigo de servico
    public int getLimiteIngressos() {
        return limiteIngressos;
    }

    // busca o enum pelo nome que vem da combo box
    // retorna null se nao achar - quem chamar precisa verificar isso
    public static SetorEnum buscarPorNome(String nome) {
        for (SetorEnum s : values()) {
            if (s.nomeExibicao.equalsIgnoreCase(nome)) {
                return s;
            }
        }
        return null;
    }
}
