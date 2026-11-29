import database.Banco;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ItemMenu {
    private int codigo;
    private int idRestaurante;
    private String nome;
    private double preco;

    public ItemMenu(String nome, double preco) {
        this.idRestaurante = 1;
        this.nome = nome;
        this.preco = preco;
    }

    public ItemMenu(String nome, double preco, int idRestaurante) {
        this.idRestaurante = idRestaurante;
        this.nome = nome;
        this.preco = preco;
    }

    public ItemMenu(int codigo, String nome, double preco) {
        this(nome, preco);
        this.codigo = codigo;
    }

    public ItemMenu(int codigo, int idRestaurante, String nome, double preco) {
        this(nome, preco, idRestaurante);
        this.codigo = codigo;
    }

    public boolean cadastrar(Banco db) {
        String sql = String.format(Locale.US,
                "INSERT INTO itens_menu (id_restaurante, nome, preco) VALUES (%d, '%s', %.2f)",
                idRestaurante, nome, preco);
        return db.queryUpdate(sql) > 0;
    }

    public static List<ItemMenu> listar(Banco db) {
        List<ItemMenu> lista = new ArrayList<>();
        try {
            ResultSet rs = db.querySearch("SELECT * FROM itens_menu");
            while (rs != null && rs.next()) {
                lista.add(new ItemMenu(
                        rs.getInt("codigo"),
                        rs.getInt("id_restaurante"),
                        rs.getString("nome"),
                        rs.getDouble("preco")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar itens do menu: " + e.getMessage());
        }
        return lista;
    }

    public static ItemMenu buscarPorCodigo(Banco db, int codigo) {
        try {
            ResultSet rs = db.querySearch("SELECT * FROM itens_menu WHERE codigo = " + codigo);
            if (rs != null && rs.next()) {
                return new ItemMenu(
                        rs.getInt("codigo"),
                        rs.getInt("id_restaurante"),
                        rs.getString("nome"),
                        rs.getDouble("preco")
                );
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar item do menu: " + e.getMessage());
        }
        return null;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public int getIdRestaurante() {
        return idRestaurante;
    }

    public void setIdRestaurante(int idRestaurante) {
        this.idRestaurante = idRestaurante;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }

    @Override
    public String toString() {
        return "ItemMenu [codigo=" + codigo + ", nome=" + nome + ", preco=R$ " + String.format(Locale.US, "%.2f", preco) + "]";
    }
}
