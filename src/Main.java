import database.Banco;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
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
            Restaurante r = Restaurante.autenticar(banco, user, pass);
            if (r != null) {
                System.out.println("Login realizado!");
                return r;
            }
            System.out.println("Dados invalidos. Tentativas restantes: " + (2 - i));
        }
        return null;
    }

    private static void cadastrarCliente() {
        String nome = lerTexto("Nome: ");
        String telefone = lerTexto("Telefone: ");
        String senha = lerTexto("Senha: ");

        Cliente cliente = new Cliente(nome, telefone, senha);
        if (cliente.cadastrar(banco)) {
            System.out.println("Cliente salvo: " + cliente.getNome());
        } else {
            System.out.println("Nao foi possivel cadastrar o cliente.");
        }
    }

    private static void listarClientes() {
        List<Cliente> clientes = Cliente.listar(banco);
        if (clientes.isEmpty()) {
            System.out.println("Nenhum cliente cadastrado.");
            return;
        }
        for (Cliente c : clientes) {
            System.out.println(c.toString());
        }
    }

    private static void cadastrarMesa(int idRestaurante) {
        int numero = lerInt("Numero da Mesa: ");
        int capacidade = lerInt("Capacidade de Lugares: ");

        try {
            Mesa mesa = new Mesa(numero, idRestaurante, capacidade, "Disponivel");
            if (mesa.cadastrar(banco)) {
                System.out.println("Mesa cadastrada com sucesso!");
            } else {
                System.out.println("Nao foi possivel cadastrar a mesa (numero pode estar duplicado).");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Erro de validacao: " + e.getMessage());
        }
    }

    private static void listarMesas() {
        List<Mesa> mesas = Mesa.listar(banco);
        if (mesas.isEmpty()) {
            System.out.println("Nenhuma mesa cadastrada.");
            return;
        }
        for (Mesa m : mesas) {
            System.out.println(m.toString());
        }
    }

    private static void criarReserva() {
        int idCli = lerInt("ID do Cliente: ");
        int numMesa = lerInt("Numero da Mesa: ");

        Cliente cliente = Cliente.buscarPorId(banco, idCli);
        if (cliente == null) {
            System.out.println("Cliente com ID " + idCli + " nao encontrado.");
            return;
        }

        Mesa mesa = Mesa.buscarPorNumero(banco, numMesa);
        if (mesa == null) {
            System.out.println("Mesa " + numMesa + " nao encontrada.");
            return;
        }

        if (!mesa.isDisponivel()) {
            System.out.println("Mesa indisponivel para reserva. Status atual: " + mesa.getStatus());
            return;
        }

        LocalDateTime dataHora = lerDataHora("Data e Hora (dd/MM/yyyy HH:mm): ");
        Reserva reserva = new Reserva(idCli, numMesa, dataHora);

        if (reserva.cadastrar(banco)) {
            System.out.println("Reserva realizada com sucesso!");
            System.out.println(reserva.toString());
        } else {
            System.out.println("Falha ao registrar reserva no banco.");
        }
    }

    private static void listarReservas() {
        List<Reserva> reservas = Reserva.listar(banco);
        if (reservas.isEmpty()) {
            System.out.println("Nenhuma reserva encontrada.");
            return;
        }
        for (Reserva r : reservas) {
            System.out.println(r.toString());
        }
    }

    private static void cadastrarItemMenu(int idRestaurante) {
        String nome = lerTexto("Nome do Prato/Bebida: ");
        double preco = lerDouble("Preco (R$): ");

        ItemMenu item = new ItemMenu(nome, preco, idRestaurante);
        if (item.cadastrar(banco)) {
            System.out.println("Item adicionado ao cardapio: " + item.getNome());
        } else {
            System.out.println("Falha ao cadastrar item.");
        }
    }

    private static void listarCardapio() {
        List<ItemMenu> cardapio = ItemMenu.listar(banco);
        if (cardapio.isEmpty()) {
            System.out.println("Cardapio vazio.");
            return;
        }
        for (ItemMenu item : cardapio) {
            System.out.println(item.toString());
        }
    }

    private static void registrarPedido() {
        int numMesa = lerInt("Numero da Mesa: ");

        Mesa mesa = Mesa.buscarPorNumero(banco, numMesa);
        if (mesa == null) {
            System.out.println("Mesa " + numMesa + " nao encontrada.");
            return;
        }

        Pedido pedido = new Pedido(numMesa);
        if (!pedido.abrir(banco)) {
            System.out.println("Falha ao abrir comanda no banco.");
            return;
        }

        int continuar = 1;
        while (continuar == 1) {
            int codItem = lerInt("Codigo do Item Menu: ");
            ItemMenu item = ItemMenu.buscarPorCodigo(banco, codItem);
            if (item != null) {
                pedido.adicionarItemComBanco(banco, item);
                System.out.println("Adicionado: " + item.getNome() + " (R$ " + String.format(Locale.US, "%.2f", item.getPreco()) + ")");
            } else {
                System.out.println("Item com codigo " + codItem + " nao encontrado no cardapio.");
            }
            continuar = lerInt("Adicionar outro item? (1-Sim / 0-Nao): ");
        }

        pedido.fecharEAtualizar(banco);
        System.out.println("Pedido consolidado com sucesso!");
        System.out.println(pedido.toString());
    }

    private static void listarPedidos() {
        List<Pedido> pedidos = Pedido.listar(banco);
        if (pedidos.isEmpty()) {
            System.out.println("Nenhum pedido registrado.");
            return;
        }
        for (Pedido p : pedidos) {
            System.out.println(p.toString());
            for (ItemMenu item : p.getItens()) {
                System.out.println("   -> Item [" + item.getCodigo() + "]: " + item.getNome() + " - R$ " + String.format(Locale.US, "%.2f", item.getPreco()));
            }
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
