package view;

import dao.ProdutoDAO;
import model.Produto;

import javax.swing.*;
import java.awt.*;

public class CadastroProdutoView extends JFrame {

    private JTextField txtNome, txtTipo, txtValor, txtQuantidade;
    private JButton btnSalvar, btnCancelar;
    private ProdutoDAO produtoDAO;
    private Produto produtoEditar;
    private ListaProdutosView listaPai;

    // Construtor para novo cadastro
    public CadastroProdutoView(ListaProdutosView listaPai) {
        this.listaPai = listaPai;
        this.produtoDAO = new ProdutoDAO();
        inicializar("Cadastrar Produto");
    }

    // Construtor para edição
    public CadastroProdutoView(ListaProdutosView listaPai, Produto produto) {
        this.listaPai = listaPai;
        this.produtoDAO = new ProdutoDAO();
        this.produtoEditar = produto;
        inicializar("Editar Produto");
        preencherCampos(produto);
    }

    private void inicializar(String titulo) {
        setTitle(titulo);
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Nome
        gbc.gridx = 0; gbc.gridy = 0;
        painel.add(new JLabel("Nome do Produto:"), gbc);
        txtNome = new JTextField(18);
        gbc.gridx = 1; painel.add(txtNome, gbc);

        // Tipo
        gbc.gridx = 0; gbc.gridy = 1;
        painel.add(new JLabel("Tipo:"), gbc);
        txtTipo = new JTextField(18);
        gbc.gridx = 1; painel.add(txtTipo, gbc);

        // Valor
        gbc.gridx = 0; gbc.gridy = 2;
        painel.add(new JLabel("Valor (R$):"), gbc);
        txtValor = new JTextField(18);
        gbc.gridx = 1; painel.add(txtValor, gbc);

        // Quantidade
        gbc.gridx = 0; gbc.gridy = 3;
        painel.add(new JLabel("Quantidade:"), gbc);
        txtQuantidade = new JTextField(18);
        gbc.gridx = 1; painel.add(txtQuantidade, gbc);

        // Botões
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnSalvar = new JButton("Salvar");
        btnSalvar.setBackground(new Color(46, 204, 113));
        btnSalvar.setForeground(Color.WHITE);
        btnSalvar.setFocusPainted(false);

        btnCancelar = new JButton("Cancelar");
        btnCancelar.setBackground(new Color(231, 76, 60));
        btnCancelar.setForeground(Color.WHITE);
        btnCancelar.setFocusPainted(false);

        painelBotoes.add(btnSalvar);
        painelBotoes.add(btnCancelar);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        painel.add(painelBotoes, gbc);

        add(painel);

        btnSalvar.addActionListener(e -> salvar());
        btnCancelar.addActionListener(e -> dispose());
    }

    private void preencherCampos(Produto p) {
        txtNome.setText(p.getNome());
        txtTipo.setText(p.getTipo());
        txtValor.setText(String.valueOf(p.getValor()));
        txtQuantidade.setText(String.valueOf(p.getQuantidade()));
    }

    private void salvar() {
        String nome = txtNome.getText().trim();
        String tipo = txtTipo.getText().trim();
        String valorStr = txtValor.getText().trim().replace(",", ".");
        String qtdStr = txtQuantidade.getText().trim();

        if (nome.isEmpty() || tipo.isEmpty() || valorStr.isEmpty() || qtdStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double valor;
        int quantidade;

        try {
            valor = Double.parseDouble(valorStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Valor inválido. Use ponto ou vírgula como separador.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            quantidade = Integer.parseInt(qtdStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quantidade deve ser um número inteiro.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (valor <= 0) {
            JOptionPane.showMessageDialog(this, "O valor deve ser maior que zero.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (quantidade < 0) {
            JOptionPane.showMessageDialog(this, "A quantidade não pode ser negativa.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean sucesso;

        if (produtoEditar == null) {
            Produto novo = new Produto(nome, tipo, valor, quantidade);
            sucesso = produtoDAO.inserir(novo);
        } else {
            produtoEditar.setNome(nome);
            produtoEditar.setTipo(tipo);
            produtoEditar.setValor(valor);
            produtoEditar.setQuantidade(quantidade);
            sucesso = produtoDAO.atualizar(produtoEditar);
        }

        if (sucesso) {
            JOptionPane.showMessageDialog(this, "Produto salvo com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            if (listaPai != null) listaPai.atualizarTabela();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Erro ao salvar produto.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
