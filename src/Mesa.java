import database.Banco;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Mesa {
    private int numero;
    private int idRestaurante;
    private int capacidade;
    private String status;

    public Mesa(int numero, int idRestaurante, int capacidade, String status) {
        if (numero <= 0) {
            throw new IllegalArgumentException("O numero da mesa deve ser maior que zero.");
        }
        if (idRestaurante <= 0) {
            throw new IllegalArgumentException("O ID do restaurante deve ser maior que zero.");
        }
        if (capacidade <= 0) {
            throw new IllegalArgumentException("A capacidade da mesa deve ser maior que zero.");
        }
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("O status da mesa nao pode estar vazio.");
        }
        this.numero = numero;
        this.idRestaurante = idRestaurante;
        this.capacidade = capacidade;
        this.status = status.trim();
    }

    public boolean cadastrar(Banco db) {
        String sql = String.format(Locale.US,
                "INSERT INTO mesas (numero, id_restaurante, capacidade, status) VALUES (%d, %d, %d, '%s')",
                numero, idRestaurante, capacidade, status);
        return db.queryUpdate(sql) > 0;
    }

    public boolean atualizarStatus(Banco db, String novoStatus) {
        this.setStatus(novoStatus);
        String sql = String.format("UPDATE mesas SET status = '%s' WHERE numero = %d", this.status, this.numero);
        return db.queryUpdate(sql) > 0;
    }

    public static List<Mesa> listar(Banco db) {
        List<Mesa> lista = new ArrayList<>();
        try {
            ResultSet rs = db.querySearch("SELECT * FROM mesas");
            while (rs != null && rs.next()) {
                lista.add(new Mesa(
                        rs.getInt("numero"),
                        rs.getInt("id_restaurante"),
                        rs.getInt("capacidade"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar mesas: " + e.getMessage());
        }
        return lista;
    }

    public static Mesa buscarPorNumero(Banco db, int numero) {
        try {
            ResultSet rs = db.querySearch("SELECT * FROM mesas WHERE numero = " + numero);
            if (rs != null && rs.next()) {
                return new Mesa(
                        rs.getInt("numero"),
                        rs.getInt("id_restaurante"),
                        rs.getInt("capacidade"),
                        rs.getString("status")
                );
            }
        } catch (SQLException e) {
            System.out.println("Erro ao buscar mesa: " + e.getMessage());
        }
        return null;
    }

    public int getNumero() {
        return numero;
    }

    public int getIdRestaurante() {
        return idRestaurante;
    }

    public int getCapacidade() {
        return capacidade;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("O status da mesa nao pode estar vazio.");
        }
        this.status = status.trim();
    }

    public boolean isDisponivel() {
        if (this.status == null) {
            return false;
        }
        return this.status.equalsIgnoreCase("DISPONIVEL") || this.status.equalsIgnoreCase("DISPONÍVEL");
    }

    @Override
    public String toString() {
        return "Mesa [" + numero + "] | Capacidade: " + capacidade + " | Status: " + status + " | Disponivel: " + (isDisponivel() ? "Sim" : "Nao");
    }
}
