package dao;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;

import model.Aluno;
import model.AlunoConcluinte;
import model.AlunoIngressante;
import model.Area;
import model.Curso;
import model.Sistema;

public class DAO {
    /** DAO - Data Access Object O primeiro campo identifica o tipo de registro. 
    Os códigos de área e curso permitem recuperar os vínculos entre os objetos.

    É chamado 1 Vez ao iniciar o programa. Caso o arquivo não exista, o programa 
    inicia com um sistema vazio.
    @param sistema O sistema a ser carregado com os dados do arquivo.
    @param caminhoArquivo O caminho do arquivo de dados.
    @throws IOException Se ocorrer um erro durante a leitura dos dados.
    */

    public void carregarDados(Sistema sistema, Path caminhoArquivo) throws IOException {
        BufferedReader arquivo;
        try {
            arquivo = Files.newBufferedReader(caminhoArquivo, StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            return;
        }

        try (BufferedReader leitor = arquivo) {
            String linha;
            int numeroLinha = 0;
            while ((linha = leitor.readLine()) != null) {
                numeroLinha++;
                if (linha.isBlank()) {
                    continue;
                }

                String[] dados = linha.split(";", -1);
                try {
                    switch (dados[0]) {
                        case "AREA":
                            verificarCampos(dados, 3);
                            inserirArea(dados, sistema);
                            break;
                        case "CURSO":
                            verificarCampos(dados, 4);
                            inserirCurso(dados, sistema);
                            break;
                        case "INGRESSANTE":
                            verificarCampos(dados, 6);
                            inserirAluno(dados, sistema);
                            break;
                        case "CONCLUINTE":
                            verificarCampos(dados, 8);
                            inserirAluno(dados, sistema);
                            break;
                        default:
                            throw new IllegalArgumentException("Tipo desconhecido: " + dados[0]);
                    }
                } catch (IllegalArgumentException e) {
                    throw new IOException("Linha " + numeroLinha + ": " + e.getMessage(), e);
                }
            }
        }
    }

    //Metodos auxiliares para carregar dados do arquivo

    private void inserirArea(String[] dados, Sistema sistema) {
        sistema.cadastrarArea(new Area(dados[2], dados[1]));
    }

    private void inserirCurso(String[] dados, Sistema sistema) {
        Area area = sistema.buscarAreaPorCodigo(dados[3]);
        if (area == null) {
            throw new IllegalArgumentException("Área inexistente: " + dados[3]);
        }
        sistema.cadastrarCurso(new Curso(dados[2], dados[1]), area);
    }

    private void inserirAluno(String[] dados, Sistema sistema) {
        boolean concluinte = dados[0].equals("CONCLUINTE");
        String codigoCurso = dados[concluinte ? 7 : 5];
        Curso curso = sistema.buscarCursoPorCodigo(codigoCurso);
        if (curso == null) {
            throw new IllegalArgumentException("Curso inexistente: " + codigoCurso);
        }

        Aluno aluno;
        if (concluinte) {
            AlunoConcluinte novoAluno = new AlunoConcluinte(dados[2], dados[1]);
            if (lerBooleano(dados[4])) {
                novoAluno.cadastrarProva(Double.parseDouble(dados[5]), Double.parseDouble(dados[6]));
            }
            aluno = novoAluno;
        } else {
            aluno = new AlunoIngressante(dados[2], dados[1], Integer.parseInt(dados[4]));
        }

        if (lerBooleano(dados[3])) {
            aluno.cadastrarResposta();
        }
        sistema.cadastrarAluno(aluno, curso);
    }

    private void verificarCampos(String[] dados, int quantidade) {
        if (dados.length != quantidade) {
            throw new IllegalArgumentException(dados[0] + " deve ter " + quantidade + " campos");
        }
    }

    private boolean lerBooleano(String valor) {
        if (!valor.equalsIgnoreCase("true") && !valor.equalsIgnoreCase("false")) {
            throw new IllegalArgumentException("Valor booleano inválido: " + valor);
        }
        return Boolean.parseBoolean(valor);
    }

    /** 
     * Salva os dados do sistema em um arquivo. Se o arquivo já existir, ele 
     * será substituído. Caso não haja o arquivo, ele será criado. 
     * 
     * Foi decidi criar apenas 1 método que salva tudo sempre devido a restrição de 
     * podemos ter apenas 1 arquivo de dados. 
     * 
     * @param sistema O sistema a ser salvo.
     * @param caminhoArquivo O caminho do arquivo onde os dados serão salvos.
     * @throws IOException Se ocorrer um erro durante a gravação dos dados.
     */
    public static void salvarDados(Sistema sistema, Path caminhoArquivo) throws IOException {
        Path destino = caminhoArquivo.toAbsolutePath();
        Path temporario = Files.createTempFile(destino.getParent(), "enade-", ".tmp");

        try {
            try (BufferedWriter escritor = Files.newBufferedWriter(temporario, StandardCharsets.UTF_8)) {
                // Na leitura, a área precisa existir antes do curso, e o curso antes do aluno.
                salvarAreas(sistema, escritor);
                salvarCursos(sistema, escritor);
                salvarAlunos(sistema, escritor);
            }
            Files.move(temporario, destino, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporario);
        }
    }

    //Metodos auxiliares para salvar dados no arquivo

   
    private static void salvarAreas(Sistema sistema, BufferedWriter escritor) throws IOException {
        for (Area area : sistema.getAreas()) {
            escreverRegistro(escritor, "AREA", area.getCodigo(), area.getNome());
        }
    }

    private static void salvarCursos(Sistema sistema, BufferedWriter escritor) throws IOException {
        for (Curso curso : sistema.getCursos()) {
            Area area = sistema.buscarAreaDoCurso(curso);
            if (area == null) {
                throw new IOException("Curso sem área: " + curso.getCodigo());
            }
            escreverRegistro(escritor, "CURSO", curso.getCodigo(), curso.getNome(), area.getCodigo());
        }
    }

    private static void salvarAlunos(Sistema sistema, BufferedWriter escritor) throws IOException {
        for (Aluno aluno : sistema.getAlunos()) {
            Curso curso = sistema.buscarCursoDoAluno(aluno);
            if (curso == null) {
                throw new IOException("Aluno sem curso: " + aluno.getMatricula());
            }

            String questionario = Boolean.toString(aluno.isQuestionarioRespondido());
            if (aluno instanceof AlunoIngressante ingressante) {
                escreverRegistro(escritor, "INGRESSANTE", aluno.getMatricula(), aluno.getNome(),
                        questionario, Integer.toString(ingressante.getSemIngresso()), curso.getCodigo());
            } else if (aluno instanceof AlunoConcluinte concluinte) {
                escreverRegistro(escritor, "CONCLUINTE", aluno.getMatricula(), aluno.getNome(),
                        questionario, Boolean.toString(concluinte.isPresente()),
                        Double.toString(concluinte.getNotaFormacaoGeral()),
                        Double.toString(concluinte.getNotaComponenteEspecifico()), curso.getCodigo());
            } else {
                throw new IOException("Tipo de aluno desconhecido: " + aluno.getMatricula());
            }
        }
    }

    private static void escreverRegistro(BufferedWriter escritor, String... campos) throws IOException {
        for (String campo : campos) {
            if (campo.contains(";") || campo.contains("\n") || campo.contains("\r")) {
                throw new IOException("O registro de " + campos[0] + " contém um separador inválido.");
            }
        }
        escritor.write(String.join(";", campos));
        escritor.newLine();
    }
      

}
