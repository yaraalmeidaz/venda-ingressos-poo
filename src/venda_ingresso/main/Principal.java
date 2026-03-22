package venda_ingresso.main;

import java.util.ArrayList;
import venda_ingresso.entities.Ingresso;
import venda_ingresso.enums.SetorEnum;
import venda_ingresso.services.CompradorRunnable;
import venda_ingresso.services.GerenciadorArquivo;
import venda_ingresso.services.GerenciadorIngresso;

// M05 - Principal agora demonstra o uso de threads para compras simultaneas
// a ideia e simular varios compradores tentando comprar ao mesmo tempo
// sem a UI grafica, so via console, para mostrar a concorrencia claramente
public class Principal {

    // caminho do arquivo de serializacao - igual ao usado na UI
    private static final String CAMINHO_ARQUIVO = "ingressos.ser";

    public static void main(String[] args) {

        // cria o gerenciador compartilhado - todas as threads vao usar esse mesmo objeto
        GerenciadorIngresso gerenciador = new GerenciadorIngresso();

        // carrega ingressos salvos de execucoes anteriores, se existirem
        ArrayList<Ingresso> salvos = GerenciadorArquivo.desserializar(CAMINHO_ARQUIVO);
        if (!salvos.isEmpty()) {
            gerenciador.setIngressos(salvos);
            System.out.println("[main] " + salvos.size() + " ingresso(s) carregado(s) do arquivo.");
        }

        // -----------------------------------------------------------------------
        // M06 - thread daemon de salvamento automatico
        // daemon = thread de servico que roda em background enquanto o programa existe
        // a JVM encerra threads daemon automaticamente quando nao ha mais threads normais
        // aqui ela serializa os ingressos a cada 500ms para nao perder dados
        // -----------------------------------------------------------------------
        Thread threadSalvamento = new Thread(() -> {
            System.out.println("[daemon] thread de salvamento iniciada");
            // fica em loop ate ser interrompida
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Thread.sleep(500); // aguarda 500ms antes de cada salvamento
                    GerenciadorArquivo.serializar(gerenciador.getIngressos(), CAMINHO_ARQUIVO);
                    System.out.println("[daemon] salvamento automatico realizado");
                } catch (InterruptedException e) {
                    // interrupt() durante o sleep: restaura o flag e sai do loop
                    Thread.currentThread().interrupt();
                    System.out.println("[daemon] thread de salvamento encerrada");
                }
            }
        }, "thread-daemon-salvamento");

        // M06 - marcar como daemon ANTES de start()
        // se esquecer de marcar, a JVM vai esperar essa thread terminar para encerrar
        threadSalvamento.setDaemon(true);
        threadSalvamento.start();

        // -----------------------------------------------------------------------
        // M05 - criando 4 threads de compradores com new Thread(Runnable, "nome")
        // cada uma representa uma pessoa tentando comprar ao mesmo tempo
        // o nome da thread aparece nos logs e tambem e salvo no campo threadOrigem do ingresso
        // -----------------------------------------------------------------------
        Thread t1 = new Thread(
            new CompradorRunnable("ana silva",   SetorEnum.AMARELO, 2, gerenciador),
            "thread-ana"
        );
        Thread t2 = new Thread(
            new CompradorRunnable("carlos souza", SetorEnum.VERDE,   1, gerenciador),
            "thread-carlos"
        );
        Thread t3 = new Thread(
            new CompradorRunnable("beatriz lima", SetorEnum.AZUL,    3, gerenciador),
            "thread-beatriz"
        );
        Thread t4 = new Thread(
            new CompradorRunnable("diego reis",   SetorEnum.BRANCO,  1, gerenciador),
            "thread-diego"
        );
        // quinta thread: testa o mesmo setor que a t1 para ver a concorrencia no amarelo
        Thread t5 = new Thread(
            new CompradorRunnable("elisa rocha",  SetorEnum.AMARELO, 1, gerenciador),
            "thread-elisa"
        );

        System.out.println("[main] iniciando todas as threads de compra...");

        // M05 - start() inicia a execucao da thread em paralelo
        // depois do start, as cinco threads passam a rodar ao mesmo tempo
        t1.start();
        t2.start();
        t3.start();
        t4.start();
        t5.start();

        // M05 - join() faz a thread main ESPERAR cada thread terminar
        // sem o join, o codigo abaixo rodaria antes das threads terminarem
        // e o relatorio final sairia vazio ou incompleto
        try {
            t1.join();
            t2.join();
            t3.join();
            t4.join();
            t5.join();
        } catch (InterruptedException e) {
            // se a thread main for interrompida enquanto espera, restaura o flag
            Thread.currentThread().interrupt();
            System.out.println("[main] espera pelas threads foi interrompida");
        }

        System.out.println("[main] todas as threads de compra finalizaram.");

        // M06 - encerra a thread daemon apos todas as compras terminarem
        // interrupt() acorda o sleep dela e faz o loop parar
        threadSalvamento.interrupt();

        // faz um ultimo salvamento garantido apos todas as compras
        GerenciadorArquivo.serializar(gerenciador.getIngressos(), CAMINHO_ARQUIVO);

        // -----------------------------------------------------------------------
        // relatorio final no console
        // -----------------------------------------------------------------------
        System.out.println("\n========== relatorio final ==========");
        ArrayList<Ingresso> lista = gerenciador.getIngressos();
        System.out.println("total de ingressos vendidos: " + lista.size());
        System.out.println("-------------------------------------");

        for (Ingresso i : lista) {
            // M07 - imprime o campo threadOrigem de cada ingresso desserializado
            // quando os dados sao lidos do arquivo, threadOrigem aparece como null
            // porque o campo e transient - a serializacao nao inclui campos transient
            // campos transient existem apenas em memoria durante a execucao do programa
            System.out.println("ingresso #" + i.getCodigo() +
                               " | " + i.getNome() +
                               " | setor: " + i.getSetor() +
                               " | total: R$ " + String.format("%.2f", i.getValorTotal()) +
                               " | thread: " + i.getThreadOrigem()); // null se veio do arquivo
        }

        System.out.println("=====================================");
        System.out.println("[main] programa encerrado.");
    }
}

