package venda_ingresso.services;

import java.time.LocalDateTime;
import venda_ingresso.entities.Ingresso;
import venda_ingresso.enums.SetorEnum;
import venda_ingresso.exceptions.QuantidadeInvalidaException;
import venda_ingresso.exceptions.SetorEsgotadoException;

// M01 - implements Runnable e a forma certa de criar uma tarefa concorrente em java
// se usasse extends Thread, a classe nao poderia herdar de mais nada (java nao tem heranca multipla)
// com Runnable, so definimos a TAREFA - quem cria e gerencia a thread e o Principal
public class CompradorRunnable implements Runnable {

    // dados necessarios para realizar a compra
    private final String nomeComprador;
    private final SetorEnum setor;
    private final int quantidade;

    // M01 - recebe a instancia compartilhada do gerenciador
    // todas as threads vao usar o mesmo gerenciador, por isso precisa ser synchronized
    private final GerenciadorIngresso gerenciador;

    // M01 - construtor recebe tudo que a thread precisa para executar
    public CompradorRunnable(String nomeComprador, SetorEnum setor, int quantidade,
                              GerenciadorIngresso gerenciador) {
        this.nomeComprador = nomeComprador;
        this.setor = setor;
        this.quantidade = quantidade;
        this.gerenciador = gerenciador;
    }

    // M01 / M02 - run() e o metodo chamado quando thread.start() e executado
    // tudo que estiver aqui roda em paralelo com as outras threads
    @Override
    public void run() {
        System.out.println("[thread " + Thread.currentThread().getName() +
                           "] iniciando compra para: " + nomeComprador);

        try {
            // M02 - simula a latencia de uma requisicao de rede (como uma API de pagamento)
            // sem esse sleep todas as threads terminariam tao rapido que seria dificil
            // enxergar o comportamento concorrente nos logs
            Thread.sleep(50);

        } catch (InterruptedException e) {
            // M02 - quando uma thread e interrompida durante um sleep, java limpa
            // o flag de interrupcao automaticamente. precisamos restaurar esse flag
            // para que o codigo que chamou interrupt() saiba que a thread foi interrompida
            Thread.currentThread().interrupt();
            System.out.println("[thread " + Thread.currentThread().getName() +
                               "] interrompida durante sleep, cancelando compra de " + nomeComprador);
            return; // sai do run sem completar a compra
        }

        // monta o objeto ingresso com os dados do comprador
        Ingresso ingresso = new Ingresso();
        ingresso.setNome(nomeComprador);
        ingresso.setSetor(setor.getNomeExibicao());

        try {
            ingresso.setQuantidade(quantidade); // pode lancar QuantidadeInvalidaException
        } catch (QuantidadeInvalidaException e) {
            System.out.println("[thread " + Thread.currentThread().getName() +
                               "] quantidade invalida para " + nomeComprador + ": " + e.getMessage());
            return;
        }

        // E02 - valor vem do enum, nao de numero fixo
        ingresso.setValor(setor.getValor());
        ingresso.setValorTotal(setor.getValor() * quantidade);
        ingresso.setDataHora(LocalDateTime.now());

        // tenta registrar a compra no gerenciador (que e synchronized)
        try {
            gerenciador.comprarIngresso(ingresso);
            System.out.println("[thread " + Thread.currentThread().getName() +
                               "] compra realizada: " + nomeComprador +
                               " | setor " + setor.getNomeExibicao() +
                               " | ingresso #" + ingresso.getCodigo());

        } catch (SetorEsgotadoException e) {
            System.out.println("[thread " + Thread.currentThread().getName() +
                               "] setor esgotado para " + nomeComprador + ": " + e.getMessage());
        }
    }
}
