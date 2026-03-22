package venda_ingresso.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import venda_ingresso.entities.Ingresso;
import venda_ingresso.enums.SetorEnum;
import venda_ingresso.exceptions.SetorEsgotadoException;

// classe de servico: gerencia a lista de ingressos e as regras de negocio
// nao tem nenhuma dependencia de Swing - pode ser usada em qualquer contexto
public class GerenciadorIngresso {

    // o contador de codigos nao pode ser static: se fosse, todas as instancias
    // compartilhariam o mesmo numero, o que causaria codigos errados
    private int prox = 0;

    private ArrayList<Ingresso> ingressos;

    // mapa que conta quantos ingressos foram vendidos em cada setor
    // chave = nome do setor (ex: "Amarelo"), valor = quantidade vendida
    private Map<String, Integer> contagemPorSetor;

    public GerenciadorIngresso() {
        ingressos = new ArrayList<>();
        contagemPorSetor = new HashMap<>();
    }

    // M03 - synchronized garante que so uma thread executa esse metodo por vez
    // sem isso, duas threads poderiam ler o mesmo valor de 'prox' ao mesmo tempo
    // e gerar dois ingressos com o mesmo codigo (race condition)
    // E03 - o limite agora vem do enum, nao de um numero fixo aqui
    public synchronized boolean comprarIngresso(Ingresso ingresso) {
        if (ingresso == null) {
            return false;
        }

        // busca o enum pelo nome do setor para pegar o limite correto
        SetorEnum setorEnum = SetorEnum.buscarPorNome(ingresso.getSetor());

        if (setorEnum == null) {
            return false; // setor invalido
        }

        int vendidosNoSetor = contagemPorSetor.getOrDefault(ingresso.getSetor(), 0);

        // E03 - limite vem do enum: cada setor tem sua propria capacidade
        if (vendidosNoSetor >= setorEnum.getLimiteIngressos()) {
            throw new SetorEsgotadoException(ingresso.getSetor());
        }

        ingresso.setCodigo(++prox);

        // M04 - registra o nome da thread que esta processando essa compra
        // Thread.currentThread() retorna a thread que esta executando esse codigo agora
        ingresso.setThreadOrigem(Thread.currentThread().getName());

        contagemPorSetor.put(ingresso.getSetor(), vendidosNoSetor + 1);
        ingressos.add(ingresso);
        return true;
    }

    // M03 - synchronized tambem nos metodos de leitura para evitar leitura
    // de dados inconsistentes enquanto outra thread ainda esta escrevendo
    public synchronized ArrayList<Ingresso> getIngressos() {
        return ingressos;
    }

    // M03 - setIngressos tambem sincronizado pois altera lista e contagem
    public synchronized void setIngressos(ArrayList<Ingresso> ingressos) {
        this.ingressos = ingressos;
        contagemPorSetor.clear();
        for (Ingresso i : ingressos) {
            String setor = i.getSetor();
            contagemPorSetor.put(setor, contagemPorSetor.getOrDefault(setor, 0) + 1);
        }
        // continua a contagem de codigos de onde parou antes de fechar o programa
        prox = ingressos.stream().mapToInt(Ingresso::getCodigo).max().orElse(0);
    }

    // nao precisa de synchronized: retorna constante do enum, nao altera estado
    public int getLimitePorSetor(String nomeSetor) {
        SetorEnum s = SetorEnum.buscarPorNome(nomeSetor);
        return s != null ? s.getLimiteIngressos() : 0;
    }
}
