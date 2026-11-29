import database.Banco;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Reserva {
    private int id;
    private int idCliente;
    private int numeroMesa;
    private LocalDateTime dataHora;
    private String statusReserva;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public Reserva(int idCliente, int numeroMesa, LocalDateTime dataHora) {
        this.idCliente = idCliente;
        this.numeroMesa = numeroMesa;
        this.dataHora = dataHora;
        this.statusReserva = "Pendente";
    }

    public Reserva(int id, int idCliente, int numeroMesa, LocalDateTime dataHora) {
        this(idCliente, numeroMesa, dataHora);
        this.id = id;
    }

    public boolean cadastrar(Banco db) {
        this.confirmarReserva();
        String dataStr = this.dataHora != null ? this.dataHora.format(formatter) : LocalDateTime.now().format(formatter);
        String sql = String.format(Locale.US,
                "INSERT INTO reservas (id_cliente, numero_mesa, data_hora, status_reserva) VALUES (%d, %d, '%s', '%s')",
                idCliente, numeroMesa, dataStr, statusReserva);
        int res = db.queryUpdate(sql);
        if (res > 0) {
            Mesa mesa = Mesa.buscarPorNumero(db, numeroMesa);
            if (mesa != null) {
                mesa.atualizarStatus(db, "Reservada");
            }
            return true;
        }
        return false;
    }

    public static List<Reserva> listar(Banco db) {
        List<Reserva> lista = new ArrayList<>();
        try {
            ResultSet rs = db.querySearch("SELECT * FROM reservas");
            while (rs != null && rs.next()) {
                LocalDateTime dh;
                try {
                    dh = LocalDateTime.parse(rs.getString("data_hora"), formatter);
                } catch (Exception e) {
                    dh = LocalDateTime.now();
                }
                Reserva r = new Reserva(
                        rs.getInt("id"),
                        rs.getInt("id_cliente"),
                        rs.getInt("numero_mesa"),
                        dh
                );
                String st = rs.getString("status_reserva");
                if ("Confirmada".equalsIgnoreCase(st)) {
                    r.confirmarReserva();
                } else if ("Cancelada".equalsIgnoreCase(st)) {
                    r.cancelarReserva();
                }
                lista.add(r);
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar reservas: " + e.getMessage());
        }
        return lista;
    }

    public int getId() {
        return id;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public int getNumeroMesa() {
        return numeroMesa;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public String getStatusReserva() {
        return statusReserva;
    }

    public void confirmarReserva() {
        this.statusReserva = "Confirmada";
    }

    public void cancelarReserva() {
        this.statusReserva = "Cancelada";
    }

    @Override
    public String toString() {
        String dataStr = dataHora != null ? dataHora.format(formatter) : "";
        return "Reserva [id=" + id + ", idCliente=" + idCliente + ", numeroMesa=" + numeroMesa
                + ", dataHora=" + dataStr + ", statusReserva=" + statusReserva + "]";
    }
}
