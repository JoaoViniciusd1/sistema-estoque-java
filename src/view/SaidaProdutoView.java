package view;

import dao.ProdutoDAO;
import model.Produto;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class SaidaProdutoView extends JFrame {

    private JComboBox<Produto> cbProduto;
    private JTextField txtQuantidade;
    private JLabel lblEstoqueAtual;
    private JButton btnConfirmar, btnCancelar;
    private ProdutoDAO produtoDAO;
    private ListaProdutosView listaPai;

    public SaidaProdutoView(ListaProdutosView listaPai) {
        this.listaPai = listaPai;
        this.produtoDAO = new ProdutoDAO();
        inicializar();
        carregarProdutos();
    }

    private void inicializar() {
        setTitle("Saída de Produto (Baixa de Estoque)");
        setSize(420, 260);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        painel.add(new JLabel("Produto:"), gbc);
        cbProduto = new JComboBox<>();
        gbc.gridx = 1; painel.add(cbProduto, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        painel.add(new JLabel("Estoque atual:"), gbc);
        lblEstoqueAtual = new JLabel("—");
        lblEstoqueAtual.setFont(new Font("Arial", Font.BOLD, 13));
        gbc.gridx = 1; painel.add(lblEstoqueAtual, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        painel.add(new JLabel("Quantidade de saída:"), gbc);
        txtQuantidade = new JTextField(10);
        gbc.gridx = 1; painel.add(txtQuantidade, gbc);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnConfirmar = new JButton("Confirmar Saída");
        btnConfirmar.setBackground(new Color(231, 76, 60));
        btnConfirmar.setForeground(Color.WHITE);
        btnConfirmar.setFocusPainted(false);

        btnCancelar = new JButton("Cancelar");
        btnCancelar.setFocusPainted(false);

        painelBotoes.add(btnConfirmar);
        painelBotoes.add(btnCancelar);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        painel.add(painelBotoes, gbc);

        add(painel);

        cbProduto.addActionListener(e -> atualizarEstoque());
        btnConfirmar.addActionListener(e -> confirmarSaida());
        btnCancelar.addActionListener(e -> dispose());
    }

    private void carregarProdutos() {
        List<Produto> produtos = produtoDAO.listarTodos();
        cbProduto.removeAllItems();
        for (Produto p : produtos) {
            cbProduto.addItem(p);
        }
        atualizarEstoque();
    }

    private void atualizarEstoque() {
        Produto selecionado = (Produto) cbProduto.getSelectedItem();
        if (selecionado != null) {
            lblEstoqueAtual.setText(selecionado.getQuantidade() + " unidades");
        }
    }

    private void confirmarSaida() {
        Produto selecionado = (Produto) cbProduto.getSelectedItem();
        if (selecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um produto.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String qtdStr = txtQuantidade.getText().trim();
        if (qtdStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe a quantidade de saída.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int quantidade;
        try {
            quantidade = Integer.parseInt(qtdStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quantidade deve ser um número inteiro.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (quantidade <= 0) {
            JOptionPane.showMessageDialog(this, "A quantidade deve ser maior que zero.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (quantidade > selecionado.getQuantidade()) {
            JOptionPane.showMessageDialog(this,
                "Quantidade insuficiente!\n\nEstoque atual: " + selecionado.getQuantidade()
                + "\nSaída solicitada: " + quantidade,
                "Erro — Estoque Insuficiente", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean sucesso = produtoDAO.darSaida(selecionado.getId(), quantidade);

        if (sucesso) {
            JOptionPane.showMessageDialog(this, "Saída registrada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            if (listaPai != null) listaPai.atualizarTabela();
            carregarProdutos();
            txtQuantidade.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Erro ao registrar saída.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
