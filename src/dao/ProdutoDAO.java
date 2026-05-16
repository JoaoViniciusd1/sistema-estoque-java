package dao;

import model.Produto;
import util.Conexao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    public boolean inserir(Produto p) {
        String sql = "INSERT INTO produtos (nome, tipo, valor, quantidade) VALUES (?, ?, ?, ?)";
        try (Connection conn = Conexao.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getNome());
            ps.setString(2, p.getTipo());
            ps.setDouble(3, p.getValor());
            ps.setInt(4, p.getQuantidade());
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean atualizar(Produto p) {
        String sql = "UPDATE produtos SET nome=?, tipo=?, valor=?, quantidade=? WHERE id=?";
        try (Connection conn = Conexao.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getNome());
            ps.setString(2, p.getTipo());
            ps.setDouble(3, p.getValor());
            ps.setInt(4, p.getQuantidade());
            ps.setInt(5, p.getId());
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean excluir(int id) {
        String sql = "DELETE FROM produtos WHERE id=?";
        try (Connection conn = Conexao.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean darSaida(int id, int quantidade) {
        String sqlSelect = "SELECT quantidade FROM produtos WHERE id=?";
        String sqlUpdate = "UPDATE produtos SET quantidade = quantidade - ? WHERE id=?";

        try (Connection conn = Conexao.getConexao()) {
            // Verificar estoque atual
            PreparedStatement psSelect = conn.prepareStatement(sqlSelect);
            psSelect.setInt(1, id);
            ResultSet rs = psSelect.executeQuery();

            if (rs.next()) {
                int estoqueAtual = rs.getInt("quantidade");
                if (quantidade > estoqueAtual) {
                    return false; // Quantidade insuficiente
                }
            } else {
                return false; // Produto não encontrado
            }

            // Realizar a baixa
            PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate);
            psUpdate.setInt(1, quantidade);
            psUpdate.setInt(2, id);
            psUpdate.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Produto> listarTodos() {
        return listarComFiltro("SELECT * FROM produtos ORDER BY nome");
    }

    public List<Produto> filtrarPorTipo(String tipo) {
        String sql = "SELECT * FROM produtos WHERE tipo LIKE ? ORDER BY nome";
        List<Produto> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + tipo + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapear(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<Produto> filtrarAcimaDeValor(double valor) {
        String sql = "SELECT * FROM produtos WHERE valor > ? ORDER BY valor";
        List<Produto> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, valor);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapear(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<Produto> filtrarAbaixoDeValor(double valor) {
        String sql = "SELECT * FROM produtos WHERE valor < ? ORDER BY valor";
        List<Produto> lista = new ArrayList<>();

        try (Connection conn = Conexao.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, valor);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapear(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public Produto buscarPorId(int id) {
        String sql = "SELECT * FROM produtos WHERE id=?";
        try (Connection conn = Conexao.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapear(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private List<Produto> listarComFiltro(String sql) {
        List<Produto> lista = new ArrayList<>();
        try (Connection conn = Conexao.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    private Produto mapear(ResultSet rs) throws SQLException {
        return new Produto(
            rs.getInt("id"),
            rs.getString("nome"),
            rs.getString("tipo"),
            rs.getDouble("valor"),
            rs.getInt("quantidade")
        );
    }
}
