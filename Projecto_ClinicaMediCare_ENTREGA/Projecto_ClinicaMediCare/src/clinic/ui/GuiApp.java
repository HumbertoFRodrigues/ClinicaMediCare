package clinic.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.Color;

/**
 * Ponto de entrada da aplicação gráfica (GUI).
 *
 * Responsável por:
 *  - Configurar o look-and-feel nativo do sistema operativo
 *  - Criar a janela principal com CardLayout (alternância entre painéis)
 *  - Coordenar a navegação: Login → Dashboard → Login
 *  - Passar o utilizador autenticado ao DashboardPanel antes de o mostrar
 *
 * Para executar: java -jar ClinicaMediCare.jar
 * (ou compilar e correr com: mvn package && java -jar target/ClinicaMediCare.jar)
 */
public class GuiApp {

    public static void main(String[] args) {
        // Usar Nimbus (incluído no Java) em vez do L&F nativo do Windows.
        // O L&F nativo do Windows sobrepõe as cores personalizadas dos cabeçalhos
        // de tabela e dos botões — Nimbus respeita as nossas customizações.
        try {
            for (UIManager.LookAndFeelInfo laf : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(laf.getName())) {
                    UIManager.setLookAndFeel(laf.getClassName());
                    break;
                }
            }
            // Personalizar cores globais do Nimbus
            UIManager.put("nimbusBase",         new Color(0x1565C0));
            UIManager.put("nimbusBlueGrey",     new Color(0x6E9BC5));
            UIManager.put("control",            new Color(0xF0F4F8));
            UIManager.put("Table.background",   Color.WHITE);
            UIManager.put("TableHeader.background", new Color(0x1565C0));
            UIManager.put("TableHeader.foreground", Color.WHITE);
        } catch (Exception ignored) {
            // Se Nimbus não estiver disponível, continua com o padrão Java
        }

        // Toda a criação de UI em Swing deve ocorrer no Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {

            // ── Janela principal ───────────────────────────────────────────
            JFrame frame = new JFrame("Clínica MediCare — Sistema de Gestão Médica");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1150, 730);
            frame.setMinimumSize(new Dimension(950, 620)); // tamanho mínimo para boa legibilidade
            frame.setLocationRelativeTo(null); // centrar no ecrã

            // ── Painel raiz com CardLayout ─────────────────────────────────
            // CardLayout permite trocar entre painéis sem recriar a janela
            CardLayout cards = new CardLayout();
            JPanel root = new JPanel(cards);

            // ── Criação dos painéis ────────────────────────────────────────
            // Usamos um array de 1 elemento como "referência mutável" para o lambda abaixo,
            // porque lambdas em Java só capturam variáveis efetivamente finais.
            DashboardPanel[] dashRef = new DashboardPanel[1];

            // LoginPanel recebe um callback (Consumer<User>) que é chamado quando o login
            // é bem-sucedido. O callback avisa o Dashboard quem está autenticado.
            LoginPanel login = new LoginPanel(root, cards, user -> {
                if (dashRef[0] != null) {
                    // Avisar o dashboard sobre o utilizador antes de o mostrar
                    dashRef[0].setLoggedUser(user);
                }
            });

            // Dashboard usa a mesma instância do DatabaseService criada no Login
            // (evita abrir duas ligações à BD e garante consistência de dados)
            DashboardPanel dashboard = new DashboardPanel(root, cards, login.getDatabaseService());
            dashRef[0] = dashboard;

            // Registar os painéis com as suas chaves no CardLayout
            root.add(login,     "login");
            root.add(dashboard, "dashboard");

            // Mostrar o painel de login primeiro
            frame.setContentPane(root);
            frame.setVisible(true);
        });
    }
}
