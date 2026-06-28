package clinic;

import clinic.ui.ConsoleUI;

import java.io.File;

/**
 * Ponto de entrada para a interface de console (alternativa à GUI).
 * Permite usar a aplicação via linha de comando em vez de interface gráfica.
 */
public class Main {
    public static void main(String[] args) {
        // Pasta onde guardar os dados
        File dataDir = new File(System.getProperty("user.home"), ".clinic-data");
        
        // Criar e iniciar a interface de console
        ConsoleUI ui = new ConsoleUI(dataDir);
        ui.start();
    }
}
