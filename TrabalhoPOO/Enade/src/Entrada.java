import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.List;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;
import java.io.IOException;
import java.nio.file.Path;

import dao.DAO;
import model.Sistema;
import model.Area;
import model.Curso;
import model.Aluno;
import model.AlunoConcluinte;
import model.AlunoIngressante;

/**
 * Classe com as rotinas de entrada e saída do projeto
 * @author Hilario Seibel Junior, Elisa de Jesus e Julia Almeida
 */
public class Entrada {
    static final Path path = Path.of(System.getProperty("enade.bd", "BD.txt"));

    /**
     * Se houver um arquivo input.txt na pasta em que o projeto está sendo executado,
     * define que o Scanner vai ler deste arquivo e não do teclado.
     * Se o arquivo não existir, define que o Scanner vai ler da entrada padrão (teclado)
     * NÃO ALTERE O ESTE CODIGO!!!!
     * @return Um objeto da classe Scanner de onde a entrada será lida
     */
    public static Scanner abrirEntrada() {
        Scanner input = null;
        try {
            // Se houver um arquivo input.txt, o Scanner vai ler dele.
            input = new Scanner(new FileInputStream("input.txt")).useLocale(Locale.US);
        } catch (FileNotFoundException e) {
            // Caso contrário, vai ler do teclado.
            // Locale.US para que o Java sempre leia double com "pontos" ao invés de "vírgulas"
            input = new Scanner(System.in).useLocale(Locale.US);
        }
        finally {
            return input;
        }
    }

    /**
     * Fecha o Scanner antes de sair do programa.
     * @param input: Um objeto da classe Scanner de onde a entrada está sendo lida
     */
    public static void fecharEntrada(Scanner input) {
        input.close();
    }

    /**
     * Faz a leitura de uma linha inteira
     * @param msg: Mensagem que será exibida ao usuário
     * @param input: Um objeto da classe Scanner de onde a entrada está sendo lida
     * @return Uma String contendo a linha que foi lida
     */
    public static String lerLinha(String msg, Scanner input) {
        // Imprime uma mensagem ao usuário, lê uma e retorna esta linha
        System.out.print(msg);
        String linha = input.nextLine();
        return linha;
    }

    /**
     * Faz a leitura de um número inteiro
     * @param msg: Mensagem que será exibida ao usuário
     * @param input: Um objeto da classe Scanner de onde a entrada está sendo lida
     * @return O número digitado pelo usuário convertido para int
     */
    public static int lerInteiro(String msg, Scanner input) {
        // Imprime uma mensagem ao usuário, lê uma linha contendo um inteiro e retorna este inteiro
        String linha = Entrada.lerLinha(msg, input);
        return Integer.parseInt(linha);
    }

    /**
     * Faz a leitura de um double
     * @param msg: Mensagem que será exibida ao usuário
     * @param input: Um objeto da classe Scanner de onde a entrada está sendo lida
     * @return O número digitado pelo usuário convertido para double
     */
    private static double lerDouble(String msg, Scanner input) {
        // Imprime uma mensagem ao usuário, lê uma linha contendo um double e retorna este double
        String linha = Entrada.lerLinha(msg, input);
        return Double.parseDouble(linha);
    }

    /**
     * Imprime o menu principal, lê a opção escolhida pelo usuário e retorna a opção selecionada.
     * @return Inteiro contendo a opção escolhida pelo usuário
     */
    public static int menu(Scanner input) {
        // Imprime o menu principal, lê a opção escolhida pelo usuário e retorna a opção selecionada.
        String msg = "Escolha uma opção:\n" +
                "1) Cadastro\n" +
                "2) Relatórios\n" +
                "0) Sair\n";

        return lerOpcaoMenu(msg, input, 2, "Opção inválida. Digite 0, 1 ou 2.");
    }

