package venda_ingresso.ui;

import java.time.LocalDateTime;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import static javax.swing.WindowConstants.DISPOSE_ON_CLOSE;
import venda_ingresso.entities.Ingresso;
import venda_ingresso.enums.SetorEnum;
import venda_ingresso.exceptions.QuantidadeInvalidaException;
import venda_ingresso.exceptions.SetorEsgotadoException;
import venda_ingresso.services.GerenciadorArquivo;
import venda_ingresso.services.GerenciadorIngresso;

public class JanelaCadastroIngresso extends JDialog {

    private JPanel painelFundo;
    private JButton btnSalvar;
    private JButton btnVoltarTelaInicial;
    private JLabel lblNome;
    private JLabel lblQtde;
    private JTextField txtNome;
    private JTextField txtQtde;

    // R12 - combo gerada a partir do enum: se adicionar setor no enum, aparece aqui
    private JComboBox<String> cbxSetores;
    private JComboBox<String> cbxTipoTorcedor;

    // R10 - o gerenciador vem de fora (TelaInicial), nao e criado aqui
    // isso garante que a lista de ingressos e compartilhada entre as janelas
    private GerenciadorIngresso gerenciador;

    // referencia a tela que abriu esta janela, para poder voltar
    private TelaInicial telaInicial;

    public JanelaCadastroIngresso(TelaInicial telaInicial, GerenciadorIngresso gerenciador) {
        super(telaInicial, true); // modal = bloqueia a tela anterior
        this.telaInicial = telaInicial;
        this.gerenciador = gerenciador;
        criarComponentes();
    }

    private void limpar() {
        txtNome.setText("");
        txtQtde.setText("");
    }

    private void criarComponentes() {
        lblNome = new JLabel("nome:");
        lblQtde = new JLabel("quantidade:");
        txtNome = new JTextField(15);
        txtQtde = new JTextField(5);

        // R12 - popula o combo com os nomes do enum, nao strings avulsas
        String[] nomesSetores = new String[SetorEnum.values().length];
        for (int i = 0; i < SetorEnum.values().length; i++) {
            nomesSetores[i] = SetorEnum.values()[i].getNomeExibicao();
        }
        cbxSetores = new JComboBox<>(nomesSetores);

        // R11 - BUG CORRIGIDO: os listeners eram adicionados DENTRO de comprarIngresso()
        // isso causava um novo listener a cada clique no botao salvar (memory leak)
        // agora o listener e registrado UMA unica vez, aqui na criacao dos componentes
        cbxSetores.addItemListener((e) -> {
            // apenas observa a mudanca; o valor sera lido no momento da compra
        });

        cbxTipoTorcedor = new JComboBox<>(new String[]{"inteira", "meia"});
        cbxTipoTorcedor.addItemListener((e) -> {
            // mesmo padrao: listener registrado uma vez so
        });

        btnSalvar = new JButton("salvar");
        btnVoltarTelaInicial = new JButton("voltar para tela inicial");

        btnSalvar.addActionListener((e) -> comprarIngresso());

        btnVoltarTelaInicial.addActionListener((e) -> {
            // R13 - ao clicar em voltar, serializa automaticamente a lista atual
            GerenciadorArquivo.serializar(gerenciador.getIngressos(), TelaInicial.CAMINHO_ARQUIVO);
            dispose();
            // reabre a tela inicial passando o gerenciador atualizado
            new TelaInicial(this, true, gerenciador);
        });

        // R13 - serializa tambem ao fechar a janela pelo X (evento de janela)
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                GerenciadorArquivo.serializar(gerenciador.getIngressos(), TelaInicial.CAMINHO_ARQUIVO);
            }
        });

        painelFundo = new JPanel();
        painelFundo.add(lblNome);
        painelFundo.add(txtNome);
        painelFundo.add(cbxTipoTorcedor);
        painelFundo.add(lblQtde);
        painelFundo.add(txtQtde);
        painelFundo.add(cbxSetores);
        painelFundo.add(btnSalvar);
        painelFundo.add(btnVoltarTelaInicial);

        add(painelFundo);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setTitle("comprar ingresso");
        setLocationRelativeTo(null);
        pack();
        setVisible(true);
    }

    private void comprarIngresso() {
        Ingresso ingresso = new Ingresso();

        ingresso.setNome(txtNome.getText().trim());

        // R07 - try-catch para NumberFormatException ao converter a quantidade
        // se o usuario digitar letras ou deixar vazio, o parseInt lanca a excecao
        try {
            int quantidade = Integer.parseInt(txtQtde.getText().trim());

            // R08 - setQuantidade lanca QuantidadeInvalidaException se <= 0
            // capturamos aqui para mostrar mensagem ao usuario
            ingresso.setQuantidade(quantidade);

        } catch (NumberFormatException e) {
            // R07 - campo vazio ou com texto: informa o usuario sem travar o programa
            JOptionPane.showMessageDialog(null,
                "quantidade invalida! digite apenas numeros inteiros.");
            return; // interrompe a compra, aguarda nova entrada
        } catch (QuantidadeInvalidaException e) {
            // R08 - quantidade negativa ou zero
            JOptionPane.showMessageDialog(null,
                "quantidade invalida! " + e.getMessage());
            return;
        }

        // R12 - pega o setor selecionado e consulta o preco no enum
        // elimina completamente os if-else aninhados do codigo original
        String nomeSetor = cbxSetores.getSelectedItem().toString();
        SetorEnum setor = SetorEnum.buscarPorNome(nomeSetor);

        if (setor == null) {
            JOptionPane.showMessageDialog(null, "setor nao reconhecido.");
            return;
        }

        ingresso.setSetor(setor.getNomeExibicao());

        // consulta o preco base no enum - substitui os 4 niveis de if-else
        double valorIngresso = setor.getValor();

        // aplica desconto de meia se necessario
        String tipoTorcedor = cbxTipoTorcedor.getSelectedItem().toString();
        if (tipoTorcedor.equalsIgnoreCase("meia")) {
            valorIngresso = valorIngresso / 2;
        }

        ingresso.setValor(valorIngresso);
        ingresso.setValorTotal(valorIngresso * ingresso.getQuantidade());
        ingresso.setDataHora(LocalDateTime.now());

        // R09 - comprarIngresso pode lancar SetorEsgotadoException
        // capturamos aqui para informar o usuario sem travar a aplicacao
        try {
            gerenciador.comprarIngresso(ingresso);
            limpar();
            JOptionPane.showMessageDialog(null, "ingresso comprado com sucesso!");

        } catch (SetorEsgotadoException e) {
            // R09 - setor atingiu o limite: mostra mensagem clara ao usuario
            JOptionPane.showMessageDialog(null,
                "ingressos do setor '" + e.getSetor() + "' esgotados!\n" +
                "limite de " + gerenciador.getLimitePorSetor(e.getSetor()) + " ingressos por setor atingido.");
        }
    }
}
