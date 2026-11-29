import database.Banco;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Cliente {
    private int id;
    private String nome;
    private String telefone;
    private String senha;

    public Cliente(String nome, String telefone, String senha) {
        this.nome = nome;
        this.telefone = telefone;
        this.senha = senha;
    }

    public Cliente(int id, String nome, String telefone, String senha) {
        this(nome, telefone, senha);
        this.id = id;
    }

    public boolean cadastrar(Banco db) {
        String query = String.format("INSERT INTO clientes (nome, telefone, senha) VALUES ('%s', '%s', '%s')",
                nome, telefone, senha);
        return db.queryUpdate(query) > 0;
    }

    public static List<Cliente> listar(Banco db) {
        List<Cliente> lista = new ArrayList<>();
        try {
            ResultSet rs = db.querySearch("SELECT * FROM clientes");
            while (rs != null && rs.next()) {
                lista.add(new Cliente(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("telefone"),
                        rs.getString("senha")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar clientes: " + e.getMessage());
        }
        return lista;
    }

    public static Cliente buscarPorId(Banco db, int id) {
        try {
            ResultSet rs = db.querySearch("SELECT * FROM clientes WHERE id = " + id);
            if (rs != null && rs.next()) {
                return new Cliente(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("telefone"),
                        rs.getString("senha")
                );
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar cliente: " + e.getMessage());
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

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    @Override
    public String toString() {
        return "Cliente [id=" + id + ", nome=" + nome + ", telefone=" + telefone + "]";
    }
}
