import java.io.File;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.util.Scanner;

public class App {

    /** Nome do arquivo de dados. O arquivo deve estar localizado na raiz do projeto */
    static String nomeArquivoDados;

    /** Scanner para leitura de dados do teclado */
    static Scanner teclado;

    /** Vetor de produtos cadastrados */
    static Produto[] produtosCadastrados;

    /** Quantidade de produtos cadastrados atualmente no vetor */
    static int quantosProdutos = 0;

    /** Pilha de pedidos */
    static Pilha<Pedido> pilhaPedidos = new Pilha<>();

    // Pilha de produtos */
    static Pilha<ItemDePedido> pilhaProdutos = new Pilha<>();

    /** Fila de pedidos */
    static Fila<Pedido> filaPedidos = new Fila<>();

    /** Pedido mais recente */
    static Pedido pedidoMaisRecente = null;

    static void limparTela() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    /** Gera um efeito de pausa na CLI. Espera por um enter para continuar */
    static void pausa() {
        System.out.println("Digite enter para continuar...");
        teclado.nextLine();
    }

    /** Cabeçalho principal da CLI do sistema */
    static void cabecalho() {
        System.out.println("AEDs II COMÉRCIO DE COISINHAS");
        System.out.println("=============================");
    }

    static <T extends Number> T lerOpcao(String mensagem, Class<T> classe) {
        T valor;

        System.out.println(mensagem);
        try {
            valor = classe
                .getConstructor(String.class)
                .newInstance(teclado.nextLine());
        } catch (
            InstantiationException
            | IllegalAccessException
            | IllegalArgumentException
            | InvocationTargetException
            | NoSuchMethodException
            | SecurityException e
        ) {
            return null;
        }
        return valor;
    }

    /** Imprime o menu principal, lê a opção do usuário e a retorna (int).
     * @return Um inteiro com a opção do usuário.
     */
    static int menu() {
        cabecalho();
        System.out.println("1 - Listar todos os produtos");
        System.out.println("2 - Procurar por um produto, por código");
        System.out.println("3 - Procurar por um produto, por nome");
        System.out.println("4 - Iniciar novo pedido");
        System.out.println("5 - Fechar pedido");
        System.out.println("6 - Listar produtos dos pedidos mais recentes");
        System.out.println("0 - Sair");
        System.out.print("Digite sua opção: ");
        return Integer.parseInt(teclado.nextLine());
    }

    /**
     * Lê os dados de um arquivo-texto e retorna um vetor de produtos. Arquivo-texto no formato
     * N  (quantidade de produtos) <br/>
     * tipo;descrição;preçoDeCusto;margemDeLucro;[dataDeValidade] <br/>
     * Deve haver uma linha para cada um dos produtos. Retorna um vetor vazio em caso de problemas com o arquivo.
     * @param nomeArquivoDados Nome do arquivo de dados a ser aberto.
     * @return Um vetor com os produtos carregados, ou vazio em caso de problemas de leitura.
     */
    static Produto[] lerProdutos(String nomeArquivoDados) {
        Scanner arquivo = null;
        int numProdutos;
        String linha;
        Produto produto;
        Produto[] produtosCadastrados;

        try {
            arquivo = new Scanner(
                new File(nomeArquivoDados),
                Charset.forName("UTF-8")
            );

            numProdutos = Integer.parseInt(arquivo.nextLine());
            produtosCadastrados = new Produto[numProdutos];

            for (int i = 0; i < numProdutos; i++) {
                linha = arquivo.nextLine();
                produto = Produto.criarDoTexto(linha);
                produtosCadastrados[i] = produto;
            }
            quantosProdutos = numProdutos;
        } catch (IOException excecaoArquivo) {
            produtosCadastrados = null;
        } finally {
            arquivo.close();
        }

        return produtosCadastrados;
    }

    /** Localiza um produto no vetor de produtos cadastrados, a partir do código de produto informado pelo usuário, e o retorna.
     *  Em caso de não encontrar o produto, retorna null
     */
    static Produto localizarProduto() {
        Produto produto = null;
        Boolean localizado = false;

        cabecalho();
        System.out.println("Localizando um produto...");
        int idProduto = lerOpcao(
            "Digite o código identificador do produto desejado: ",
            Integer.class
        );
        for (int i = 0; (i < quantosProdutos && !localizado); i++) {
            if (produtosCadastrados[i].hashCode() == idProduto) {
                produto = produtosCadastrados[i];
                localizado = true;
            }
        }

        return produto;
    }

