package dao;

import model.Usuario;
import util.Conexao;
import util.SHA256Util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {

    public boolean autenticar(String usuario, String senha) {
        String hash = SHA256Util.gerarHash(senha);
        String sql = "SELECT id FROM usuarios WHERE usuario = ? AND senha_hash = ?";

        try (Connection conn = Conexao.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usuario);
            ps.setString(2, hash);
            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean cadastrar(String usuario, String senha) {
        String hash = SHA256Util.gerarHash(senha);
        String sql = "INSERT INTO usuarios (usuario, senha_hash) VALUES (?, ?)";

        try (Connection conn = Conexao.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usuario);
            ps.setString(2, hash);
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
