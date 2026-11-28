# ReservaJa

Sistema de Gestão de Mesas, Reservas e Pedidos para restaurantes desenvolvido em Java, aplicando os conceitos de Programação Orientada a Objetos (POO) e persistência em banco de dados SQLite.

## 🔥 Introdução

O **ReservaJa** foi projetado para modernizar e organizar a rotina operacional de restaurantes, substituindo controles manuais em papel por uma gestão centralizada via console.

### 🎯 Objetivos
- Organizar o atendimento e evitar falhas no agendamento de mesas.
- Permitir que a equipe do restaurante acompanhe o status do salão (mesas disponíveis, reservadas ou ocupadas) de forma rápida e precisa.
- Integrar o controle de mesas ao lançamento de pedidos e ao cálculo automático de comandas.

### 🚀 Funcionalidades Principais
- **Autenticação e Acesso:** Login de acesso para o **Restaurante** validado diretamente no banco de dados SQLite.
- **Gestão de Clientes e Mesas:** Cadastro e listagem de clientes e monitoramento da capacidade e disponibilidade de cada mesa vinculada ao restaurante.
- **Agendamento de Reservas:** Marcação de data e hora vinculando cliente e mesa, atualizando automaticamente o status da mesa para reservada.
- **Cardápio e Pedidos:** Gerenciamento de itens do menu por restaurante, lançamento de múltiplos itens na comanda da mesa e cálculo automático do valor total do pedido.

### 🧱 Arquitetura do Sistema
O projeto está estruturado em 6 classes principais de domínio, além da camada de persistência (`database.Banco`):
- `Restaurante`: Gerencia os dados do estabelecimento, acesso via senha, suas mesas e os itens do cardápio.
- `Cliente`: Armazena os dados de identificação, telefone e senha dos clientes.
- `Mesa`: Controla a numeração, capacidade, vínculo com o restaurante e status atual no salão.
- `Reserva`: Associa um cliente a uma mesa em uma data e horário específicos.
- `Pedido`: Gerencia o consumo de uma mesa, agregando uma lista de itens do menu e calculando o valor total.
- `ItemMenu`: Representa os produtos oferecidos no cardápio de um restaurante.
