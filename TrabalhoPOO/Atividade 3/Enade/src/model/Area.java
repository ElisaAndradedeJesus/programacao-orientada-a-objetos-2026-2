package model;

import java.util.List;
import java.util.ArrayList;

/**
 * Classe que representa uma área de estudo no sistema.
 * 
 * @codigo Código único da área.
 * @nome Nome da área.
 * @cursos Lista de cursos associados à área.
 * Area
 */
public class Area {
    private String codigo;
    private String nome;
    private List<Curso> cursos;

    public Area(String nome,String codigo) {
        this.codigo = codigo;
        this.nome = nome;
        this.cursos = new ArrayList<>();
    }

    public void adicionarCurso(Curso curso) {
        this.cursos.add(curso);
    }

    public String toString() {
        return this.nome + " - " + this.codigo;
    }

    // Getters e Setters=======================================================================================
    
    public String getCodigo() {
        return codigo;  
    }
    public String getNome() {
        return nome;  
    }
    public List<Curso> getCursos() {
        return cursos;
    }
    
}
