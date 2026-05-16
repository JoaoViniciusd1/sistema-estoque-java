package model;

public class Usuario {

    private int id;
    private String usuario;
    private String senhaHash;

    public Usuario() {}

    public Usuario(int id, String usuario, String senhaHash) {
        this.id = id;
        this.usuario = usuario;
        this.senhaHash = senhaHash;
    }

    public Usuario(String usuario, String senhaHash) {
        this.usuario = usuario;
        this.senhaHash = senhaHash;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }
}
