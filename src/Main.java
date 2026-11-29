import database.Banco;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Scanner;

public class Main {

    private static final Banco banco = new Banco();
    private static final Scanner sc = new Scanner(System.in);
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static void main(String[] args) {
        Restaurante restauranteLogado = login();
        if (restauranteLogado == null) {
            System.out.println("Acesso negado.");
            banco.desconectar();
            return;
        }

        System.out.println("Bem-vindo, " + restauranteLogado.getNome() + "!");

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
                    cadastrarCliente();
                    break;
                case 2:
                    listarClientes();
                    break;
                case 3:
                    cadastrarMesa(restauranteLogado.getId());
                    break;
                case 4:
                    listarMesas();
                    break;
                case 5:
                    criarReserva();
                    break;
                case 6:
                    listarReservas();
                    break;
                case 7:
                    cadastrarItemMenu(restauranteLogado.getId());
                    break;
                case 8:
                    listarCardapio();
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

    private static Restaurante login() {
        for (int i = 0; i < 3; i++) {
            String user = lerTexto("Usuario: ");
            String pass = lerTexto("Senha: ");
            try {
                ResultSet rs = banco.querySearch("SELECT * FROM restaurantes WHERE nome = '" + user + "' AND senha = '" + pass + "'");
                if (rs != null && rs.next()) {
                    System.out.println("Login realizado!");
                    return new Restaurante(rs.getInt("id"), rs.getString("nome"), rs.getString("senha"));
                }
            } catch (SQLException e) {
                System.out.println("Erro no login.");
            }
            System.out.println("Dados invalidos. Tentativas restantes: " + (2 - i));
        }
        return null;
    }

    private static void cadastrarCliente() {
        String nome = lerTexto("Nome: ");
        String telefone = lerTexto("Telefone: ");
        String senha = lerTexto("Senha: ");

        Cliente cliente = new Cliente(0, nome, telefone, senha);

        String sql = String.format("INSERT INTO clientes (nome, telefone, senha) VALUES ('%s', '%s', '%s')",
                cliente.getNome(), cliente.getTelefone(), cliente.getSenha());
        banco.queryUpdate(sql);
        System.out.println("Cliente salvo: " + cliente.getNome());
    }

    private static void listarClientes() {
        try {
            ResultSet rs = banco.querySearch("SELECT * FROM clientes");
            boolean achou = false;
            while (rs != null && rs.next()) {
                achou = true;
                Cliente c = new Cliente(rs.getInt("id"), rs.getString("nome"), rs.getString("telefone"), rs.getString("senha"));
                System.out.println(c.toString());
            }
            if (!achou) {
                System.out.println("Nenhum cliente cadastrado.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar clientes.");
        }
    }

    private static void cadastrarMesa(int idRestaurante) {
        int numero = lerInt("Numero da Mesa: ");
        int capacidade = lerInt("Capacidade de Lugares: ");

        try {
            Mesa mesa = new Mesa(numero, idRestaurante, capacidade, "Disponivel");
            String sql = String.format(Locale.US,
                    "INSERT INTO mesas (numero, id_restaurante, capacidade, status) VALUES (%d, %d, %d, '%s')",
                    mesa.getNumero(), mesa.getIdRestaurante(), mesa.getCapacidade(), mesa.getStatus());
            banco.queryUpdate(sql);
            System.out.println("Mesa cadastrada com sucesso!");
        } catch (IllegalArgumentException e) {
            System.out.println("Erro de validacao: " + e.getMessage());
        }
    }

    private static void listarMesas() {
        try {
            ResultSet rs = banco.querySearch("SELECT * FROM mesas");
            boolean achou = false;
            while (rs != null && rs.next()) {
                achou = true;
                Mesa m = new Mesa(rs.getInt("numero"), rs.getInt("id_restaurante"), rs.getInt("capacidade"), rs.getString("status"));
                System.out.println("Mesa [" + m.getNumero() + "] | Capacidade: " + m.getCapacidade()
                        + " | Status: " + m.getStatus() + " | Disponivel: " + (m.isDisponivel() ? "Sim" : "Nao"));
            }
            if (!achou) {
                System.out.println("Nenhuma mesa cadastrada.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar mesas.");
        }
    }

    private static void criarReserva() {
        int idCli = lerInt("ID do Cliente: ");
        int numMesa = lerInt("Numero da Mesa: ");

        try {
            ResultSet rsCli = banco.querySearch("SELECT * FROM clientes WHERE id = " + idCli);
            if (rsCli == null || !rsCli.next()) {
                System.out.println("Cliente com ID " + idCli + " nao encontrado.");
                return;
            }

            ResultSet rsMesa = banco.querySearch("SELECT * FROM mesas WHERE numero = " + numMesa);
            if (rsMesa == null || !rsMesa.next()) {
                System.out.println("Mesa " + numMesa + " nao encontrada.");
                return;
            }

            Mesa mesa = new Mesa(rsMesa.getInt("numero"), rsMesa.getInt("id_restaurante"), rsMesa.getInt("capacidade"), rsMesa.getString("status"));
            if (!mesa.isDisponivel()) {
                System.out.println("Mesa indisponivel para reserva. Status atual: " + mesa.getStatus());
                return;
            }

            LocalDateTime dataHora = lerDataHora("Data e Hora (dd/MM/yyyy HH:mm): ");
            Reserva reserva = new Reserva(0, idCli, mesa.getNumero(), dataHora);
            reserva.confirmarReserva();

            String sqlReserva = String.format(Locale.US,
                    "INSERT INTO reservas (id_cliente, numero_mesa, data_hora, status_reserva) VALUES (%d, %d, '%s', '%s')",
                    reserva.getIdCliente(), reserva.getNumeroMesa(), reserva.getDataHora().format(formatter), reserva.getStatusReserva());
            banco.queryUpdate(sqlReserva);

            mesa.setStatus("Reservada");
            banco.queryUpdate("UPDATE mesas SET status = '" + mesa.getStatus() + "' WHERE numero = " + mesa.getNumero());

            System.out.println("Reserva realizada com sucesso!");
            System.out.println(reserva.toString());
        } catch (SQLException e) {
            System.out.println("Erro no banco ao registrar reserva.");
        }
    }

    private static void listarReservas() {
        try {
            ResultSet rs = banco.querySearch("SELECT * FROM reservas");
            boolean achou = false;
            while (rs != null && rs.next()) {
                achou = true;
                LocalDateTime dataHora;
                try {
                    dataHora = LocalDateTime.parse(rs.getString("data_hora"), formatter);
                } catch (Exception e) {
                    dataHora = LocalDateTime.now();
                }
                Reserva r = new Reserva(rs.getInt("id"), rs.getInt("id_cliente"), rs.getInt("numero_mesa"), dataHora);
                if ("Confirmada".equalsIgnoreCase(rs.getString("status_reserva"))) {
                    r.confirmarReserva();
                } else if ("Cancelada".equalsIgnoreCase(rs.getString("status_reserva"))) {
                    r.cancelarReserva();
                }
                System.out.println(r.toString());
            }
            if (!achou) {
                System.out.println("Nenhuma reserva encontrada.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar reservas.");
        }
    }

    private static void cadastrarItemMenu(int idRestaurante) {
        String nome = lerTexto("Nome do Prato/Bebida: ");
        double preco = lerDouble("Preco (R$): ");

        ItemMenu item = new ItemMenu(0, nome, preco);

        String sql = String.format(Locale.US,
                "INSERT INTO itens_menu (id_restaurante, nome, preco) VALUES (%d, '%s', %.2f)",
                idRestaurante, item.getNome(), item.getPreco());
        banco.queryUpdate(sql);
        System.out.println("Item adicionado ao cardapio: " + item.getNome());
    }

    private static void listarCardapio() {
        try {
            ResultSet rs = banco.querySearch("SELECT * FROM itens_menu");
            boolean achou = false;
            while (rs != null && rs.next()) {
                achou = true;
                ItemMenu item = new ItemMenu(rs.getInt("codigo"), rs.getString("nome"), rs.getDouble("preco"));
                System.out.println("Codigo [" + item.getCodigo() + "] " + item.getNome() + " - R$ " + String.format(Locale.US, "%.2f", item.getPreco()));
            }
            if (!achou) {
                System.out.println("Cardapio vazio.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar cardapio.");
        }
    }

    private static void registrarPedido() {
        int numMesa = lerInt("Numero da Mesa: ");

        try {
            ResultSet rsMesa = banco.querySearch("SELECT * FROM mesas WHERE numero = " + numMesa);
            if (rsMesa == null || !rsMesa.next()) {
                System.out.println("Mesa " + numMesa + " nao encontrada.");
                return;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao consultar mesa.");
            return;
        }

        Pedido pedido = new Pedido(0, numMesa);

        String sqlPedido = String.format(Locale.US,
                "INSERT INTO pedidos (numero_mesa, status_pedido, valor_total) VALUES (%d, '%s', %.2f)",
                pedido.getNumeroMesa(), pedido.getStatusPedido(), pedido.calcularTotal());
        banco.queryUpdate(sqlPedido);

        int idPedido = -1;
        try {
            ResultSet rsId = banco.querySearch("SELECT last_insert_rowid() AS id;");
            if (rsId != null && rsId.next()) {
                idPedido = rsId.getInt("id");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao identificar pedido gerado.");
            return;
        }

        int continuar = 1;
        while (continuar == 1) {
            int codItem = lerInt("Codigo do Item Menu: ");
            try {
                ResultSet rsItem = banco.querySearch("SELECT * FROM itens_menu WHERE codigo = " + codItem);
                if (rsItem != null && rsItem.next()) {
                    ItemMenu item = new ItemMenu(rsItem.getInt("codigo"), rsItem.getString("nome"), rsItem.getDouble("preco"));
                    pedido.adicionarItem(item);

                    banco.queryUpdate("INSERT OR IGNORE INTO pedido_itens (id_pedido, codigo_item) VALUES (" + idPedido + ", " + item.getCodigo() + ")");
                    System.out.println("Item adicionado: " + item.getNome() + " (R$ " + String.format(Locale.US, "%.2f", item.getPreco()) + ")");
                } else {
                    System.out.println("Item com codigo " + codItem + " nao encontrado no cardapio.");
                }
            } catch (SQLException e) {
                System.out.println("Erro ao buscar item.");
            }
            continuar = lerInt("Adicionar outro item? (1-Sim / 0-Nao): ");
        }

        double totalCalculado = pedido.calcularTotal();
        pedido.fecharPedido();

        String sqlUpdate = String.format(Locale.US,
                "UPDATE pedidos SET status_pedido = '%s', valor_total = %.2f WHERE id = %d",
                pedido.getStatusPedido(), totalCalculado, idPedido);
        banco.queryUpdate(sqlUpdate);

        System.out.println("Pedido #" + idPedido + " consolidado!");
        System.out.println("Status: " + pedido.getStatusPedido() + " | Total Calculado: R$ " + String.format(Locale.US, "%.2f", totalCalculado));
    }

    private static void listarPedidos() {
        try {
            ResultSet rs = banco.querySearch("SELECT * FROM pedidos");
            boolean achou = false;
            while (rs != null && rs.next()) {
                achou = true;
                int idPedido = rs.getInt("id");
                int numMesa = rs.getInt("numero_mesa");
                String status = rs.getString("status_pedido");

                Pedido pedido = new Pedido(idPedido, numMesa);
                pedido.setStatusPedido(status);

                ResultSet rsItens = banco.querySearch("SELECT i.codigo, i.nome, i.preco FROM itens_menu i "
                        + "INNER JOIN pedido_itens pi ON i.codigo = pi.codigo_item "
                        + "WHERE pi.id_pedido = " + idPedido);
                while (rsItens != null && rsItens.next()) {
                    ItemMenu item = new ItemMenu(rsItens.getInt("codigo"), rsItens.getString("nome"), rsItens.getDouble("preco"));
                    pedido.adicionarItem(item);
                }

                System.out.println("Pedido #" + pedido.getId() + " | Mesa: " + pedido.getNumeroMesa()
                        + " | Status: " + pedido.getStatusPedido() + " | Total Comanda: R$ " + String.format(Locale.US, "%.2f", pedido.calcularTotal()));

                for (ItemMenu item : pedido.getItens()) {
                    System.out.println("   -> Item [" + item.getCodigo() + "]: " + item.getNome() + " - R$ " + String.format(Locale.US, "%.2f", item.getPreco()));
                }
            }
            if (!achou) {
                System.out.println("Nenhum pedido registrado.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar pedidos.");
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

    private static LocalDateTime lerDataHora(String msg) {
        while (true) {
            System.out.print(msg);
            String entrada = sc.nextLine().trim();
            if (entrada.isEmpty()) {
                return LocalDateTime.now();
            }
            try {
                return LocalDateTime.parse(entrada, formatter);
            } catch (DateTimeParseException e) {
                System.out.println("Formato invalido. Use dd/MM/yyyy HH:mm (Ex: 30/11/2026 19:30) ou pressione Enter para data atual.");
            }
        }
    }
}
