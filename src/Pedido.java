import database.Banco;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Pedido {
    private int id;
    private int numeroMesa;
    private List<ItemMenu> itens;
    private String statusPedido;
    private double valorTotal;

    public Pedido(int numeroMesa) {
        this.numeroMesa = numeroMesa;
        this.itens = new ArrayList<>();
        this.statusPedido = "EM_ANDAMENTO";
        this.valorTotal = 0.0;
    }

    public Pedido(int id, int numeroMesa) {
        this(numeroMesa);
        this.id = id;
    }

    public void adicionarItem(ItemMenu item) {
        if (item != null) {
            this.itens.add(item);
        }
    }

    public double calcularTotal() {
        double total = 0.0;
        for (ItemMenu item : itens) {
            total += item.getPreco();
        }
        this.valorTotal = total;
        return this.valorTotal;
    }

    public void fecharPedido() {
        calcularTotal();
        this.statusPedido = "FINALIZADO";
    }

    public boolean abrir(Banco db) {
        String sql = String.format(Locale.US,
                "INSERT INTO pedidos (numero_mesa, status_pedido, valor_total) VALUES (%d, '%s', %.2f)",
                numeroMesa, statusPedido, valorTotal);
        int res = db.queryUpdate(sql);
        if (res > 0) {
            try {
                ResultSet rs = db.querySearch("SELECT last_insert_rowid() AS id;");
                if (rs != null && rs.next()) {
                    this.id = rs.getInt("id");
                    return true;
                }
            } catch (SQLException e) {
                System.out.println("Erro ao obter ID do pedido: " + e.getMessage());
            }
        }
        return false;
    }

    public boolean adicionarItemComBanco(Banco db, ItemMenu item) {
        if (item == null) return false;
        this.adicionarItem(item);
        String sql = String.format("INSERT OR IGNORE INTO pedido_itens (id_pedido, codigo_item) VALUES (%d, %d)",
                this.id, item.getCodigo());
        return db.queryUpdate(sql) > 0;
    }

    public boolean fecharEAtualizar(Banco db) {
        this.fecharPedido();
        String sql = String.format(Locale.US,
                "UPDATE pedidos SET status_pedido = '%s', valor_total = %.2f WHERE id = %d",
                statusPedido, valorTotal, id);
        return db.queryUpdate(sql) > 0;
    }

    public static List<Pedido> listar(Banco db) {
        List<Pedido> lista = new ArrayList<>();
        try {
            ResultSet rs = db.querySearch("SELECT * FROM pedidos");
            while (rs != null && rs.next()) {
                Pedido p = new Pedido(rs.getInt("id"), rs.getInt("numero_mesa"));
                p.setStatusPedido(rs.getString("status_pedido"));
                p.valorTotal = rs.getDouble("valor_total");

                String sqlItens = "SELECT i.codigo, i.id_restaurante, i.nome, i.preco FROM itens_menu i "
                        + "INNER JOIN pedido_itens pi ON i.codigo = pi.codigo_item "
                        + "WHERE pi.id_pedido = " + p.getId();
                ResultSet rsItens = db.querySearch(sqlItens);
                while (rsItens != null && rsItens.next()) {
                    p.adicionarItem(new ItemMenu(
                            rsItens.getInt("codigo"),
                            rsItens.getInt("id_restaurante"),
                            rsItens.getString("nome"),
                            rsItens.getDouble("preco")
                    ));
                }
                lista.add(p);
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar pedidos: " + e.getMessage());
        }
        return lista;
    }

    public int getId() {
        return id;
    }

    public int getNumeroMesa() {
        return numeroMesa;
    }

    public void setNumeroMesa(int numeroMesa) {
        this.numeroMesa = numeroMesa;
    }

    public List<ItemMenu> getItens() {
        return itens;
    }

    public String getStatusPedido() {
        return statusPedido;
    }

    public void setStatusPedido(String statusPedido) {
        this.statusPedido = statusPedido;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    @Override
    public String toString() {
        return "Pedido #" + id + " | Mesa: " + numeroMesa + " | Status: " + statusPedido + " | Total: R$ " + String.format(Locale.US, "%.2f", valorTotal);
    }
}
