package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Banco {

    private Connection db = null;
    private Statement statement = null;

    public Banco() {
        try {
            this.db = DriverManager.getConnection("jdbc:sqlite:sistema.db");
            this.statement = this.db.createStatement();
            criarTabelas();
        } catch (SQLException e) {
            System.out.println("Erro ao conectar ao banco: " + e.getMessage());
        }
    }

    public void desconectar() {
        try {
            if (db != null) {
                statement.close();
                db.close();
            }
        } catch (SQLException e) {
            System.out.println("Erro ao desconectar: " + e.getMessage());
        }
    }

    public int queryUpdate(String query) {
        try {
            return statement.executeUpdate(query);
        } catch (SQLException e) {
            System.out.println("Erro no banco: " + e.getMessage());
            return 0;
        }
    }

    public ResultSet querySearch(String query) {
        try {
            return statement.executeQuery(query);
        } catch (SQLException e) {
            System.out.println("Erro no banco: " + e.getMessage());
            return null;
        }
    }

    private void criarTabelas() {
        queryUpdate("PRAGMA foreign_keys = ON;");

        queryUpdate("CREATE TABLE IF NOT EXISTS restaurantes ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nome TEXT NOT NULL, "
                + "senha TEXT NOT NULL);");

        queryUpdate("CREATE TABLE IF NOT EXISTS clientes ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nome TEXT NOT NULL, "
                + "telefone TEXT NOT NULL, "
                + "senha TEXT NOT NULL);");

        queryUpdate("CREATE TABLE IF NOT EXISTS mesas ("
                + "numero INTEGER PRIMARY KEY, "
                + "id_restaurante INTEGER NOT NULL, "
                + "capacidade INTEGER NOT NULL, "
                + "status TEXT NOT NULL, "
                + "FOREIGN KEY (id_restaurante) REFERENCES restaurantes(id));");

        queryUpdate("CREATE TABLE IF NOT EXISTS reservas ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_cliente INTEGER NOT NULL, "
                + "numero_mesa INTEGER NOT NULL, "
                + "data_hora TEXT NOT NULL, "
                + "status_reserva TEXT NOT NULL, "
                + "FOREIGN KEY (id_cliente) REFERENCES clientes(id), "
                + "FOREIGN KEY (numero_mesa) REFERENCES mesas(numero));");

        queryUpdate("CREATE TABLE IF NOT EXISTS itens_menu ("
                + "codigo INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_restaurante INTEGER NOT NULL, "
                + "nome TEXT NOT NULL, "
                + "preco REAL NOT NULL, "
                + "FOREIGN KEY (id_restaurante) REFERENCES restaurantes(id));");

        queryUpdate("CREATE TABLE IF NOT EXISTS pedidos ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "numero_mesa INTEGER NOT NULL, "
                + "status_pedido TEXT NOT NULL, "
                + "valor_total REAL NOT NULL, "
                + "FOREIGN KEY (numero_mesa) REFERENCES mesas(numero));");

        queryUpdate("CREATE TABLE IF NOT EXISTS pedido_itens ("
                + "id_pedido INTEGER NOT NULL, "
                + "codigo_item INTEGER NOT NULL, "
                + "PRIMARY KEY (id_pedido, codigo_item), "
                + "FOREIGN KEY (id_pedido) REFERENCES pedidos(id), "
                + "FOREIGN KEY (codigo_item) REFERENCES itens_menu(codigo));");

        queryUpdate("INSERT OR IGNORE INTO restaurantes (id, nome, senha) VALUES (1, 'admin', '123');");
    }
}
