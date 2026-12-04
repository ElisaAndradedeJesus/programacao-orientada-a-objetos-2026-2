import java.util.Scanner;
import java.io.IOException;

import dao.DAO;
import model.Sistema;

/** 
 * Classe principal do programa. Responsável por iniciar a execução do sistema.
 * @author Elisa de Jesus
 * @author Julia Almeida
 * @version 1.0
 */

public class Main {
    public static void main(String[] args) {
        Scanner input = Entrada.abrirEntrada();
        Sistema sistema = new Sistema();
        DAO dao = new DAO();

        try {
            dao.carregarDados(sistema, Entrada.path);
        } catch (IOException e) {
            System.err.println("Erro ao carregar dados: " + e.getMessage());
        }

        int op = Entrada.menu(input);

        while (op != 0) {
            switch(op) {
                case 1:
                    Entrada.menuCadastro(sistema, input);
                    break;
                case 2:
                    Entrada.menuRelatorios(sistema, input);
                    break;
                default:
                    System.out.println("Opção inválida.");
                    break;
            }
            op = Entrada.menu(input);
        }

        Entrada.fecharEntrada(input);
    }
}
