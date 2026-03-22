package venda_ingresso.services;

import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import venda_ingresso.entities.Ingresso;

// R02, R03, R04, R05, R06 - classe responsavel apenas por persistencia de dados
// nao conhece nada de Swing, so lida com arquivos
public class GerenciadorArquivo {

    // R02 - serializa a lista de ingressos em arquivo binario .ser
    // usa ObjectOutputStream que exige que a classe seja Serializable (R01)
    public static void serializar(ArrayList<Ingresso> ingressos, String caminho) {
        // R05 - toda operacao de arquivo deve ter try-catch para IOException
        try {
            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(caminho));
            oos.writeObject(ingressos);
            oos.close();
            System.out.println("[ok] ingressos serializados em: " + caminho);
        } catch (IOException e) {
            // informa o erro mas nao deixa o programa travar
            System.out.println("[erro] falha ao serializar: " + e.getMessage());
        } finally {
            // R06 - finally executa SEMPRE, com ou sem erro
            // ideal para logs de operacao e para fechar recursos (aqui o log basta)
            System.out.println("[log] operacao de serializacao concluida.");
        }
    }

    // R03 - desserializa a lista de ingressos de um arquivo .ser existente
    // retorna lista vazia se o arquivo nao existir ou ocorrer qualquer erro
    @SuppressWarnings("unchecked") // cast de Object para ArrayList<Ingresso> e seguro aqui
    public static ArrayList<Ingresso> desserializar(String caminho) {
        ArrayList<Ingresso> lista = new ArrayList<>();

        // R05 - ClassNotFoundException ocorre se a classe Ingresso mudou de pacote
        // IOException ocorre se o arquivo nao existe ou esta corrompido
        try {
            ObjectInputStream ois = new ObjectInputStream(new FileInputStream(caminho));
            lista = (ArrayList<Ingresso>) ois.readObject();
            ois.close();
            System.out.println("[ok] " + lista.size() + " ingresso(s) carregado(s) de: " + caminho);
        } catch (java.io.FileNotFoundException e) {
            // R14 - arquivo nao existe ainda: comportamento esperado na primeira execucao
            // nao e um erro real, apenas inicializa com lista vazia silenciosamente
            System.out.println("[info] arquivo nao encontrado, iniciando com lista vazia.");
        } catch (ClassNotFoundException e) {
            System.out.println("[erro] classe incompativel ao desserializar: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("[erro] falha ao desserializar: " + e.getMessage());
        } finally {
            // R06 - log de conclusao independente do resultado
            System.out.println("[log] operacao de desserializacao concluida.");
        }

        return lista; // retorna o que conseguiu carregar (ou lista vazia)
    }

    // R04 - exporta um relatorio legivel em .txt usando BufferedWriter
    // BufferedWriter e mais eficiente que FileWriter direto (usa buffer em memoria)
    public static void exportarTxt(ArrayList<Ingresso> ingressos, String caminho) {
        try {
            // true no FileWriter = modo append; false = sobrescreve o arquivo
            BufferedWriter bw = new BufferedWriter(new FileWriter(caminho, false));

            bw.write("========================================");
            bw.newLine();
            bw.write("   relatorio de ingressos vendidos");
            bw.newLine();
            bw.write("========================================");
            bw.newLine();
            bw.write("total de ingressos: " + ingressos.size());
            bw.newLine();
            bw.write("----------------------------------------");
            bw.newLine();

            for (Ingresso i : ingressos) {
                bw.write("codigo : " + i.getCodigo());
                bw.newLine();
                bw.write("nome   : " + i.getNome());
                bw.newLine();
                bw.write("setor  : " + i.getSetor());
                bw.newLine();
                bw.write("qtd    : " + i.getQuantidade());
                bw.newLine();
                bw.write("valor  : R$ " + String.format("%.2f", i.getValor()));
                bw.newLine();
                bw.write("total  : R$ " + String.format("%.2f", i.getValorTotal()));
                bw.newLine();
                bw.write("data   : " + i.getDataHora());
                bw.newLine();
                bw.write("----------------------------------------");
                bw.newLine();
            }

            bw.close(); // fecha o buffer e grava tudo no disco
            System.out.println("[ok] relatorio exportado em: " + caminho);

        } catch (IOException e) {
            System.out.println("[erro] falha ao exportar txt: " + e.getMessage());
        } finally {
            // R06 - bloco finally garante o log mesmo se houver excecao
            System.out.println("[log] operacao de exportacao txt concluida.");
        }
    }
}
