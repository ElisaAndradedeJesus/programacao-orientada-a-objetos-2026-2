package model;

import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;

import model.Area;
import model.Curso;
import model.Aluno;
import model.AlunoConcluinte;
import model.AlunoIngressante;

/**
 * Classe que representa o sistema de gerenciamento de áreas, cursos e alunos.
 * Aqui são armazenadas as listas de áreas, cursos e alunos, e métodos para manipular esses dados.
 * 
 * @areas Lista de áreas no sistema.
 * @cursos Lista de cursos no sistema.
 * @alunos Lista de alunos no sistema.
 * Sistema
 */

public class Sistema {
    private List<Area> areas;
    private List<Curso> cursos;
    private List<Aluno> alunos;

    public Sistema(){
        this.areas = new ArrayList<>();
        this.cursos = new ArrayList<>();
        this.alunos = new ArrayList<>();
    } 

    public void cadastrarArea(Area area) {
        this.areas.add(area);
    }

    public void cadastrarCurso(Curso curso, Area area) {
        area.adicionarCurso(curso);
        this.cursos.add(curso);
    }

    public void cadastrarAluno(Aluno aluno, Curso curso) {
        curso.adicionarAluno(aluno);
        this.alunos.add(aluno);
    }

    public void removerArea(Area area) {
        areas.remove(area);
    }

    public void removerCurso(Curso curso, Area area) {
        area.getCursos().remove(curso);
        cursos.remove(curso);
    }

    public void removerAluno(Aluno aluno, Curso curso) {
        curso.getAlunos().remove(aluno);
        alunos.remove(aluno);
    }

    public List<Curso> listarResultados(int conceito) {
        List<Curso> resultado = new ArrayList<>();

        for (Curso curso : cursos) {
            if (curso.calcularConceito() == conceito) {
                resultado.add(curso);
            }
        }

        // Usa a ordem natural de Curso, por nome e código.
        resultado.sort(null);
        return resultado;
    }

    public List<Curso> listarResultados(String nomeArea){
        List<Curso> resultado = new ArrayList<>();

        for (Area area : areas) {
            if (area.getNome().equalsIgnoreCase(nomeArea)) {
                resultado.addAll(area.getCursos());
            }
        }
        // Inverte apenas a média para listar o maior desempenho primeiro.
        Comparator<Curso> porDesempenho = Comparator
            .comparingDouble(Curso::calcularMedia)
            .reversed()
            .thenComparing(Curso::getNome)
            .thenComparing(Curso::getCodigo);

             resultado.sort(porDesempenho);
        return resultado;
    }

    public List<Area> getAreas(){
        return this.areas;
    }



    public List<Aluno> listarAlunosIrregulares() {
        List<Aluno> alunosIrregulares = new ArrayList<>();

        for (Aluno aluno : alunos) {
            if (aluno instanceof AlunoConcluinte) {
                AlunoConcluinte concluinte = (AlunoConcluinte) aluno;
                if (!concluinte.regular()) {
                    alunosIrregulares.add(aluno);
                }
            } else if (!aluno.regular()) {
                alunosIrregulares.add(aluno);
            }
        }

        // Usa a ordem natural de Aluno, por nome e matrícula.
        alunosIrregulares.sort(null);
        return alunosIrregulares;
    }

    public Area buscarAreaPorCodigo(String codigo) {
        for (Area area : this.areas) {
            if (area.getCodigo().equals(codigo)) {
                return area;
            }
        }
        return null;
    }

    public List<Curso> getCursos(){
        return this.cursos;
    }

    public Curso buscarCursoPorCodigo(String codigo) {
        for (Curso curso : this.cursos) {
            if (curso.getCodigo().equals(codigo)) {
                return curso;
            }
        }
        return null;
    }
    public List<Aluno> getAlunos(){
        return this.alunos;
    }

    public Aluno buscarAlunoPorMatricula(String matricula) {
        for (Aluno aluno : this.alunos) {
            if (aluno.getMatricula().equals(matricula)) {
                return aluno;
            }
        }
        return null;
    }

    public Area buscarAreaDoCurso(Curso curso) {
        for (Area area : this.areas) {
            if (area.getCursos().contains(curso)) {
                return area;
            }
        }
        return null;
    }

    public Curso buscarCursoDoAluno(Aluno aluno) {
        for (Curso curso : this.cursos) {
            if (curso.getAlunos().contains(aluno)) {
                return curso;
            }
        }
        return null;
    }
}

