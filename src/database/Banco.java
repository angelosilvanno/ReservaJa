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
                + "nome TEXT, "
                + "senha TEXT);");

        queryUpdate("CREATE TABLE IF NOT EXISTS clientes ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nome TEXT, "
                + "telefone TEXT, "
                + "senha TEXT);");

        queryUpdate("CREATE TABLE IF NOT EXISTS mesas ("
                + "numero INTEGER PRIMARY KEY, "
                + "id_restaurante INTEGER, "
                + "capacidade INTEGER, "
                + "status TEXT, "
                + "FOREIGN KEY (id_restaurante) REFERENCES restaurantes(id));");

        queryUpdate("CREATE TABLE IF NOT EXISTS reservas ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_cliente INTEGER, "
                + "numero_mesa INTEGER, "
                + "data_hora TEXT, "
                + "status_reserva TEXT, "
                + "FOREIGN KEY (id_cliente) REFERENCES clientes(id), "
                + "FOREIGN KEY (numero_mesa) REFERENCES mesas(numero));");

        queryUpdate("CREATE TABLE IF NOT EXISTS itens_menu ("
                + "codigo INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_restaurante INTEGER, "
                + "nome TEXT, "
                + "preco REAL, "
                + "FOREIGN KEY (id_restaurante) REFERENCES restaurantes(id));");

        queryUpdate("CREATE TABLE IF NOT EXISTS pedidos ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "numero_mesa INTEGER, "
                + "status_pedido TEXT, "
                + "valor_total REAL, "
                + "FOREIGN KEY (numero_mesa) REFERENCES mesas(numero));");

        queryUpdate("CREATE TABLE IF NOT EXISTS pedido_itens ("
                + "id_pedido INTEGER, "
                + "codigo_item INTEGER, "
                + "PRIMARY KEY (id_pedido, codigo_item), "
                + "FOREIGN KEY (id_pedido) REFERENCES pedidos(id), "
                + "FOREIGN KEY (codigo_item) REFERENCES itens_menu(codigo));");

        migrarBanco();

        queryUpdate("INSERT OR IGNORE INTO restaurantes (id, nome, senha) VALUES (1, 'admin', '123');");
    }

    private void migrarBanco() {
        if (colunaExiste("clientes", "email")) {
            queryUpdate("PRAGMA foreign_keys = OFF;");
            queryUpdate("CREATE TABLE clientes_nova (id INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT, telefone TEXT, senha TEXT);");
            queryUpdate("INSERT INTO clientes_nova (id, nome, telefone, senha) SELECT id, nome, telefone, '' FROM clientes;");
            queryUpdate("DROP TABLE clientes;");
            queryUpdate("ALTER TABLE clientes_nova RENAME TO clientes;");
            queryUpdate("PRAGMA foreign_keys = ON;");
        }

        if (!colunaExiste("mesas", "id_restaurante")) {
            queryUpdate("PRAGMA foreign_keys = OFF;");
            queryUpdate("CREATE TABLE mesas_nova (numero INTEGER PRIMARY KEY, id_restaurante INTEGER, capacidade INTEGER, status TEXT, FOREIGN KEY (id_restaurante) REFERENCES restaurantes(id));");
            queryUpdate("INSERT INTO mesas_nova (numero, id_restaurante, capacidade, status) SELECT numero, 1, capacidade, status FROM mesas;");
            queryUpdate("DROP TABLE mesas;");
            queryUpdate("ALTER TABLE mesas_nova RENAME TO mesas;");
            queryUpdate("PRAGMA foreign_keys = ON;");
        }

        if (colunaExiste("reservas", "status") && !colunaExiste("reservas", "status_reserva")) {
            queryUpdate("PRAGMA foreign_keys = OFF;");
            queryUpdate("CREATE TABLE reservas_nova (id INTEGER PRIMARY KEY AUTOINCREMENT, id_cliente INTEGER, numero_mesa INTEGER, data_hora TEXT, status_reserva TEXT, FOREIGN KEY (id_cliente) REFERENCES clientes(id), FOREIGN KEY (numero_mesa) REFERENCES mesas(numero));");
            queryUpdate("INSERT INTO reservas_nova (id, id_cliente, numero_mesa, data_hora, status_reserva) SELECT id, id_cliente, numero_mesa, data_hora, status FROM reservas;");
            queryUpdate("DROP TABLE reservas;");
            queryUpdate("ALTER TABLE reservas_nova RENAME TO reservas;");
            queryUpdate("PRAGMA foreign_keys = ON;");
        }

        if (colunaExiste("itens_menu", "id")) {
            queryUpdate("PRAGMA foreign_keys = OFF;");
            queryUpdate("CREATE TABLE itens_menu_nova (codigo INTEGER PRIMARY KEY AUTOINCREMENT, id_restaurante INTEGER, nome TEXT, preco REAL, FOREIGN KEY (id_restaurante) REFERENCES restaurantes(id));");
            queryUpdate("INSERT INTO itens_menu_nova (codigo, id_restaurante, nome, preco) SELECT id, 1, nome, preco FROM itens_menu;");
            queryUpdate("DROP TABLE itens_menu;");
            queryUpdate("ALTER TABLE itens_menu_nova RENAME TO itens_menu;");
            queryUpdate("PRAGMA foreign_keys = ON;");
        }

        if (colunaExiste("pedidos", "itens") || colunaExiste("pedidos", "id_cliente")) {
            queryUpdate("PRAGMA foreign_keys = OFF;");
            queryUpdate("CREATE TABLE pedidos_nova (id INTEGER PRIMARY KEY AUTOINCREMENT, numero_mesa INTEGER, status_pedido TEXT, valor_total REAL, FOREIGN KEY (numero_mesa) REFERENCES mesas(numero));");
            queryUpdate("INSERT INTO pedidos_nova (id, numero_mesa, status_pedido, valor_total) SELECT id, numero_mesa, 'Aberto', total FROM pedidos;");
            queryUpdate("DROP TABLE pedidos;");
            queryUpdate("ALTER TABLE pedidos_nova RENAME TO pedidos;");
            queryUpdate("PRAGMA foreign_keys = ON;");
        }
    }

    private boolean colunaExiste(String tabela, String coluna) {
        try {
            ResultSet rs = querySearch("PRAGMA table_info(" + tabela + ");");
            while (rs != null && rs.next()) {
                if (coluna.equalsIgnoreCase(rs.getString("name"))) {
                    return true;
                }
            }
        } catch (SQLException e) {
            return false;
        }
        return false;
    }
}