    /** Localiza um produto no vetor de produtos cadastrados, a partir do nome de produto informado pelo usuário, e o retorna.
     *  A busca não é sensível ao caso. Em caso de não encontrar o produto, retorna null
     *  @return O produto encontrado ou null, caso o produto não tenha sido localizado no vetor de produtos cadastrados.
     */
    static Produto localizarProdutoDescricao() {
        Produto produto = null;
        Boolean localizado = false;
        String descricao;

        cabecalho();
        System.out.println("Localizando um produto...");
        System.out.println("Digite o nome ou a descrição do produto desejado:");
        descricao = teclado.nextLine();
        for (int i = 0; (i < quantosProdutos && !localizado); i++) {
            if (produtosCadastrados[i].descricao.equals(descricao)) {
                produto = produtosCadastrados[i];
                localizado = true;
            }
        }

        return produto;
    }

    private static void mostrarProduto(Produto produto) {
        cabecalho();
        String mensagem = "Dados inválidos para o produto!";

        if (produto != null) {
            mensagem = String.format("Dados do produto:\n%s", produto);
        }

        System.out.println(mensagem);
    }

    /** Lista todos os produtos cadastrados, numerados, um por linha */
    static void listarTodosOsProdutos() {
        cabecalho();
        System.out.println("\nPRODUTOS CADASTRADOS:");
        for (int i = 0; i < quantosProdutos; i++) {
            System.out.println(
                String.format(
                    "%02d - %s",
                    (i + 1),
                    produtosCadastrados[i].toString()
                )
            );
        }
    }

    /**
     * Inicia um novo pedido.
     * Permite ao usuário escolher e incluir produtos no pedido.
     * @return O novo pedido
     */
    public static Pedido iniciarPedido() {
        int formaPagamento = lerOpcao(
            "Digite a forma de pagamento do pedido, sendo 1 para pagamento à vista e 2 para pagamento a prazo",
            Integer.class
        );
        Pedido pedido = new Pedido(LocalDate.now(), formaPagamento);
        Produto produto;
        int numProdutos;
        int quantidade;

        listarTodosOsProdutos();
        System.out.println("Incluindo produtos no pedido...");
        numProdutos = lerOpcao(
            "Quantos produtos serão incluídos no pedido?",
            Integer.class
        );
        for (int i = 0; i < numProdutos; i++) {
            produto = localizarProdutoDescricao();
            if (produto == null) {
                System.out.println("Produto não encontrado");
                i--;
            } else {
                quantidade = lerOpcao(
                    "Quantos itens desse produto serão incluídos no pedido?",
                    Integer.class
                );
                pedido.incluirProduto(produto, quantidade);
            }
        }

        return pedido;
    }

    /**
     * Salva os dados de um pedido em um arquivo-texto.
     * @param pedido O pedido que deve ser salvo no arquivo.
     */
    /**
     * Salva os dados de um pedido em formato CSV (separado por ponto e vírgula).
     */
    static void salvarPedido(Pedido pedido) {
        if (pedido == null) {
            return;
        }

        try {
            java.io.FileWriter arquivoGravacao = new java.io.FileWriter(
                "pedidos.txt",
                true
            );
            java.io.PrintWriter gravador = new java.io.PrintWriter(
                arquivoGravacao
            );

            // Formato: Data;FormaPagamento;QuantItens;Produto1;Qtd1;Produto2;Qtd2...
            StringBuilder linha = new StringBuilder();
            linha.append(pedido.getDataPedido().toString()).append(";");
            linha.append(pedido.getFormaDePagamento()).append(";");
            linha.append(pedido.getQuantItensDePedido());

            for (int i = 0; i < pedido.getQuantItensDePedido(); i++) {
                ItemDePedido item = pedido.getItensDoPedido()[i];
                linha.append(";").append(item.getProduto().descricao);
                linha.append(";").append(item.getQuantidade());
            }

            gravador.println(linha.toString());

            gravador.close();
            arquivoGravacao.close();
        } catch (IOException excecaoArquivo) {
            System.out.println(
                "Erro ao gravar em pedidos.txt: " + excecaoArquivo.getMessage()
            );
        }
    }

    /**
     * Método auxiliar para localizar um produto pelo nome via parâmetro,
     * sem depender do Scanner de teclado.
     */
    static Produto localizarProdutoPorNome(String descricao) {
        for (int i = 0; i < quantosProdutos; i++) {
            if (produtosCadastrados[i].descricao.equals(descricao)) {
                return produtosCadastrados[i];
            }
        }
        return null;
    }

