import database.Banco;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    private static final Banco banco = new Banco();
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        if (!login()) {
            System.out.println("Acesso negado.");
            banco.desconectar();
            return;
        }

        int op = -1;
        while (op != 0) {
            System.out.println("\n=== RESERVAJA ===");
            System.out.println("1 - Cadastrar Cliente | 2 - Listar Clientes");
            System.out.println("3 - Cadastrar Mesa    | 4 - Listar Mesas");
            System.out.println("5 - Nova Reserva      | 6 - Listar Reservas");
            System.out.println("7 - Novo Item Menu    | 8 - Listar Cardapio");
            System.out.println("9 - Novo Pedido       | 10 - Listar Pedidos");
            System.out.println("0 - Sair");
            op = lerInt("Opcao: ");

            switch (op) {
                case 1:
                    banco.queryUpdate("INSERT INTO clientes (nome, telefone, senha) VALUES ('"
                            + lerTexto("Nome: ") + "', '" + lerTexto("Telefone: ") + "', '" + lerTexto("Senha: ") + "')");
                    System.out.println("Cliente salvo!");
                    break;
                case 2:
                    listar("SELECT * FROM clientes", "id", "nome", "telefone");
                    break;
                case 3:
                    banco.queryUpdate("INSERT INTO mesas (numero, id_restaurante, capacidade, status) VALUES ("
                            + lerInt("Numero: ") + ", " + lerInt("ID Restaurante: ") + ", " + lerInt("Capacidade: ") + ", 'Disponivel')");
                    System.out.println("Mesa salva!");
                    break;
                case 4:
                    listar("SELECT * FROM mesas", "numero", "capacidade", "status");
                    break;
                case 5:
                    int idCli = lerInt("ID Cliente: ");
                    int numMesa = lerInt("Numero Mesa: ");
                    String data = lerTexto("Data/Hora: ");
                    banco.queryUpdate("INSERT INTO reservas (id_cliente, numero_mesa, data_hora, status_reserva) VALUES ("
                            + idCli + ", " + numMesa + ", '" + data + "', 'Confirmada')");
                    banco.queryUpdate("UPDATE mesas SET status = 'Reservada' WHERE numero = " + numMesa);
                    System.out.println("Reserva confirmada!");
                    break;
                case 6:
                    listar("SELECT * FROM reservas", "id", "numero_mesa", "data_hora");
                    break;
                case 7:
                    banco.queryUpdate("INSERT INTO itens_menu (id_restaurante, nome, preco) VALUES ("
                            + lerInt("ID Restaurante: ") + ", '" + lerTexto("Prato/Bebida: ") + "', " + lerDouble("Preco: ") + ")");
                    System.out.println("Item adicionado!");
                    break;
                case 8:
                    listar("SELECT * FROM itens_menu", "codigo", "nome", "preco");
                    break;
                case 9:
                    registrarPedido();
                    break;
                case 10:
                    listarPedidos();
                    break;
                case 0:
                    System.out.println("Encerrando...");
                    break;
                default:
                    System.out.println("Opcao invalida.");
            }
        }
        banco.desconectar();
        sc.close();
    }

    private static boolean login() {
        for (int i = 0; i < 3; i++) {
            String user = lerTexto("Usuario: ");
            String pass = lerTexto("Senha: ");
            try {
                ResultSet rs = banco.querySearch("SELECT * FROM restaurantes WHERE nome = '" + user + "' AND senha = '" + pass + "'");
                if (rs != null && rs.next()) {
                    System.out.println("Login realizado!");
                    return true;
                }
            } catch (SQLException e) {
                System.out.println("Erro no login.");
            }
            System.out.println("Dados invalidos.");
        }
        return false;
    }

    private static void registrarPedido() {
        int numMesa = lerInt("Mesa: ");
        banco.queryUpdate("INSERT INTO pedidos (numero_mesa, status_pedido, valor_total) VALUES (" + numMesa + ", 'Aberto', 0.0)");

        int idPedido = -1;
        try {
            ResultSet rs = banco.querySearch("SELECT last_insert_rowid() AS id;");
            if (rs != null && rs.next()) {
                idPedido = rs.getInt("id");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao obter pedido.");
            return;
        }

        double valorTotal = 0.0;
        int continuar = 1;
        while (continuar == 1) {
            int codItem = lerInt("Codigo do Item Menu: ");
            try {
                ResultSet rs = banco.querySearch("SELECT preco FROM itens_menu WHERE codigo = " + codItem);
                if (rs != null && rs.next()) {
                    valorTotal += rs.getDouble("preco");
                    banco.queryUpdate("INSERT OR IGNORE INTO pedido_itens (id_pedido, codigo_item) VALUES (" + idPedido + ", " + codItem + ")");
                } else {
                    System.out.println("Item nao encontrado.");
                }
            } catch (SQLException e) {
                System.out.println("Erro ao buscar item.");
            }
            continuar = lerInt("Adicionar outro item? (1-Sim / 0-Nao): ");
        }

        banco.queryUpdate("UPDATE pedidos SET valor_total = " + valorTotal + " WHERE id = " + idPedido);
        System.out.println("Pedido registrado! Total: " + valorTotal);
    }

    private static void listarPedidos() {
        try {
            ResultSet rs = banco.querySearch("SELECT * FROM pedidos");
            boolean achou = false;
            while (rs != null && rs.next()) {
                achou = true;
                int idPedido = rs.getInt("id");
                System.out.println("id: " + idPedido + " | numero_mesa: " + rs.getInt("numero_mesa")
                        + " | status_pedido: " + rs.getString("status_pedido")
                        + " | valor_total: " + rs.getDouble("valor_total"));

                ResultSet rsItens = banco.querySearch("SELECT i.codigo, i.nome, i.preco FROM itens_menu i "
                        + "INNER JOIN pedido_itens pi ON i.codigo = pi.codigo_item "
                        + "WHERE pi.id_pedido = " + idPedido);
                while (rsItens != null && rsItens.next()) {
                    System.out.println("   -> Item [" + rsItens.getInt("codigo") + "]: "
                            + rsItens.getString("nome") + " - R$ " + rsItens.getDouble("preco"));
                }
            }
            if (!achou) {
                System.out.println("Nenhum registro encontrado.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar pedidos.");
        }
    }

    private static void listar(String sql, String col1, String col2, String col3) {
        try {
            ResultSet rs = banco.querySearch(sql);
            boolean achou = false;
            while (rs != null && rs.next()) {
                achou = true;
                System.out.println(col1 + ": " + rs.getString(col1) + " | " + col2 + ": " + rs.getString(col2) + " | " + col3 + ": " + rs.getString(col3));
            }
            if (!achou) {
                System.out.println("Nenhum registro encontrado.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar.");
        }
    }

    private static String lerTexto(String msg) {
        while (true) {
            System.out.print(msg);
            String txt = sc.nextLine().trim().replace("'", "");
            if (!txt.isEmpty()) return txt;
            System.out.println("Campo vazio nao permitido.");
        }
    }

    private static int lerInt(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Digite um numero inteiro valido.");
            }
        }
    }

    private static double lerDouble(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return Double.parseDouble(sc.nextLine().trim().replace(",", "."));
            } catch (NumberFormatException e) {
                System.out.println("Digite um valor numerico valido.");
            }
        }
    }
}