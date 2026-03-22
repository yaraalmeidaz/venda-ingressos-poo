package venda_ingresso.ui;

import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import venda_ingresso.entities.Ingresso;
import venda_ingresso.services.GerenciadorArquivo;
import venda_ingresso.services.GerenciadorIngresso;

// camada de UI: so conhece services, nao conhece detalhes de arquivo ou regras de negocio
public class TelaInicial extends JDialog {

    // caminho padrao do arquivo de serializacao - poderia vir de configuracao
    static final String CAMINHO_ARQUIVO = "ingressos.ser";

    private JPanel painelFundo;
    private JButton btnComprar;
    private JButton btnGerarRelatorio;
    private JButton btnExportarTxt;

    // R10 - o gerenciador e criado UMA vez aqui e passado para as janelas filhas
    // isso garante que todas compartilham o mesmo estado (lista de ingressos)
    private GerenciadorIngresso gerenciador;

    // R14 - construtor padrao: tenta carregar ingressos salvos ao iniciar
    public TelaInicial() {
        gerenciador = new GerenciadorIngresso();

        // R14 - tenta desserializar; se o arquivo nao existir, GerenciadorArquivo
        // retorna lista vazia sem lancar erro (tratado internamente)
        ArrayList<Ingresso> ingressosSalvos = GerenciadorArquivo.desserializar(CAMINHO_ARQUIVO);
        if (!ingressosSalvos.isEmpty()) {
            gerenciador.setIngressos(ingressosSalvos);
        }

        criarComponentesTela();
    }

    // construtor chamado ao voltar da janela de cadastro - recebe gerenciador atualizado
    public TelaInicial(JanelaCadastroIngresso cadastro, boolean isModal, GerenciadorIngresso gerenciador) {
        super(cadastro, isModal);
        this.gerenciador = gerenciador; // reusa o mesmo gerenciador, nao cria novo
        criarComponentesTela();
    }

    private void criarComponentesTela() {
        btnComprar = new JButton("comprar ingresso");
        btnGerarRelatorio = new JButton("gerar relatorio");
        btnExportarTxt = new JButton("exportar txt");

        btnComprar.addActionListener((e) -> {
            // R10 - passa o gerenciador compartilhado para a janela de cadastro
            setVisible(false);
            new JanelaCadastroIngresso(this, gerenciador);
        });

        btnGerarRelatorio.addActionListener((e) -> {
            // R05 (indiretamente) - a lista ja esta na memoria, sem risco de NPE
            // BUG ORIGINAL CORRIGIDO: construtor padrao nao inicializava 'ingressos'
            // causando NullPointerException ao clicar em gerar relatorio
            setVisible(false);
            JanelaGrafica janelaGrafica = new JanelaGrafica(this, true);
            janelaGrafica.imprimirRelatorio(gerenciador.getIngressos());
        });

        btnExportarTxt.addActionListener((e) -> {
            // R04 - exporta o relatorio em arquivo de texto legivel
            GerenciadorArquivo.exportarTxt(gerenciador.getIngressos(), "relatorio_ingressos.txt");
            javax.swing.JOptionPane.showMessageDialog(null,
                "relatorio exportado em relatorio_ingressos.txt");
        });

        painelFundo = new JPanel();
        painelFundo.add(btnComprar);
        painelFundo.add(btnGerarRelatorio);
        painelFundo.add(btnExportarTxt);

        add(painelFundo);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setTitle("sistema de venda de ingressos");
        setLocationRelativeTo(null);
        pack();
        setSize(350, 200);
        setVisible(true);
    }
}