    /**
     * Lê o arquivo de pedidos estruturado, recria os objetos e os enfileira.
     */
    static void carregarPedidosParaFila() {
        java.io.File arquivo = new java.io.File("pedidos.txt");
        if (!arquivo.exists()) {
            System.out.println(
                "Nenhum arquivo de pedidos encontrado para carregar."
            );
            return;
        }

        try {
            Scanner leitor = new Scanner(arquivo, Charset.forName("UTF-8"));
            int contagem = 0;

            while (leitor.hasNextLine()) {
                String linha = leitor.nextLine();
                if (linha.trim().isEmpty()) continue;

                String[] dados = linha.split(";");

                // Extrai os dados básicos do pedido
                LocalDate dataPedido = LocalDate.parse(dados[0]);
                int formaPagamento = Integer.parseInt(dados[1]);
                int quantItens = Integer.parseInt(dados[2]);

                Pedido pedidoCarregado = new Pedido(dataPedido, formaPagamento);

                // A partir do índice 3, os dados alternam entre Nome do Produto e Quantidade
                int indiceAtual = 3;
                for (int i = 0; i < quantItens; i++) {
                    String descProduto = dados[indiceAtual++];
                    int qtd = Integer.parseInt(dados[indiceAtual++]);

                    Produto produto = localizarProdutoPorNome(descProduto);
                    if (produto != null) {
                        pedidoCarregado.incluirProduto(produto, qtd);
                    }
                }

                // Enfileira o pedido já recriado com todos os itens
                filaPedidos.enfileirar(pedidoCarregado);
                contagem++;
            }
            leitor.close();
            System.out.println(
                contagem +
                    " pedido(s) anterior(es) carregado(s) para a fila com sucesso!\n"
            );
        } catch (IOException excecaoArquivo) {
            System.out.println(
                "Erro ao ler o arquivo de pedidos: " +
                    excecaoArquivo.getMessage()
            );
        }
    }

    /**
     * Finaliza um pedido, momento no qual ele deve ser armazenado em uma pilha de pedidos.
     * @param pedido O pedido que deve ser finalizado.
     */
    public static void finalizarPedido(Pedido pedido) {
        pedidoMaisRecente = pedido;
        for (int i = 0; i < pedidoMaisRecente.getQuantItensDePedido(); i++) {
            ItemDePedido itemAtual = pedidoMaisRecente.getItensDoPedido()[i];
            pilhaProdutos.empilhar(itemAtual);
            System.out.println(
                "Produto de teste na pilha: " +
                    pilhaProdutos.consultarTopo() +
                    "\n"
            );
        }
        filaPedidos.enfileirar(pedidoMaisRecente);
        salvarPedido(pedidoMaisRecente);
        System.out.println(
            "Pedido finalizado e armazenado na pilha de pedidos." +
                filaPedidos.consultarPrimeiro() +
                "\n"
        );
    }

    public static void testarFila() {
        String nome = "isaias";
        Fila<Character> filaTeste = new Fila<>();
        for (int i = 0; i < nome.length(); i++) {
            if (nome.charAt(i) == 'i') {
                filaTeste.enfileirar(nome.charAt(i));
            }
        }
        filaTeste.imprimir();
    }

    public static void listarProdutosPedidosRecentes() {
        if (pilhaProdutos.consultarTopo() != null) {
            System.out.println("Produtos do pedido mais recente: " + "\n");
            for (int i = 0; i < pilhaProdutos.getTamanho(); i++) {
                System.out.println(pilhaProdutos.consultarCelula(i) + "\n");
            }
        }
    }

    public static void listarFila() {
        filaPedidos.imprimir();
    }

    public static void main(String[] args) {
        teclado = new Scanner(System.in, Charset.forName("UTF-8"));

        nomeArquivoDados = "produtos.txt";
        produtosCadastrados = lerProdutos(nomeArquivoDados);

        carregarPedidosParaFila();
        Pedido pedido = null;

        int opcao = -1;

        do {
            opcao = menu();
            switch (opcao) {
                case 1 -> listarTodosOsProdutos();
                case 2 -> mostrarProduto(localizarProduto());
                case 3 -> mostrarProduto(localizarProdutoDescricao());
                case 4 -> pedido = iniciarPedido();
                case 5 -> finalizarPedido(pedido);
                case 6 -> listarProdutosPedidosRecentes();
                case 7 -> listarFila();
            }
            pausa();
        } while (opcao != 0);

        teclado.close();
    }
}