    private static int lerOpcaoMenu(String msg, Scanner input, int maximo, String mensagemInvalida) {
        while (true) {
            String linha = Entrada.lerLinha(msg, input).strip();

            if (linha.isEmpty()) {
                System.out.println("Escolha uma das opções listadas:");
                continue;
            }

            try {
                int op = Integer.parseInt(linha);

                if (op >= 0 && op <= maximo) {
                    return op;
                }

                System.out.println(mensagemInvalida);
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    public static void menuRelatorios(Sistema s, Scanner input) {
        String msg = "1) Listar Resultados por Conceito\n"
                + "2) Listar Resultados por Área\n"
                + "3) Listar Alunos Irregulares\n"
                + "0) Voltar\n";

        while (true) {
            int op = lerOpcaoMenu(msg, input, 3, "Opção inválida. Digite um número de 0 a 3.");
            try {
                switch (op) {
                    case 1:
                        Entrada.relatorioPorConceito(s, input);
                        break;
                    case 2:
                        Entrada.relatorioPorArea(s, input);
                        break;
                    case 3:
                        Entrada.relatorioAlunosIrregulares(s);
                        break;
                }
                return;
            } catch (NumberFormatException e) {
                System.out.println("Digite um conceito inteiro de 1 a 5.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public static void menuCadastro(Sistema s, Scanner input) {
        String msg = "Escolha uma opção:\n" +
                "1) Cadastrar Área\n" +
                "2) Cadastrar Curso\n" +
                "3) Cadastrar Aluno Ingressante\n" +
                "4) Cadastrar Aluno Concluinte\n" +
                "5) Cadastrar Resposta de Questionário\n" +
                "6) Cadastrar Resultado de Prova\n" +
                "0) Voltar\n";

        while (true) {
            int op = lerOpcaoMenu(msg, input, 6, "Opção inválida. Digite um número de 0 a 6.");
            try {
                switch (op) {
                    case 1:
                        Entrada.cadArea(s, input);
                        break;
                    case 2:
                        Entrada.cadCurso(s, input);
                        break;
                    case 3:
                        Entrada.cadIngressante(s, input);
                        break;
                    case 4:
                        Entrada.cadConcluinte(s, input);
                        break;
                    case 5:
                        Entrada.cadResposta(s, input);
                        break;
                    case 6:
                        Entrada.cadProva(s, input);
                        break;
                }
                return;
            } catch (IOException e) {
                System.err.println("Erro ao salvar dados: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    //MÉTODOS DE CADASTRO

    public static void cadArea(Sistema s, Scanner input) throws IOException {
        String nome = Entrada.lerLinha("Digite o nome da área: ", input).strip();
        String codigo = Entrada.lerLinha("Digite o código da área: ", input).strip();

        if (nome.isEmpty()) {
            throw new IllegalArgumentException("O nome da área é obrigatório.");
        }
        if (codigo.isEmpty()) {
            throw new IllegalArgumentException("O código da área é obrigatório.");
        }
        if (nome.contains(";") || codigo.contains(";")) {
            throw new IllegalArgumentException("O nome e o código da área não podem conter ponto e vírgula.");
        }
        if (s.buscarAreaPorCodigo(codigo) != null) {
            throw new IllegalArgumentException("Código de área já cadastrado: " + codigo);
        }

        Area area = new Area(nome, codigo);
        s.cadastrarArea(area);
        salvarOuDesfazer(s, () -> s.removerArea(area));
        System.out.println("Área cadastrada com sucesso!");
    }

    public static void listarAreas(List<Area> areas){
        System.out.println("Áreas cadastradas:");
        for(Area area : areas){
            System.out.println(area.getNome() + " (" + area.getCodigo() + ")");
        }
    }


    public static void cadCurso(Sistema s, Scanner input) throws IOException {
        String nome = Entrada.lerLinha("Digite o nome do curso: ", input).strip();
        String codigo = Entrada.lerLinha("Digite o código do curso: ", input).strip();

        List<Area> areas = s.getAreas();
        Entrada.listarAreas(areas);

        String codigoArea = Entrada.lerLinha("Digite o código da área do curso: ", input).strip();

        if (nome.isEmpty()) {
            throw new IllegalArgumentException("O nome do curso é obrigatório.");
        }
        if (codigo.isEmpty()) {
            throw new IllegalArgumentException("O código do curso é obrigatório.");
        }
        if (nome.contains(";") || codigo.contains(";")) {
            throw new IllegalArgumentException("O nome e o código do curso não podem conter ponto e vírgula.");
        }
        if (s.buscarCursoPorCodigo(codigo) != null) {
            throw new IllegalArgumentException("Código de curso já cadastrado: " + codigo);
        }
        if (codigoArea.isEmpty()) {
            throw new IllegalArgumentException("O código da área é obrigatório.");
        }
        Area area = s.buscarAreaPorCodigo(codigoArea);
        if (area == null) {
            throw new IllegalArgumentException("Área não encontrada: " + codigoArea);
        }

        Curso curso = new Curso(nome, codigo);

        s.cadastrarCurso(curso, area);
        salvarOuDesfazer(s, () -> s.removerCurso(curso, area));
        System.out.println("Curso cadastrado com sucesso!");
    }

    public static void listarCursos(List<Curso> cursos){
        System.out.println("Cursos cadastrados:");
        for (Curso curso : cursos) {
            System.out.println(curso.getNome() + " (" + curso.getCodigo() + ")");
        }
    }

    public static void cadIngressante(Sistema s, Scanner input) throws IOException {
        String nome = Entrada.lerLinha("Digite o nome do ingressante: ", input).strip();
        String matricula = Entrada.lerLinha("Digite a matrícula do ingressante: ", input).strip();
        int semestre = Integer.parseInt(Entrada.lerLinha("Digite o semestre de ingresso: ", input).strip());

        Entrada.listarCursos(s.getCursos());
        String codigo = Entrada.lerLinha("Digite o código do curso do aluno: ", input).strip();
        Curso curso = validarCadastroAluno(s, nome, matricula, codigo);

        AlunoIngressante ingressante = new AlunoIngressante(nome, matricula, semestre);
        s.cadastrarAluno(ingressante, curso);

        salvarOuDesfazer(s, () -> s.removerAluno(ingressante, curso));
        System.out.println("Aluno ingressante cadastrado com sucesso!");
    }

    public static void cadConcluinte(Sistema s, Scanner input) throws IOException {
        String nome = Entrada.lerLinha("Digite o nome do concluinte: ", input).strip();
        String matricula = Entrada.lerLinha("Digite a matrícula do concluinte: ", input).strip();

        Entrada.listarCursos(s.getCursos());
        String codigo = Entrada.lerLinha("Digite o código do curso do aluno: ", input).strip();
        Curso curso = validarCadastroAluno(s, nome, matricula, codigo);

        AlunoConcluinte concluinte = new AlunoConcluinte(nome, matricula);
        s.cadastrarAluno(concluinte, curso);

        salvarOuDesfazer(s, () -> s.removerAluno(concluinte, curso));
        System.out.println("Aluno concluinte cadastrado com sucesso!");
    }

    private static Curso validarCadastroAluno(Sistema sistema, String nome, String matricula, String codigoCurso) {
        if (nome.isEmpty()) {
            throw new IllegalArgumentException("O nome do aluno é obrigatório.");
        }
        if (matricula.isEmpty()) {
            throw new IllegalArgumentException("A matrícula do aluno é obrigatória.");
        }
        if (nome.contains(";") || matricula.contains(";")) {
            throw new IllegalArgumentException("O nome e a matrícula do aluno não podem conter ponto e vírgula.");
        }
        if (sistema.buscarAlunoPorMatricula(matricula) != null) {
            throw new IllegalArgumentException("Matrícula já cadastrada: " + matricula);
        }
        if (codigoCurso.isEmpty()) {
            throw new IllegalArgumentException("O código do curso é obrigatório.");
        }
        Curso curso = sistema.buscarCursoPorCodigo(codigoCurso);
        if (curso == null) {
            throw new IllegalArgumentException("Curso não encontrado: " + codigoCurso);
        }
        return curso;
    }

    public static void listarAlunosSemQuestionario(List<Aluno> alunos){
        System.out.println("Alunos cadastrados:");
        for(Aluno aluno : alunos){
            if (!aluno.isQuestionarioRespondido()) {
                System.out.println(aluno);
            }
        }
    }

    public static void cadResposta(Sistema s, Scanner input) throws IOException {
        Entrada.listarAlunosSemQuestionario(s.getAlunos());

        Aluno aluno = lerAlunoPorMatricula(s, input, "Digite a matrícula do aluno que respondeu ao questionário: ");
        if (aluno.isQuestionarioRespondido()) {
            throw new IllegalArgumentException("O questionário desse aluno já foi registrado.");
        }

        aluno.cadastrarResposta();
        salvarOuDesfazer(s, aluno::desfazerResposta);
        System.out.println("Resposta cadastrada com sucesso!");
    }

    public static void cadProva(Sistema s, Scanner input) throws IOException {
        System.out.println("Concluintes cadastrados:");
        for (Aluno aluno : s.getAlunos()) {
            if (aluno instanceof AlunoConcluinte concluinte && !concluinte.isPresente()) {
                System.out.println(aluno);
            }
        }

        Aluno aluno = lerAlunoPorMatricula(s, input, "Digite a matrícula do aluno que realizou a prova: ");
        if (!(aluno instanceof AlunoConcluinte concluinte)) {
            throw new IllegalArgumentException("Só alunos concluintes podem ter resultado de prova.");
        }
        if (concluinte.isPresente()) {
            throw new IllegalArgumentException("A prova desse aluno já foi registrada.");
        }

        double notaGeral = Entrada.lerDouble("Digite o valor da nota de formação geral: ", input);
        double notaConhecimento = Entrada.lerDouble("Digite o valor da nota de conhecimentos específicos: ", input);
        if (!notaValida(notaGeral) || !notaValida(notaConhecimento)) {
            throw new IllegalArgumentException("As notas da prova devem ser números entre 0 e 10.");
        }
        concluinte.cadastrarProva(notaGeral, notaConhecimento);

        salvarOuDesfazer(s, concluinte::desfazerProva);
        System.out.println("Prova cadastrada com sucesso!");
    }



    // Se a gravação falhar, restaura os dados em memória antes de devolver o erro ao menu.
    private static void salvarOuDesfazer(Sistema sistema, Runnable desfazer) throws IOException {
        try {
            DAO.salvarDados(sistema, path);
        } catch (IOException e) {
            desfazer.run();
            throw e;
        }
    }

    private static Aluno lerAlunoPorMatricula(Sistema sistema, Scanner input, String mensagem) {
        String matricula = lerLinha(mensagem, input).strip();
        if (matricula.isEmpty()) {
            throw new IllegalArgumentException("A matrícula do aluno é obrigatória.");
        }
        Aluno aluno = sistema.buscarAlunoPorMatricula(matricula);
        if (aluno == null) {
            throw new IllegalArgumentException("Aluno não encontrado: " + matricula);
        }
        return aluno;
    }

    private static boolean notaValida(double nota) {
        return Double.isFinite(nota) && nota >= 0 && nota <= 10;
    }

    // MÉTODOS DE RELATÓRIOS



    public static void relatorioPorConceito(Sistema s, Scanner input) {
        String linha = Entrada.lerLinha("Digite o conceito desejado (1 a 5): ", input).strip();
        int conceito = Integer.parseInt(linha);
        if (conceito < 1 || conceito > 5) {
            throw new IllegalArgumentException("Conceito inválido. Digite um número de 1 a 5.");
        }

        List<Curso> cursos = s.listarResultados(conceito);

        System.out.println("Cursos com conceito " + conceito + ":");

        if (cursos.isEmpty()) {
            System.out.println(
                "Nenhum curso com conceito " + conceito + " foi encontrado."
            );
            return;
        }

        for (Curso curso : cursos) {
            Area area = s.buscarAreaDoCurso(curso);

            System.out.println(
                curso.getNome() + " (" + curso.getCodigo() + ")"
                + " - Área: " + area.getNome() + " (" + area.getCodigo() + ")"
            );
        }
         
    }
    public static void relatorioPorArea(Sistema s, Scanner input) {
        Entrada.listarAreas(s.getAreas());

        String nomeArea = Entrada.lerLinha("Digite o nome da área: ", input).strip();
        if (nomeArea.isEmpty()) {
            throw new IllegalArgumentException("O nome da área é obrigatório.");
        }
        List<Curso> cursos = s.listarResultados(nomeArea);

        if (cursos.isEmpty()) {
            System.out.println(
                "Nenhum curso na área " + nomeArea + " foi encontrado."
            );
            return;
        }

        Area area = s.buscarAreaDoCurso(cursos.get(0));

        System.out.println(
            "Conceitos dos cursos da área "
            + area.getNome() + " (" + area.getCodigo() + "):"
        );

        for (Curso curso : cursos) {
            String media = String.format(Locale.US, "%.2f", curso.calcularMedia());

            System.out.println(
                curso.getNome() + " (" + curso.getCodigo() + ")"
                + " - Média: " + media
                + " - Conceito: " + curso.calcularConceito()
            );
        }
         
    }
    public static void relatorioAlunosIrregulares(Sistema s) {
        System.out.println("Alunos irregulares com o ENADE:");

        for (Aluno aluno : s.listarAlunosIrregulares()) {
            Curso curso = s.buscarCursoDoAluno(aluno);

            System.out.println(
                aluno + " - CURSO: "
                + curso.getNome() + " (" + curso.getCodigo() + ")"
            );
        }
         
    }
}
