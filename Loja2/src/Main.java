import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        AvesDAO avesDAO = new AvesDAO();
        CompraDAO compraDAO = new CompraDAO();

        int opcao;

        do {
            System.out.println("\n=== Sistema Criador de AVES ===");
            System.out.println("(1) - Cadastrar ave");
            System.out.println("(2) - Listar aves");
            System.out.println("(3) - Vender ave");
            System.out.println("(4) - Resumo do estoque (quantidade e valor)");
            System.out.println("(5) - Registrar compra");
            System.out.println("(6) - Sair");
            System.out.print("Escolha uma opção: ");

            opcao = sc.nextInt();
            sc.nextLine(); // limpar buffer

            switch (opcao) {
                case 1:
                    cadastrarAve(sc, avesDAO);
                    break;

                case 2:
                    listarAves(avesDAO);
                    break;

                case 3:
                    venderAve(sc, avesDAO);
                    break;

                case 4:
                    mostrarResumoEstoque(avesDAO);
                    break;

                case 5:
                    registrarCompra(sc, compraDAO);
                    break;

                case 6:
                    System.out.println("Saindo do sistema...");
                    break;

                default:
                    System.out.println("⚠ Opção inválida!");
            }

        } while (opcao != 6);

        sc.close();
    }

    // ---------------------------------------------------------
    private static void cadastrarAve(Scanner sc, AvesDAO dao) {
        System.out.println("\n--- Cadastro de Ave ---");

        System.out.print("Nome da ave: ");
        String nome = sc.nextLine();

        System.out.print("Maturidade: ");
        String maturidade = sc.nextLine();

        System.out.print("Preço: ");
        double preco = sc.nextDouble();

        System.out.print("Quantidade: ");
        int quantidade = sc.nextInt();

        Aves nova = new Aves(0, nome, maturidade, preco, quantidade);

        int codigoGerado = dao.inserir(nova);

        if (codigoGerado > 0) {
            System.out.println("✔ Ave cadastrada com sucesso!");
            System.out.println("Código gerado automaticamente: " + codigoGerado);
        } else {
            System.out.println("❌ Erro ao cadastrar ave.");
        }
    }

    // ---------------------------------------------------------
    private static void listarAves(AvesDAO dao) {
        System.out.println("\n--- Lista de Aves ---");

        List<Aves> lista = dao.listarTodas();

        if (lista.isEmpty()) {
            System.out.println("Nenhuma ave cadastrada.");
            return;
        }

        for (Aves a : lista) {
            System.out.println(a);
        }
    }

    // ---------------------------------------------------------
    private static void venderAve(Scanner sc, AvesDAO dao) {
        System.out.println("\n--- Venda de Ave ---");

        System.out.print("Informe o código da ave para vender: ");
        int cod = sc.nextInt();

        Aves a = dao.buscarPorCodigo(cod);

        if (a == null) {
            System.out.println("⚠ Ave não encontrada!");
            return;
        }

        System.out.println("Ave selecionada: " + a.getNome() +
                " | Preço: R$ " + a.getPreco() +
                " | Estoque: " + a.getQuantidade());

        System.out.print("Quantidade a vender: ");
        int qtd = sc.nextInt();

        if (qtd <= 0 || qtd > a.getQuantidade()) {
            System.out.println("⚠ Quantidade inválida ou insuficiente!");
            return;
        }

        double total = qtd * a.getPreco();
        int novoEstoque = a.getQuantidade() - qtd;

        if (!dao.atualizarQuantidade(a.getCodigo(), novoEstoque)) {
            System.out.println("❌ Erro ao atualizar estoque!");
            return;
        }

        dao.registrarReceita(a.getCodigo(), qtd, total);

        System.out.println("✔ Venda realizada! Total: R$ " + total);
    }

    // ---------------------------------------------------------
    private static void registrarCompra(Scanner sc, CompraDAO dao) {
        System.out.println("\n==== Registro de Compra ====");

        System.out.print("Código da despesa (DES_CODIGO): ");
        int desCodigo = sc.nextInt();

        System.out.print("Código da ave (AVE_CODIGO): ");
        int aveCodigo = sc.nextInt();

        Compra compra = new Compra(desCodigo, aveCodigo);

        int id = dao.inserir(compra);

        if (id > 0) {
            System.out.println("✔ Compra registrada com sucesso! Código: " + id);
        } else {
            System.out.println("❌ Erro ao registrar compra.");
        }
    }

    // ---------------------------------------------------------
    private static void mostrarResumoEstoque(AvesDAO dao) {
        System.out.println("\n--- Resumo do Estoque ---");

        int totalQtde = dao.calcularQuantidadeTotal();
        double totalValor = dao.calcularValorTotal();

        System.out.println("Quantidade total de aves: " + totalQtde);
        System.out.println("Valor total em aves: R$ " + String.format("%.2f", totalValor));
    }
}
