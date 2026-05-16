package view;

import dao.ProdutoDAO;
import model.Produto;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ListaProdutosView extends JFrame {

    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private ProdutoDAO produtoDAO;

    // Filtros
    private JTextField txtFiltroTipo, txtFiltroValor;
    private JComboBox<String> cbFiltroValor;
    private JButton btnFiltrarTipo, btnFiltrarValor, btnLimparFiltro;

    // Ações
    private JButton btnNovo, btnEditar, btnExcluir, btnSaida;

    public ListaProdutosView() {
        produtoDAO = new ProdutoDAO();
        inicializar();
        atualizarTabela();
    }

    private void inicializar() {
        setTitle("Sistema de Controle de Estoque");
        setSize(860, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // === Painel de filtros ===
        JPanel painelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        painelFiltros.setBorder(BorderFactory.createTitledBorder("Filtros"));

        painelFiltros.add(new JLabel("Tipo:"));
        txtFiltroTipo = new JTextField(10);
        painelFiltros.add(txtFiltroTipo);
        btnFiltrarTipo = new JButton("Filtrar Tipo");
        painelFiltros.add(btnFiltrarTipo);

        painelFiltros.add(Box.createHorizontalStrut(20));

        painelFiltros.add(new JLabel("Valor R$:"));
        txtFiltroValor = new JTextField(7);
        painelFiltros.add(txtFiltroValor);
        cbFiltroValor = new JComboBox<>(new String[]{"Acima de", "Abaixo de"});
        painelFiltros.add(cbFiltroValor);
        btnFiltrarValor = new JButton("Filtrar Valor");
        painelFiltros.add(btnFiltrarValor);

        painelFiltros.add(Box.createHorizontalStrut(10));

        btnLimparFiltro = new JButton("Limpar Filtro");
        btnLimparFiltro.setBackground(new Color(149, 165, 166));
        btnLimparFiltro.setForeground(Color.WHITE);
        btnLimparFiltro.setFocusPainted(false);
        painelFiltros.add(btnLimparFiltro);

        // === Tabela ===
        String[] colunas = {"ID", "Nome", "Tipo", "Valor (R$)", "Quantidade"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tabela = new JTable(modeloTabela);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.setRowHeight(24);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(220);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(130);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(90);

        JScrollPane scroll = new JScrollPane(tabela);

        // === Painel de botões ===
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));

        btnNovo = criarBotao("+ Novo Produto", new Color(46, 204, 113));
        btnEditar = criarBotao("✎ Editar", new Color(52, 152, 219));
        btnExcluir = criarBotao("✕ Excluir", new Color(231, 76, 60));
        btnSaida = criarBotao("↓ Saída de Estoque", new Color(243, 156, 18));

        painelBotoes.add(btnNovo);
        painelBotoes.add(btnEditar);
        painelBotoes.add(btnExcluir);
        painelBotoes.add(btnSaida);

        // === Layout principal ===
        setLayout(new BorderLayout(5, 5));
        add(painelFiltros, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(painelBotoes, BorderLayout.SOUTH);

        // === Listeners ===
        btnNovo.addActionListener(e -> new CadastroProdutoView(this).setVisible(true));

        btnEditar.addActionListener(e -> {
            Produto p = getProdutoSelecionado();
            if (p != null) {
                new CadastroProdutoView(this, p).setVisible(true);
            }
        });

        btnExcluir.addActionListener(e -> {
            Produto p = getProdutoSelecionado();
            if (p != null) {
                int confirm = JOptionPane.showConfirmDialog(this,
                    "Deseja realmente excluir o produto:\n\"" + p.getNome() + "\"?",
                    "Confirmar Exclusão", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (produtoDAO.excluir(p.getId())) {
                        JOptionPane.showMessageDialog(this, "Produto excluído com sucesso.");
                        atualizarTabela();
                    } else {
                        JOptionPane.showMessageDialog(this, "Erro ao excluir.", "Erro", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        btnSaida.addActionListener(e -> new SaidaProdutoView(this).setVisible(true));

        btnFiltrarTipo.addActionListener(e -> {
            String tipo = txtFiltroTipo.getText().trim();
            if (tipo.isEmpty()) { atualizarTabela(); return; }
            popularTabela(produtoDAO.filtrarPorTipo(tipo));
        });

        btnFiltrarValor.addActionListener(e -> {
            String valorStr = txtFiltroValor.getText().trim().replace(",", ".");
            if (valorStr.isEmpty()) { atualizarTabela(); return; }
            try {
                double valor = Double.parseDouble(valorStr);
                List<Produto> lista;
                if (cbFiltroValor.getSelectedIndex() == 0) {
                    lista = produtoDAO.filtrarAcimaDeValor(valor);
                } else {
                    lista = produtoDAO.filtrarAbaixoDeValor(valor);
                }
                popularTabela(lista);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Valor inválido para filtro.", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnLimparFiltro.addActionListener(e -> {
            txtFiltroTipo.setText("");
            txtFiltroValor.setText("");
            atualizarTabela();
        });
    }

    public void atualizarTabela() {
        popularTabela(produtoDAO.listarTodos());
    }

    private void popularTabela(List<Produto> lista) {
        modeloTabela.setRowCount(0);
        for (Produto p : lista) {
            modeloTabela.addRow(new Object[]{
                p.getId(),
                p.getNome(),
                p.getTipo(),
                String.format("R$ %.2f", p.getValor()),
                p.getQuantidade()
            });
        }
    }

    private Produto getProdutoSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um produto na tabela.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int id = (int) modeloTabela.getValueAt(linha, 0);
        return produtoDAO.buscarPorId(id);
    }

    private JButton criarBotao(String texto, Color cor) {
        JButton btn = new JButton(texto);
        btn.setBackground(cor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }
}
