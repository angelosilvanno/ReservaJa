import database.Banco;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Restaurante {
    private int id;
    private String nome;
    private String senha;

    public Restaurante(String nome, String senha) {
        this.nome = nome;
        this.senha = senha;
    }

    public Restaurante(int id, String nome, String senha) {
        this(nome, senha);
        this.id = id;
    }

    public static Restaurante autenticar(Banco db, String nome, String senha) {
        try {
            String sql = String.format("SELECT * FROM restaurantes WHERE nome = '%s' AND senha = '%s'", nome, senha);
            ResultSet rs = db.querySearch(sql);
            if (rs != null && rs.next()) {
                return new Restaurante(rs.getInt("id"), rs.getString("nome"), rs.getString("senha"));
            }
        } catch (SQLException e) {
            System.out.println("Erro na autenticacao: " + e.getMessage());
        }
        return null;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    @Override
    public String toString() {
        return "Restaurante [id=" + id + ", nome=" + nome + "]";
    }
}
