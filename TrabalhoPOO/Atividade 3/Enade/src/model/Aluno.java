package model;
/**
 * Classe que representa um aluno no sistema.
 * 
 * @nome Nome completo do aluno.
 * @matricula Identificador único do aluno no sistema.
 * @questionarioRespondido Indica se o aluno respondeu ao questionário.
 */
public abstract class Aluno implements Comparable<Aluno> {
    private String nome;
    private String matricula;
    private boolean questionarioRespondido;

    public Aluno(String nome, String matricula) {
        this.nome = nome;
        this.matricula = matricula;
        this.questionarioRespondido = false; // Inicialmente, o questionário não foi respondido
    }

    public boolean regular(){
        return questionarioRespondido;
    }
    public boolean isQuestionarioRespondido() {
    return questionarioRespondido;
}

    public void cadastrarResposta(){
        this.questionarioRespondido = true;
    }

    public void desfazerResposta() {
        questionarioRespondido = false;
    }

    @Override
    public String toString() {
        return this.nome + " (" + this.matricula + ")";
    }

    // Getters e Setters=======================================================================================
    public String getMatricula() {
        return matricula;
    }

    public String getNome() {
        return nome;
    }

    // Metodo pra alunos
    @Override
    public int compareTo(Aluno outroAluno) {
        int comparacaoNome = this.nome.compareTo(outroAluno.getNome());

        if (comparacaoNome != 0) {
            return comparacaoNome;
        }

        return this.matricula.compareTo(outroAluno.getMatricula());
    }
}
