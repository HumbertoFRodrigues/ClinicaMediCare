package clinic.ui;

import clinic.model.User;
import clinic.service.AuthService;
import clinic.service.DatabaseService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.util.function.Consumer;

/**
 * Painel de Login da aplicação Clínica MediCare.
 *
 * Responsável por:
 *  - Exibir o formulário de autenticação (utilizador + senha)
 *  - Validar as credenciais com o AuthService
 *  - Notificar o GuiApp sobre o utilizador autenticado via callback
 *  - Inicializar os serviços de autenticação e base de dados
 *
 * Credenciais padrão (criadas automaticamente na primeira execução):
 *  • admin / admin  → Administrador (acesso total)
 *  • recep / recep  → Recepcionista (gere pacientes e consultas)
 *  • med   / med    → Médico (conclui consultas e vê histórico)
 */
public class LoginPanel extends JPanel {

    // ─── Serviços de negócio ─────────────────────────────────────────────────
    private final AuthService authService;
    private final DatabaseService databaseService;

    // ─── Navegação entre painéis ─────────────────────────────────────────────
    private final JPanel root;
    private final CardLayout cards;

    // ─── Callback invocado quando o login é bem-sucedido ────────────────────
    // O GuiApp usa este callback para saber quem autenticou e avisar o Dashboard
    private final Consumer<User> onLoginSuccess;

    // ─── Campos do formulário ────────────────────────────────────────────────
    private final JTextField    userField  = new JTextField(18);
    private final JPasswordField passField = new JPasswordField(18);
    private final JLabel statusLabel       = new JLabel(" "); // exibe erros de login

    // ─── Paleta de cores (usada também pelo DashboardPanel) ──────────────────
    static final Color COR_PRIMARIA  = new Color(0x1565C0); // azul profundo
    static final Color COR_FUNDO     = new Color(0xF0F4F8); // cinza suave
    static final Color COR_PERIGO    = new Color(0xC62828); // vermelho para erros

    // ─── Constructor ─────────────────────────────────────────────────────────

    /**
     * Constrói o painel de login, inicializa serviços e monta a interface.
     *
     * @param root           painel raiz com CardLayout
     * @param cards          gestor de CardLayout para troca de vistas
     * @param onLoginSuccess callback chamado com o User após autenticação válida
     */
    public LoginPanel(JPanel root, CardLayout cards, Consumer<User> onLoginSuccess) {
        this.root           = root;
        this.cards          = cards;
        this.onLoginSuccess = onLoginSuccess;

        // Base de dados e autenticação ficam na pasta pessoal do utilizador do SO
        // Assim os dados persistem entre sessões sem precisar de instalação
        File homeDir        = new File(System.getProperty("user.home"));
        this.authService    = new AuthService(homeDir);
        this.databaseService = new DatabaseService(new File(homeDir, "clinic.db").getAbsolutePath());

        construirInterface();
    }

    // ─── Construção da interface ──────────────────────────────────────────────

    /** Monta o layout geral: cabeçalho → formulário → rodapé */
    private void construirInterface() {
        setLayout(new BorderLayout());
        setBackground(COR_FUNDO);

        add(construirCabecalho(), BorderLayout.NORTH);
        add(construirFormulario(), BorderLayout.CENTER);
        add(construirRodape(),    BorderLayout.SOUTH);
    }

