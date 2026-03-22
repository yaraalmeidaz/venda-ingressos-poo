package venda_ingresso.ui;

import java.util.ArrayList;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import venda_ingresso.entities.Ingresso;

// janela grafica de relatorio: exibe os ingressos em uma tabela Swing
public class JanelaGrafica extends JDialog {

    private JPanel painelFundo;
    private JTable tabelaIngressos;
    private JScrollPane scroll;
    private DefaultTableModel modelo;

    public JanelaGrafica(TelaInicial telaInicial, boolean isModal) {
        super(telaInicial, isModal);
        modelo = new DefaultTableModel();
        criarTabela();
        criarComponentes();
    }

    private void criarTabela() {
        tabelaIngressos = new JTable(modelo);
        tabelaIngressos.setSize(700, 800);

        // cabecalhos da tabela - em minusculo conforme padrao do projeto
        modelo.addColumn("codigo");
        modelo.addColumn("nome");
        modelo.addColumn("setor");
        modelo.addColumn("qtd");
        modelo.addColumn("valor");
        modelo.addColumn("total");
        modelo.addColumn("data e hora");

        // ajusta largura preferida das colunas para melhor leitura
        tabelaIngressos.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabelaIngressos.getColumnModel().getColumn(1).setPreferredWidth(100);
        tabelaIngressos.getColumnModel().getColumn(2).setPreferredWidth(60);
        tabelaIngressos.getColumnModel().getColumn(3).setPreferredWidth(30);
        tabelaIngressos.getColumnModel().getColumn(4).setPreferredWidth(60);
        tabelaIngressos.getColumnModel().getColumn(5).setPreferredWidth(60);
        tabelaIngressos.getColumnModel().getColumn(6).setPreferredWidth(120);
    }

    private void criarComponentes() {
        scroll = new JScrollPane(tabelaIngressos);
        painelFundo = new JPanel();
        painelFundo.add(scroll);
        add(painelFundo);

        setTitle("relatorio de ingressos");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setVisible(true);
    }

    // preenche a tabela com os dados da lista de ingressos
    public void imprimirRelatorio(ArrayList<Ingresso> ingressos) {
        modelo.setNumRows(0); // limpa linhas anteriores antes de recarregar

        for (Ingresso i : ingressos) {
            modelo.addRow(new Object[]{
                i.getCodigo(),
                i.getNome(),
                i.getSetor(),
                i.getQuantidade(),
                String.format("R$ %.2f", i.getValor()),
                String.format("R$ %.2f", i.getValorTotal()),
                i.getDataHora()
            });
        }
    }
}