    /**
     * Cabeçalho azul com nome e subtítulo da aplicação.
     * Ocupa 120px de altura para ter presença visual forte.
     */
    private JPanel construirCabecalho() {
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 6));
        header.setBackground(COR_PRIMARIA);
        header.setBorder(new EmptyBorder(28, 40, 28, 40));
        header.setPreferredSize(new Dimension(0, 120));

        JLabel nome = new JLabel("♥  Clínica MediCare", SwingConstants.CENTER);
        nome.setFont(new Font("Arial", Font.BOLD, 30));
        nome.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Sistema de Gestão Médica", SwingConstants.CENTER);
        sub.setFont(new Font("Arial", Font.PLAIN, 14));
        sub.setForeground(new Color(0xBBDEFB)); // azul claríssimo

        header.add(nome);
        header.add(sub);
        return header;
    }

    /**
     * Painel central com o card branco de autenticação.
     * Usa GridBagLayout para centrar o card horizontal e verticalmente.
     */
    private JPanel construirFormulario() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(COR_FUNDO);

        // Card branco com borda suave
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xDDDDDD), 1, true),
            new EmptyBorder(35, 50, 35, 50)
        ));

        GridBagConstraints c = new GridBagConstraints();
        c.fill    = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        c.insets  = new Insets(6, 6, 6, 6);

        // Título do card
        JLabel titulo = new JLabel("Autenticação", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        titulo.setForeground(COR_PRIMARIA);
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        card.add(titulo, c);

        // Linha separadora
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0xE0E0E0));
        c.gridy = 1; c.insets = new Insets(4, 0, 14, 0);
        card.add(sep, c);
        c.insets = new Insets(6, 6, 6, 6); // restaurar margens

        // Campo: Utilizador
        c.gridy = 2; c.gridwidth = 1; c.gridx = 0; c.weightx = 0;
        card.add(rotulo("Utilizador:"), c);
        estilizarCampo(userField);
        c.gridx = 1; c.weightx = 1;
        card.add(userField, c);

        // Campo: Senha
        c.gridy = 3; c.gridx = 0; c.weightx = 0;
        card.add(rotulo("Senha:"), c);
        estilizarCampo(passField);
        c.gridx = 1; c.weightx = 1;
        card.add(passField, c);

        // Mensagem de erro (inicialmente invisível)
        statusLabel.setForeground(COR_PERIGO);
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        c.gridy = 4; c.gridx = 0; c.gridwidth = 2; c.weightx = 1;
        card.add(statusLabel, c);

        // Botão principal
        JButton btnEntrar = criarBotao("  Entrar no Sistema  ", COR_PRIMARIA);
        btnEntrar.addActionListener(e -> fazerLogin());
        // Pressionar Enter nos campos também faz login (boa usabilidade)
        passField.addActionListener(e -> fazerLogin());
        userField.addActionListener(e -> passField.requestFocus()); // Tab lógico
        c.gridy = 5;
        card.add(btnEntrar, c);

        // Dica de credenciais (útil para demonstração e avaliação)
        JLabel dica = new JLabel(
            "<html><center><small><i>admin/admin &nbsp;·&nbsp; recep/recep &nbsp;·&nbsp; med/med</i></small></center></html>",
            SwingConstants.CENTER
        );
        dica.setForeground(Color.GRAY);
        c.gridy = 6;
        card.add(dica, c);

        wrapper.add(card);
        return wrapper;
    }

    /** Rodapé simples com crédito do projeto. */
    private JLabel construirRodape() {
        JLabel rodape = new JLabel(
            "© 2026 Clínica MediCare — Projeto de POO",
            SwingConstants.CENTER
        );
        rodape.setFont(new Font("Arial", Font.PLAIN, 11));
        rodape.setForeground(Color.GRAY);
        rodape.setBorder(new EmptyBorder(8, 0, 8, 0));
        return rodape;
    }

    // ─── Lógica de autenticação ───────────────────────────────────────────────

    /**
     * Valida os campos e tenta autenticar o utilizador.
     *
     * Fluxo:
     *  1. Verifica se os campos estão preenchidos
     *  2. Consulta o AuthService com as credenciais
     *  3. Se válidas → chama o callback e troca para o dashboard
     *  4. Se inválidas → mostra mensagem de erro e limpa a senha
     */
    private void fazerLogin() {
        String utilizador = userField.getText().trim();
        String senha      = new String(passField.getPassword());

        if (utilizador.isEmpty() || senha.isEmpty()) {
            statusLabel.setText("Preencha o utilizador e a senha.");
            return;
        }

        var resultado = authService.authenticate(utilizador, senha);

        if (resultado.isPresent()) {
            // ✓ Sucesso: limpar campos sensíveis, avisar GuiApp e abrir dashboard
            passField.setText("");
            statusLabel.setText(" ");
            onLoginSuccess.accept(resultado.get()); // passa o User ao GuiApp
            cards.show(root, "dashboard");
        } else {
            // ✗ Falha: informar o utilizador e pedir nova tentativa
            statusLabel.setText("Utilizador ou senha incorretos. Tente novamente.");
            passField.setText("");
            passField.requestFocus();
        }
    }

    // ─── Utilitários visuais ──────────────────────────────────────────────────

    /** Cria um JLabel estilizado como rótulo de campo de formulário. */
    private JLabel rotulo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Arial", Font.BOLD, 13));
        return lbl;
    }

    /** Aplica estilo consistente a um campo de texto (borda, fonte, padding). */
    private void estilizarCampo(JTextField campo) {
        campo.setFont(new Font("Arial", Font.PLAIN, 13));
        campo.setPreferredSize(new Dimension(210, 36));
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xCCCCCC)),
            new EmptyBorder(5, 10, 5, 10)
        ));
    }

    /**
     * Cria um botão arredondado com cor de fundo personalizada e efeitos hover/press.
     *
     * Este método é static e package-visible para ser reutilizado no DashboardPanel,
     * mantendo a aparência visual consistente em toda a aplicação.
     *
     * @param texto texto a exibir no botão
     * @param cor   cor de fundo base
     * @return botão estilizado pronto a usar
     */
    static JButton criarBotao(String texto, Color cor) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                // Pintar fundo arredondado manualmente para suportar cantos arredondados
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Mudar tom conforme estado: desabilitado, pressionado, hover, normal
                Color base;
                if (!isEnabled()) {
                    base = new Color(0xBDBDBD); // cinzento quando sem permissão
                } else if (getModel().isPressed()) {
                    base = cor.darker();
                } else if (getModel().isRollover()) {
                    base = cor.brighter();
                } else {
                    base = cor;
                }
                g2.setColor(base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false); // deixamos o paintComponent fazer o fundo
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(220, 38));
        return btn;
    }

    // ─── Getters para uso no GuiApp ───────────────────────────────────────────

    /** Retorna o serviço de autenticação (usado apenas pelo GuiApp). */
    public AuthService getAuthService()          { return authService; }

    /** Retorna o serviço de BD — partilhado com o DashboardPanel para evitar duplicação. */
    public DatabaseService getDatabaseService()  { return databaseService; }
}
