package clinic.ui;

import clinic.model.*;
import clinic.service.DatabaseService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.function.Supplier;

/**
 * Dashboard principal — exibido após autenticação bem-sucedida.
 *
 * Melhorias v2:
 *  - Campos numéricos bloqueiam letras em tempo real (DocumentFilter)
 *  - Campos de telefone aceitam apenas dígitos e símbolos de formatação
 *  - Validação de campos obrigatórios com feedback visual (borda vermelha)
 *  - Barra de estatísticas dinâmica no topo (contagens actualizadas após cada acção)
 *  - Pesquisa em tempo real — resultado aparece enquanto se digita
 *  - Tabela de consultas com cores por estado (verde/azul/vermelho)
 *  - Duplo-clique em linha abre edição directa
 *  - Seletor de data/hora com JSpinner (sem digitar texto manualmente)
 *  - Barra de status na parte inferior com confirmação de sucesso temporária
 */
public class DashboardPanel extends JPanel {

    // ─── Serviço de base de dados ─────────────────────────────────────────────
    private final DatabaseService db;
    private final JPanel root;
    private final CardLayout cards;

    // ─── Utilizador autenticado ───────────────────────────────────────────────
    private User currentUser;
    private JLabel userBadge;

    // ─── Barra de estatísticas ────────────────────────────────────────────────
    private JLabel statPacientes, statMedicos, statMarcadas, statConcluidas;

    // ─── Barra de status (rodapé) ─────────────────────────────────────────────
    private JLabel statusBar;

    // ─── Formatadores de data ─────────────────────────────────────────────────
    private static final DateTimeFormatter DTF_EXIBIR = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ─── Modelos das tabelas ──────────────────────────────────────────────────
    private final DefaultTableModel modelPacientes = new DefaultTableModel(
        new Object[]{"ID", "Nome", "Idade", "Sexo", "Telefone", "Endereço"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel modelMedicos = new DefaultTableModel(
        new Object[]{"ID", "Nome", "Especialidade", "Telefone", "Horário"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel modelConsultas = new DefaultTableModel(
        new Object[]{"ID", "Paciente", "Médico", "Data / Hora", "Estado"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel modelHistorico = new DefaultTableModel(
        new Object[]{"ID", "Paciente", "Médico", "Data / Hora", "Diagnóstico", "Observações", "Receita"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    // ─── Tabelas ──────────────────────────────────────────────────────────────
    private JTable tblPacientes, tblMedicos, tblConsultas, tblHistorico;

    // ─── Botões controláveis por perfil ──────────────────────────────────────
    private JButton btnAddPaciente, btnEditPaciente, btnDelPaciente;
    private JButton btnAddMedico,   btnEditMedico,   btnDelMedico;
    private JButton btnMarcar, btnCancelar, btnReagendar, btnConcluir;

    // ─── Campos de pesquisa ───────────────────────────────────────────────────
    private JTextField searchPacientes, searchMedicos;

    // ─── Paleta de cores ──────────────────────────────────────────────────────
    private static final Color COR_PRIMARIA = LoginPanel.COR_PRIMARIA;
    private static final Color COR_FUNDO    = LoginPanel.COR_FUNDO;
    private static final Color COR_SUCESSO  = new Color(0x2E7D32);
    private static final Color COR_PERIGO   = new Color(0xC62828);
    private static final Color COR_INFO     = new Color(0x1565C0);
    private static final Color COR_AVISO    = new Color(0x6A1B9A);
    private static final Color COR_NEUTRO   = new Color(0x455A64);

    // ─── Constructor ──────────────────────────────────────────────────────────

    public DashboardPanel(JPanel root, CardLayout cards, DatabaseService db) {
        this.root  = root;
        this.cards = cards;
        this.db    = db;
        setLayout(new BorderLayout());
        setBackground(COR_FUNDO);
        construirInterface();
    }

    // ─── Construção da interface ──────────────────────────────────────────────

    private void construirInterface() {
        add(construirBarraTopo(), BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout());
        centro.add(construirBarraEstatisticas(), BorderLayout.NORTH);
        centro.add(construirAbas(),              BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        add(construirBarraStatus(), BorderLayout.SOUTH);
    }

    // ─── Barra de topo ────────────────────────────────────────────────────────

    private JPanel construirBarraTopo() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(COR_PRIMARIA);
        barra.setBorder(new EmptyBorder(10, 20, 10, 20));
        barra.setPreferredSize(new Dimension(0, 60));

        JLabel nomApp = new JLabel("♥  Clínica MediCare — Dashboard");
        nomApp.setFont(new Font("Arial", Font.BOLD, 16));
        nomApp.setForeground(Color.WHITE);

        JPanel ladoDireito = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 5));
        ladoDireito.setOpaque(false);

        userBadge = new JLabel("—");
        userBadge.setFont(new Font("Arial", Font.PLAIN, 13));
        userBadge.setForeground(new Color(0xBBDEFB));

        JLabel sep = new JLabel("│");
        sep.setForeground(new Color(0x5C9BD6));

        JButton btnLogout = LoginPanel.criarBotao("Sair", new Color(0x37474F));
        btnLogout.setPreferredSize(new Dimension(80, 32));
        btnLogout.addActionListener(e -> fazerLogout());

        ladoDireito.add(userBadge);
        ladoDireito.add(sep);
        ladoDireito.add(btnLogout);

        barra.add(nomApp,      BorderLayout.WEST);
        barra.add(ladoDireito, BorderLayout.EAST);
        return barra;
    }

    // ─── Barra de estatísticas dinâmica ──────────────────────────────────────

    private JPanel construirBarraEstatisticas() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 10));
        barra.setBackground(Color.WHITE);
        barra.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xE0E0E0)));

        statPacientes  = criarStatLabel("Pacientes: 0",        COR_PRIMARIA);
        statMedicos    = criarStatLabel("Médicos: 0",           new Color(0x00695C));
        statMarcadas   = criarStatLabel("Marcadas: 0",          COR_SUCESSO);
        statConcluidas = criarStatLabel("Concluídas: 0",        COR_AVISO);

        barra.add(statPacientes);
        barra.add(criarSeparadorStat());
        barra.add(statMedicos);
        barra.add(criarSeparadorStat());
        barra.add(statMarcadas);
        barra.add(criarSeparadorStat());
        barra.add(statConcluidas);
        return barra;
    }

    private JLabel criarStatLabel(String texto, Color cor) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Arial", Font.BOLD, 13));
        lbl.setForeground(cor);
        return lbl;
    }

    private JLabel criarSeparadorStat() {
        JLabel sep = new JLabel("·");
        sep.setFont(new Font("Arial", Font.PLAIN, 18));
        sep.setForeground(new Color(0xCCCCCC));
        return sep;
    }

    /** Actualiza os contadores na barra de estatísticas após qualquer alteração de dados. */
    private void atualizarEstatisticas() {
        int nPac = db.listPatients().size();
        int nMed = db.listDoctors().size();
        long nMar = db.listAppointments().stream()
            .filter(a -> a.getStatus() == AppointmentStatus.SCHEDULED).count();
        long nCon = db.listAppointments().stream()
            .filter(a -> a.getStatus() == AppointmentStatus.COMPLETED).count();

        statPacientes.setText("Pacientes: " + nPac);
        statMedicos.setText("Médicos: " + nMed);
        statMarcadas.setText("Marcadas: " + nMar);
        statConcluidas.setText("Concluídas: " + nCon);
    }

    // ─── Barra de status (rodapé) ─────────────────────────────────────────────

    private JPanel construirBarraStatus() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(new Color(0xECEFF1));
        barra.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xCFD8DC)));
        barra.setPreferredSize(new Dimension(0, 26));

        statusBar = new JLabel("  Pronto");
        statusBar.setFont(new Font("Arial", Font.PLAIN, 11));
        statusBar.setForeground(new Color(0x546E7A));

        JLabel versao = new JLabel("Clínica MediCare v2.0   ");
        versao.setFont(new Font("Arial", Font.PLAIN, 11));
        versao.setForeground(new Color(0x90A4AE));

        barra.add(statusBar, BorderLayout.WEST);
        barra.add(versao,    BorderLayout.EAST);
        return barra;
    }

    /** Mostra mensagem de sucesso verde na barra de status por 3 segundos. */
    private void mostrarSucesso(String mensagem) {
        statusBar.setText("  ✓  " + mensagem);
        statusBar.setForeground(new Color(0x2E7D32));
        javax.swing.Timer timer = new javax.swing.Timer(3000, e -> {
            statusBar.setText("  Pronto");
            statusBar.setForeground(new Color(0x546E7A));
        });
        timer.setRepeats(false);
        timer.start();
    }

    // ─── Abas ─────────────────────────────────────────────────────────────────

    private JTabbedPane construirAbas() {
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(new Font("Arial", Font.BOLD, 13));
        tabs.setBackground(COR_FUNDO);
        tabs.addTab("  Pacientes  ",  construirAbaPacientes());
        tabs.addTab("  Médicos    ",  construirAbaMedicos());
        tabs.addTab("  Consultas  ",  construirAbaConsultas());
        tabs.addTab("  Histórico  ",  construirAbaHistorico());
        return tabs;
    }

    // ─── Aba: Pacientes ───────────────────────────────────────────────────────

    private JPanel construirAbaPacientes() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        painel.setBackground(COR_FUNDO);
        painel.setBorder(new EmptyBorder(12, 12, 12, 12));

        searchPacientes = new JTextField();
        estilizarCampoBusca(searchPacientes);
        searchPacientes.setToolTipText("Pesquisar por nome — resultado aparece enquanto digita");
        // Pesquisa em tempo real: dispara ao cada tecla pressionada
        searchPacientes.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { pesquisarPacientes(); }
            public void removeUpdate(DocumentEvent e) { pesquisarPacientes(); }
            public void changedUpdate(DocumentEvent e) { pesquisarPacientes(); }
        });

        JButton btnPesq = LoginPanel.criarBotao("Pesquisar", COR_INFO);
        btnPesq.setPreferredSize(new Dimension(110, 32));
        btnPesq.addActionListener(e -> pesquisarPacientes());

        JPanel barraPesq = construirBarraBusca("  Pesquisar: ", searchPacientes, btnPesq);

        tblPacientes = criarTabela(modelPacientes);
        configurarLargurasColuna(tblPacientes, 45, 200, 55, 60, 120, 220);
        // Duplo-clique abre edição directa
        tblPacientes.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && currentUser != null
                    && (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.RECEPTIONIST))
                    dialogEditarPaciente();
            }
        });

        btnAddPaciente  = LoginPanel.criarBotao("+ Adicionar",  COR_SUCESSO);
        btnEditPaciente = LoginPanel.criarBotao("✎  Editar",    COR_INFO);
        btnDelPaciente  = LoginPanel.criarBotao("✕  Remover",   COR_PERIGO);
        JButton btnRef  = LoginPanel.criarBotao("↻  Todos",     COR_NEUTRO);

        btnAddPaciente.setToolTipText("Adicionar novo paciente");
        btnEditPaciente.setToolTipText("Editar paciente seleccionado (ou duplo-clique na linha)");
        btnDelPaciente.setToolTipText("Remover paciente seleccionado");
        btnRef.setToolTipText("Limpar pesquisa e mostrar todos");

        btnAddPaciente.addActionListener(e -> dialogAdicionarPaciente());
        btnEditPaciente.addActionListener(e -> dialogEditarPaciente());
        btnDelPaciente.addActionListener(e -> removerPaciente());
        btnRef.addActionListener(e -> { searchPacientes.setText(""); carregarPacientes(); });

        JPanel botoes = construirPainelBotoes(btnAddPaciente, btnEditPaciente, btnDelPaciente, btnRef);

        painel.add(barraPesq, BorderLayout.NORTH);
        painel.add(new JScrollPane(tblPacientes), BorderLayout.CENTER);
        painel.add(botoes, BorderLayout.SOUTH);
        return painel;
    }

    // ─── Aba: Médicos ─────────────────────────────────────────────────────────

    private JPanel construirAbaMedicos() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        painel.setBackground(COR_FUNDO);
        painel.setBorder(new EmptyBorder(12, 12, 12, 12));

        searchMedicos = new JTextField();
        estilizarCampoBusca(searchMedicos);
        searchMedicos.setToolTipText("Pesquisar por nome — resultado aparece enquanto digita");
        searchMedicos.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { pesquisarMedicos(); }
            public void removeUpdate(DocumentEvent e) { pesquisarMedicos(); }
            public void changedUpdate(DocumentEvent e) { pesquisarMedicos(); }
        });

        JButton btnPesq = LoginPanel.criarBotao("Pesquisar", COR_INFO);
        btnPesq.setPreferredSize(new Dimension(110, 32));
        btnPesq.addActionListener(e -> pesquisarMedicos());

        JPanel barraPesq = construirBarraBusca("  Pesquisar: ", searchMedicos, btnPesq);

        tblMedicos = criarTabela(modelMedicos);
        configurarLargurasColuna(tblMedicos, 45, 200, 150, 120, 160);
        tblMedicos.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && currentUser != null && currentUser.getRole() == Role.ADMIN)
                    dialogEditarMedico();
            }
        });

        btnAddMedico  = LoginPanel.criarBotao("+ Adicionar",  COR_SUCESSO);
        btnEditMedico = LoginPanel.criarBotao("✎  Editar",    COR_INFO);
        btnDelMedico  = LoginPanel.criarBotao("✕  Remover",   COR_PERIGO);
        JButton btnRef = LoginPanel.criarBotao("↻  Todos",    COR_NEUTRO);

        btnAddMedico.setToolTipText("Adicionar novo médico");
        btnEditMedico.setToolTipText("Editar médico seleccionado (ou duplo-clique na linha)");
        btnDelMedico.setToolTipText("Remover médico seleccionado");

        btnAddMedico.addActionListener(e -> dialogAdicionarMedico());
        btnEditMedico.addActionListener(e -> dialogEditarMedico());
        btnDelMedico.addActionListener(e -> removerMedico());
        btnRef.addActionListener(e -> { searchMedicos.setText(""); carregarMedicos(); });

        JPanel botoes = construirPainelBotoes(btnAddMedico, btnEditMedico, btnDelMedico, btnRef);

        painel.add(barraPesq, BorderLayout.NORTH);
        painel.add(new JScrollPane(tblMedicos), BorderLayout.CENTER);
        painel.add(botoes, BorderLayout.SOUTH);
        return painel;
    }

    // ─── Aba: Consultas ───────────────────────────────────────────────────────

    private JPanel construirAbaConsultas() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        painel.setBackground(COR_FUNDO);
        painel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Legenda de cores
        JPanel legenda = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        legenda.setOpaque(false);
        legenda.add(criarItemLegenda("Marcada",   new Color(0xC8E6C9)));
        legenda.add(criarItemLegenda("Concluída", new Color(0xBBDEFB)));
        legenda.add(criarItemLegenda("Cancelada", new Color(0xFFCDD2)));
        JLabel dica = new JLabel("  (duplo-clique numa linha para ver detalhes)");
        dica.setFont(new Font("Arial", Font.ITALIC, 11));
        dica.setForeground(new Color(0x78909C));
        legenda.add(dica);

        tblConsultas = criarTabelaConsultas();
        configurarLargurasColuna(tblConsultas, 45, 180, 180, 130, 90);
        tblConsultas.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) verDetalhesConsulta();
            }
        });

        btnMarcar    = LoginPanel.criarBotao("+ Marcar",     COR_SUCESSO);
        btnCancelar  = LoginPanel.criarBotao("✕ Cancelar",   COR_PERIGO);
        btnReagendar = LoginPanel.criarBotao("↻ Reagendar",  COR_INFO);
        btnConcluir  = LoginPanel.criarBotao("✓ Concluir",   COR_AVISO);
        JButton btnRef = LoginPanel.criarBotao("↻ Atualizar", COR_NEUTRO);

        btnMarcar.setToolTipText("Marcar nova consulta");
        btnCancelar.setToolTipText("Cancelar a consulta seleccionada");
        btnReagendar.setToolTipText("Alterar data/hora da consulta seleccionada");
        btnConcluir.setToolTipText("Registar diagnóstico e concluir consulta");

        btnMarcar.addActionListener(e -> dialogMarcarConsulta());
        btnCancelar.addActionListener(e -> cancelarConsulta());
        btnReagendar.addActionListener(e -> dialogReagendarConsulta());
        btnConcluir.addActionListener(e -> dialogConcluirConsulta());
        btnRef.addActionListener(e -> carregarConsultas());

        JPanel botoes = construirPainelBotoes(btnMarcar, btnCancelar, btnReagendar, btnConcluir, btnRef);

        painel.add(legenda, BorderLayout.NORTH);
        painel.add(new JScrollPane(tblConsultas), BorderLayout.CENTER);
        painel.add(botoes, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel criarItemLegenda(String texto, Color cor) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        item.setOpaque(false);

        JPanel bolinha = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(cor.darker());
                g2.fillOval(0, 2, 10, 10);
                g2.dispose();
            }
        };
        bolinha.setPreferredSize(new Dimension(12, 14));
        bolinha.setOpaque(false);

        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Arial", Font.PLAIN, 12));
        lbl.setForeground(new Color(0x546E7A));

        item.add(bolinha);
        item.add(lbl);
        return item;
    }

    // ─── Aba: Histórico ───────────────────────────────────────────────────────

    private JPanel construirAbaHistorico() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        painel.setBackground(COR_FUNDO);
        painel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JLabel info = new JLabel(
            "  Registo completo de consultas realizadas — diagnósticos, observações e receitas médicas.",
            SwingConstants.LEFT
        );
        info.setFont(new Font("Arial", Font.ITALIC, 12));
        info.setForeground(new Color(0x546E7A));
        info.setBorder(new EmptyBorder(0, 0, 6, 0));

        tblHistorico = criarTabela(modelHistorico);
        configurarLargurasColuna(tblHistorico, 45, 150, 150, 130, 200, 200, 180);

        JButton btnRef = LoginPanel.criarBotao("↻ Atualizar Histórico", COR_NEUTRO);
        btnRef.addActionListener(e -> carregarHistorico());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER));
        botoes.setOpaque(false);
        botoes.add(btnRef);

        painel.add(info,   BorderLayout.NORTH);
        painel.add(new JScrollPane(tblHistorico), BorderLayout.CENTER);
        painel.add(botoes, BorderLayout.SOUTH);
        return painel;
    }

    // ─── Carregamento de dados ────────────────────────────────────────────────

    private void carregarTudo() {
        carregarPacientes();
        carregarMedicos();
        carregarConsultas();
        carregarHistorico();
        atualizarEstatisticas();
    }

    private void carregarPacientes() {
        modelPacientes.setRowCount(0);
        for (Patient p : db.listPatients())
            modelPacientes.addRow(new Object[]{
                p.getId(), p.getName(), p.getAge(), p.getSex(), p.getPhone(), p.getAddress()
            });
    }

    private void carregarMedicos() {
        modelMedicos.setRowCount(0);
        for (Doctor d : db.listDoctors())
            modelMedicos.addRow(new Object[]{
                d.getId(), d.getName(), d.getSpecialty(), d.getPhone(), d.getSchedule()
            });
    }

    private void carregarConsultas() {
        modelConsultas.setRowCount(0);
        List<Patient> pacientes = db.listPatients();
        List<Doctor>  medicos   = db.listDoctors();
        for (Appointment a : db.listAppointments()) {
            modelConsultas.addRow(new Object[]{
                a.getId(),
                encontrarNomePaciente(pacientes, a.getPatientId()),
                encontrarNomeMedico(medicos, a.getDoctorId()),
                a.getDateTime().format(DTF_EXIBIR),
                traduzirEstado(a.getStatus())
            });
        }
    }

    private void carregarHistorico() {
        modelHistorico.setRowCount(0);
        List<Patient> pacientes = db.listPatients();
        List<Doctor>  medicos   = db.listDoctors();
        for (Appointment a : db.listAppointments()) {
            if (a.getStatus() != AppointmentStatus.COMPLETED) continue;
            modelHistorico.addRow(new Object[]{
                a.getId(),
                encontrarNomePaciente(pacientes, a.getPatientId()),
                encontrarNomeMedico(medicos, a.getDoctorId()),
                a.getDateTime().format(DTF_EXIBIR),
                a.getDiagnosis(), a.getObservations(), a.getPrescription()
            });
        }
    }

    // ─── Pesquisa em tempo real ───────────────────────────────────────────────

    private void pesquisarPacientes() {
        String q = searchPacientes.getText().trim();
        modelPacientes.setRowCount(0);
        List<Patient> lista = q.isEmpty() ? db.listPatients() : db.searchPatients(q);
        for (Patient p : lista)
            modelPacientes.addRow(new Object[]{
                p.getId(), p.getName(), p.getAge(), p.getSex(), p.getPhone(), p.getAddress()
            });
    }

    private void pesquisarMedicos() {
        String q = searchMedicos.getText().trim();
        modelMedicos.setRowCount(0);
        List<Doctor> lista = q.isEmpty() ? db.listDoctors() : db.searchDoctors(q);
        for (Doctor d : lista)
            modelMedicos.addRow(new Object[]{
                d.getId(), d.getName(), d.getSpecialty(), d.getPhone(), d.getSchedule()
            });
    }

    // ─── Diálogo com validação em loop ────────────────────────────────────────

    /**
     * Mostra um diálogo com validação em loop.
     *
     * O lambda {@code validar} é executado quando o utilizador clica OK.
     * Retorna null se os dados são válidos; caso contrário retorna a mensagem de erro.
     * O diálogo re-abre com a mensagem de erro visível até que os dados sejam válidos
     * ou o utilizador cancele.
     */
    private boolean dialogComValidacao(String titulo, JPanel form, JLabel erroLabel, Supplier<String> validar) {
        JPanel total = new JPanel(new BorderLayout(0, 6));
        total.add(form,      BorderLayout.CENTER);
        total.add(erroLabel, BorderLayout.SOUTH);

        while (true) {
            int res = JOptionPane.showConfirmDialog(this, total, titulo,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res != JOptionPane.OK_OPTION) return false;

            String erro = validar.get();
            if (erro == null) return true; // válido!
            erroLabel.setText("<html><font color='#C62828'><b>⚠  " + erro + "</b></font></html>");
        }
    }

    private JLabel criarLabelErro() {
        JLabel lbl = new JLabel(" ");
        lbl.setFont(new Font("Arial", Font.PLAIN, 12));
        lbl.setBorder(new EmptyBorder(4, 8, 4, 8));
        return lbl;
    }

    // ─── Diálogos: Pacientes ──────────────────────────────────────────────────

    private void dialogAdicionarPaciente() {
        JTextField fNome  = Validadores.campoTexto(22);
        JTextField fIdade = Validadores.campoDígitos(5);   // só aceita números!
        JComboBox<String> fSexo = new JComboBox<>(new String[]{"Masculino (M)", "Feminino (F)", "Outro (O)"});
        JTextField fTel   = Validadores.campoTelefone(15); // só aceita formato de tel!
        JTextField fEnde  = Validadores.campoTexto(25);
        JLabel erroLabel  = criarLabelErro();

        fNome.setToolTipText("Nome completo do paciente");
        fIdade.setToolTipText("Apenas números (0–150)");
        fTel.setToolTipText("Ex: +258 84 000 0000");

        JPanel form = construirForm(
            "Nome *:",     fNome,
            "Idade *:",    fIdade,
            "Sexo:",       fSexo,
            "Telefone:",   fTel,
            "Endereço:",   fEnde
        );

        boolean ok = dialogComValidacao("Adicionar Paciente", form, erroLabel, () -> {
            Validadores.limparErros(fNome, fIdade, fTel);
            if (fNome.getText().trim().length() < 2) {
                Validadores.marcarErro(fNome);
                return "O nome deve ter pelo menos 2 caracteres.";
            }
            if (fIdade.getText().trim().isEmpty()) {
                Validadores.marcarErro(fIdade);
                return "A idade é obrigatória (campo aceita apenas números).";
            }
            int idade = Integer.parseInt(fIdade.getText().trim());
            if (idade < 0 || idade > 150) {
                Validadores.marcarErro(fIdade);
                return "Idade inválida — deve estar entre 0 e 150.";
            }
            return null;
        });

        if (ok) {
            try {
                String sexoLetra = extrairLetraSexo(fSexo);
                db.addPatient(fNome.getText().trim(),
                    Integer.parseInt(fIdade.getText().trim()),
                    sexoLetra, fTel.getText().trim(), fEnde.getText().trim());
                carregarPacientes();
                atualizarEstatisticas();
                mostrarSucesso("Paciente \"" + fNome.getText().trim() + "\" adicionado.");
            } catch (Exception ex) {
                erro("Erro ao adicionar paciente: " + ex.getMessage());
            }
        }
    }

    private void dialogEditarPaciente() {
        int row = tblPacientes.getSelectedRow();
        if (row < 0) { aviso("Selecione um paciente na tabela primeiro."); return; }
        int id = (int) tblPacientes.getValueAt(row, 0);
        var opt = db.findPatient(id);
        if (opt.isEmpty()) return;
        Patient p = opt.get();

        JTextField fNome  = Validadores.campoTexto(22);   fNome.setText(p.getName());
        JTextField fIdade = Validadores.campoDígitos(5);   fIdade.setText(String.valueOf(p.getAge()));
        JComboBox<String> fSexo = new JComboBox<>(new String[]{"Masculino (M)", "Feminino (F)", "Outro (O)"});
        if ("F".equalsIgnoreCase(p.getSex())) fSexo.setSelectedIndex(1);
        else if ("O".equalsIgnoreCase(p.getSex())) fSexo.setSelectedIndex(2);
        JTextField fTel  = Validadores.campoTelefone(15); fTel.setText(p.getPhone());
        JTextField fEnde = Validadores.campoTexto(25);    fEnde.setText(p.getAddress());
        JLabel erroLabel = criarLabelErro();

        fIdade.setToolTipText("Apenas números (0–150)");
        fTel.setToolTipText("Ex: +258 84 000 0000");

        JPanel form = construirForm(
            "Nome *:",     fNome,
            "Idade *:",    fIdade,
            "Sexo:",       fSexo,
            "Telefone:",   fTel,
            "Endereço:",   fEnde
        );

        boolean ok = dialogComValidacao("Editar Paciente — " + p.getName(), form, erroLabel, () -> {
            Validadores.limparErros(fNome, fIdade);
            if (fNome.getText().trim().length() < 2) {
                Validadores.marcarErro(fNome);
                return "O nome deve ter pelo menos 2 caracteres.";
            }
            if (fIdade.getText().trim().isEmpty()) {
                Validadores.marcarErro(fIdade);
                return "A idade é obrigatória.";
            }
            int idade = Integer.parseInt(fIdade.getText().trim());
            if (idade < 0 || idade > 150) {
                Validadores.marcarErro(fIdade);
                return "Idade inválida — deve estar entre 0 e 150.";
            }
            return null;
        });

        if (ok) {
            try {
                p.setName(fNome.getText().trim());
                p.setAge(Integer.parseInt(fIdade.getText().trim()));
                p.setSex(extrairLetraSexo(fSexo));
                p.setPhone(fTel.getText().trim());
                p.setAddress(fEnde.getText().trim());
                db.updatePatient(p);
                carregarPacientes();
                mostrarSucesso("Paciente \"" + p.getName() + "\" actualizado.");
            } catch (Exception ex) {
                erro("Erro ao actualizar paciente: " + ex.getMessage());
            }
        }
    }

    private void removerPaciente() {
        int row = tblPacientes.getSelectedRow();
        if (row < 0) { aviso("Selecione um paciente na tabela primeiro."); return; }
        String nome = (String) tblPacientes.getValueAt(row, 1);
        int conf = JOptionPane.showConfirmDialog(this,
            "Remover o paciente \"" + nome + "\"?\nEsta acção não pode ser desfeita.",
            "Confirmar Remoção", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (conf == JOptionPane.YES_OPTION) {
            db.removePatient((int) tblPacientes.getValueAt(row, 0));
            carregarPacientes();
            carregarConsultas();
            atualizarEstatisticas();
            mostrarSucesso("Paciente \"" + nome + "\" removido.");
        }
    }

    // ─── Diálogos: Médicos ────────────────────────────────────────────────────

    private void dialogAdicionarMedico() {
        JTextField fNome  = Validadores.campoTexto(22);
        JTextField fEspec = Validadores.campoTexto(22);
        JTextField fTel   = Validadores.campoTelefone(15);
        JTextField fHor   = Validadores.campoTexto(22); fHor.setText("Seg-Sex 08:00-17:00");
        JLabel erroLabel  = criarLabelErro();

        fTel.setToolTipText("Ex: +258 21 000 000");
        fHor.setToolTipText("Horário de atendimento — ex: Seg-Sex 08:00-17:00");

        JPanel form = construirForm(
            "Nome *:",          fNome,
            "Especialidade *:", fEspec,
            "Telefone:",        fTel,
            "Horário:",         fHor
        );

        boolean ok = dialogComValidacao("Adicionar Médico", form, erroLabel, () -> {
            Validadores.limparErros(fNome, fEspec);
            if (fNome.getText().trim().length() < 2) {
                Validadores.marcarErro(fNome);
                return "O nome deve ter pelo menos 2 caracteres.";
            }
            if (fEspec.getText().trim().isEmpty()) {
                Validadores.marcarErro(fEspec);
                return "A especialidade é obrigatória.";
            }
            return null;
        });

        if (ok) {
            try {
                db.addDoctor(fNome.getText().trim(), fEspec.getText().trim(),
                    fTel.getText().trim(), fHor.getText().trim());
                carregarMedicos();
                atualizarEstatisticas();
                mostrarSucesso("Médico \"" + fNome.getText().trim() + "\" adicionado.");
            } catch (Exception ex) {
                erro("Erro ao adicionar médico: " + ex.getMessage());
            }
        }
    }

    private void dialogEditarMedico() {
        int row = tblMedicos.getSelectedRow();
        if (row < 0) { aviso("Selecione um médico na tabela primeiro."); return; }
        int id = (int) tblMedicos.getValueAt(row, 0);
        var opt = db.findDoctor(id);
        if (opt.isEmpty()) return;
        Doctor d = opt.get();

        JTextField fNome  = Validadores.campoTexto(22);   fNome.setText(d.getName());
        JTextField fEspec = Validadores.campoTexto(22);   fEspec.setText(d.getSpecialty());
        JTextField fTel   = Validadores.campoTelefone(15); fTel.setText(d.getPhone());
        JTextField fHor   = Validadores.campoTexto(22);   fHor.setText(d.getSchedule());
        JLabel erroLabel  = criarLabelErro();

        JPanel form = construirForm(
            "Nome *:",          fNome,
            "Especialidade *:", fEspec,
            "Telefone:",        fTel,
            "Horário:",         fHor
        );

        boolean ok = dialogComValidacao("Editar Médico — " + d.getName(), form, erroLabel, () -> {
            Validadores.limparErros(fNome, fEspec);
            if (fNome.getText().trim().length() < 2) {
                Validadores.marcarErro(fNome);
                return "O nome deve ter pelo menos 2 caracteres.";
            }
            if (fEspec.getText().trim().isEmpty()) {
                Validadores.marcarErro(fEspec);
                return "A especialidade é obrigatória.";
            }
            return null;
        });

        if (ok) {
            try {
                d.setName(fNome.getText().trim());
                d.setSpecialty(fEspec.getText().trim());
                d.setPhone(fTel.getText().trim());
                d.setSchedule(fHor.getText().trim());
                db.updateDoctor(d);
                carregarMedicos();
                mostrarSucesso("Médico \"" + d.getName() + "\" actualizado.");
            } catch (Exception ex) {
                erro("Erro ao actualizar médico: " + ex.getMessage());
            }
        }
    }

    private void removerMedico() {
        int row = tblMedicos.getSelectedRow();
        if (row < 0) { aviso("Selecione um médico na tabela primeiro."); return; }
        String nome = (String) tblMedicos.getValueAt(row, 1);
        int conf = JOptionPane.showConfirmDialog(this,
            "Remover o médico \"" + nome + "\"?\nEsta acção não pode ser desfeita.",
            "Confirmar Remoção", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (conf == JOptionPane.YES_OPTION) {
            db.removeDoctor((int) tblMedicos.getValueAt(row, 0));
            carregarMedicos();
            carregarConsultas();
            atualizarEstatisticas();
            mostrarSucesso("Médico \"" + nome + "\" removido.");
        }
    }

    // ─── Diálogos: Consultas ──────────────────────────────────────────────────

    /** Seletor de data com JSpinner — sem digitar texto. */
    private JSpinner criarSpinnerData(LocalDateTime inicial) {
        Date d = Date.from(inicial.toLocalDate().atStartOfDay(ZoneId.systemDefault()).toInstant());
        SpinnerDateModel model = new SpinnerDateModel(d, null, null, Calendar.DAY_OF_MONTH);
        JSpinner sp = new JSpinner(model);
        sp.setEditor(new JSpinner.DateEditor(sp, "dd/MM/yyyy"));
        sp.setFont(new Font("Arial", Font.PLAIN, 13));
        sp.setPreferredSize(new Dimension(130, 32));
        return sp;
    }

    /** Combo de horas (00–23). */
    private JComboBox<String> criarComboHoras(int seleccionado) {
        String[] horas = new String[24];
        for (int i = 0; i < 24; i++) horas[i] = String.format("%02d", i);
        JComboBox<String> cb = new JComboBox<>(horas);
        cb.setSelectedItem(String.format("%02d", seleccionado));
        cb.setFont(new Font("Arial", Font.PLAIN, 13));
        return cb;
    }

    /** Combo de minutos (00, 05, 10, ... 55). */
    private JComboBox<String> criarComboMinutos(int seleccionado) {
        JComboBox<String> cb = new JComboBox<>(
            new String[]{"00","05","10","15","20","25","30","35","40","45","50","55"});
        cb.setSelectedItem(String.format("%02d", (seleccionado / 5) * 5));
        cb.setFont(new Font("Arial", Font.PLAIN, 13));
        return cb;
    }

    /** Converte os valores dos spinners numa LocalDateTime. */
    private LocalDateTime spinnerParaDT(JSpinner spData, JComboBox<String> cbH, JComboBox<String> cbM) {
        Date d = (Date) spData.getValue();
        int h = Integer.parseInt((String) cbH.getSelectedItem());
        int m = Integer.parseInt((String) cbM.getSelectedItem());
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
            .withHour(h).withMinute(m).withSecond(0).withNano(0);
    }

    /** Painel inline com combo de hora e minuto. */
    private JPanel painelHoraMin(JComboBox<String> cbH, JComboBox<String> cbM) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setOpaque(false);
        p.add(cbH);
        p.add(new JLabel("h"));
        p.add(cbM);
        p.add(new JLabel("min"));
        return p;
    }

    private void dialogMarcarConsulta() {
        List<Patient> pacientes = db.listPatients();
        List<Doctor>  medicos   = db.listDoctors();
        if (pacientes.isEmpty()) { aviso("Não há pacientes cadastrados. Adicione um primeiro."); return; }
        if (medicos.isEmpty())   { aviso("Não há médicos cadastrados. Adicione um primeiro."); return; }

        JComboBox<String> cbPac = new JComboBox<>();
        for (Patient p : pacientes) cbPac.addItem("[" + p.getId() + "]  " + p.getName());

        JComboBox<String> cbDoc = new JComboBox<>();
        for (Doctor d : medicos)
            cbDoc.addItem("[" + d.getId() + "]  " + d.getName() + " — " + d.getSpecialty());

        LocalDateTime amanha = LocalDateTime.now().plusDays(1).withHour(9).withMinute(0);
        JSpinner spData       = criarSpinnerData(amanha);
        JComboBox<String> cbH = criarComboHoras(9);
        JComboBox<String> cbM = criarComboMinutos(0);

        JPanel form = construirForm(
            "Paciente:",  cbPac,
            "Médico:",    cbDoc,
            "Data:",      spData,
            "Hora:",      painelHoraMin(cbH, cbM)
        );

        if (confirmar("Marcar Nova Consulta", form)) {
            int pid = pacientes.get(cbPac.getSelectedIndex()).getId();
            int did = medicos.get(cbDoc.getSelectedIndex()).getId();
            LocalDateTime dt = spinnerParaDT(spData, cbH, cbM);
            db.scheduleAppointment(pid, did, dt);
            carregarConsultas();
            atualizarEstatisticas();
            mostrarSucesso("Consulta marcada para " + dt.format(DTF_EXIBIR) + ".");
        }
    }

    private void cancelarConsulta() {
        int row = tblConsultas.getSelectedRow();
        if (row < 0) { aviso("Selecione uma consulta na tabela primeiro."); return; }
        String estado = (String) tblConsultas.getValueAt(row, 4);
        if ("Cancelada".equals(estado)) { aviso("Esta consulta já está cancelada."); return; }
        if ("Concluída".equals(estado)) { aviso("Não é possível cancelar uma consulta já concluída."); return; }

        int conf = JOptionPane.showConfirmDialog(this,
            "Cancelar a consulta de " + tblConsultas.getValueAt(row, 1) + "?",
            "Confirmar Cancelamento", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (conf == JOptionPane.YES_OPTION) {
            db.cancelAppointment((int) tblConsultas.getValueAt(row, 0));
            carregarConsultas();
            atualizarEstatisticas();
            mostrarSucesso("Consulta cancelada.");
        }
    }

    private void dialogReagendarConsulta() {
        int row = tblConsultas.getSelectedRow();
        if (row < 0) { aviso("Selecione uma consulta na tabela primeiro."); return; }
        String estado = (String) tblConsultas.getValueAt(row, 4);
        if ("Concluída".equals(estado)) { aviso("Não é possível reagendar uma consulta já concluída."); return; }
        if ("Cancelada".equals(estado)) { aviso("Não é possível reagendar uma consulta cancelada."); return; }

        LocalDateTime amanha = LocalDateTime.now().plusDays(1).withHour(9).withMinute(0);
        JSpinner spData       = criarSpinnerData(amanha);
        JComboBox<String> cbH = criarComboHoras(9);
        JComboBox<String> cbM = criarComboMinutos(0);

        JPanel form = construirForm(
            "Nova Data:",  spData,
            "Nova Hora:",  painelHoraMin(cbH, cbM)
        );

        if (confirmar("Reagendar Consulta", form)) {
            LocalDateTime dt = spinnerParaDT(spData, cbH, cbM);
            db.rescheduleAppointment((int) tblConsultas.getValueAt(row, 0), dt);
            carregarConsultas();
            mostrarSucesso("Consulta reagendada para " + dt.format(DTF_EXIBIR) + ".");
        }
    }

    private void dialogConcluirConsulta() {
        int row = tblConsultas.getSelectedRow();
        if (row < 0) { aviso("Selecione uma consulta na tabela primeiro."); return; }
        String estado = (String) tblConsultas.getValueAt(row, 4);
        if ("Concluída".equals(estado)) { aviso("Esta consulta já foi concluída."); return; }
        if ("Cancelada".equals(estado)) { aviso("Não é possível concluir uma consulta cancelada."); return; }

        JTextArea taDiag = criarAreaTexto();
        JTextArea taObs  = criarAreaTexto();
        JTextArea taRec  = criarAreaTexto();

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.fill   = GridBagConstraints.BOTH;
        c.weightx = 1.0;

        c.gridy = 0; c.gridx = 0; c.weightx = 0; c.weighty = 0;
        form.add(rotuloBold("Diagnóstico:"), c);
        c.gridx = 1; c.weightx = 1; c.weighty = 1;
        form.add(new JScrollPane(taDiag), c);

        c.gridy = 1; c.gridx = 0; c.weightx = 0; c.weighty = 0;
        form.add(rotuloBold("Observações:"), c);
        c.gridx = 1; c.weightx = 1; c.weighty = 1;
        form.add(new JScrollPane(taObs), c);

        c.gridy = 2; c.gridx = 0; c.weightx = 0; c.weighty = 0;
        form.add(rotuloBold("Receita:"), c);
        c.gridx = 1; c.weightx = 1; c.weighty = 1;
        form.add(new JScrollPane(taRec), c);

        if (confirmar("Concluir Consulta — Dados Clínicos", form)) {
            db.completeAppointment(
                (int) tblConsultas.getValueAt(row, 0),
                taDiag.getText().trim(),
                taObs.getText().trim(),
                taRec.getText().trim()
            );
            carregarConsultas();
            carregarHistorico();
            atualizarEstatisticas();
            mostrarSucesso("Consulta concluída e registada no histórico.");
        }
    }

    /** Mostra detalhes da consulta seleccionada (duplo-clique). */
    private void verDetalhesConsulta() {
        int row = tblConsultas.getSelectedRow();
        if (row < 0) return;
        String info = String.format(
            "<html><b>Consulta #%d</b><br><br>" +
            "Paciente: %s<br>Médico: %s<br>Data: %s<br>Estado: <b>%s</b></html>",
            tblConsultas.getValueAt(row, 0),
            tblConsultas.getValueAt(row, 1),
            tblConsultas.getValueAt(row, 2),
            tblConsultas.getValueAt(row, 3),
            tblConsultas.getValueAt(row, 4)
        );
        JOptionPane.showMessageDialog(this, info, "Detalhes da Consulta", JOptionPane.INFORMATION_MESSAGE);
    }

    // ─── Controlo de acesso por perfil ────────────────────────────────────────

    public void setLoggedUser(User user) {
        this.currentUser = user;
        String perfil;
        if (user.getRole() == Role.ADMIN)             perfil = "Administrador";
        else if (user.getRole() == Role.RECEPTIONIST) perfil = "Recepcionista";
        else                                          perfil = "Médico";
        userBadge.setText(user.getUsername() + "   |   " + perfil);

        boolean isAdmin = user.getRole() == Role.ADMIN;
        boolean isRecep = user.getRole() == Role.RECEPTIONIST;
        boolean isDoc   = user.getRole() == Role.DOCTOR;

        btnAddPaciente.setVisible(isAdmin || isRecep);
        btnEditPaciente.setVisible(isAdmin || isRecep);
        btnDelPaciente.setVisible(isAdmin);

        btnAddMedico.setVisible(isAdmin);
        btnEditMedico.setVisible(isAdmin);
        btnDelMedico.setVisible(isAdmin);

        btnMarcar.setVisible(isAdmin || isRecep);
        btnCancelar.setVisible(isAdmin || isRecep);
        btnReagendar.setVisible(isAdmin || isRecep);
        btnConcluir.setVisible(isAdmin || isDoc);

        carregarTudo();
    }

    private void fazerLogout() {
        if (currentUser == null) return;
        currentUser = null;
        userBadge.setText("—");
        cards.show(root, "login");
    }

    // ─── Criação de tabelas ───────────────────────────────────────────────────

    /** Tabela padrão com cabeçalho azul e linhas zebra. */
    private JTable criarTabela(DefaultTableModel model) {
        JTable tabela = new JTable(model);
        tabela.setRowHeight(28);
        tabela.setFont(new Font("Arial", Font.PLAIN, 13));
        tabela.setSelectionBackground(new Color(0xBBDEFB));
        tabela.setSelectionForeground(Color.BLACK);
        tabela.setGridColor(new Color(0xE0E0E0));
        tabela.setShowGrid(true);
        tabela.setFillsViewportHeight(true);
        tabela.getTableHeader().setReorderingAllowed(false);

        // Cabeçalho azul com texto branco
        tabela.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            { setHorizontalAlignment(SwingConstants.LEFT); setOpaque(true); }
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean focus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, focus, row, col);
                lbl.setBackground(COR_PRIMARIA);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(new Font("Arial", Font.BOLD, 13));
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 1, new Color(0x1976D2)));
                return lbl;
            }
        });
        tabela.getTableHeader().setPreferredSize(new Dimension(0, 32));

        // Linhas zebra branco / azul muito claro
        tabela.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean focus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, focus, row, col);
                if (!sel) {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF0F7FF));
                    lbl.setForeground(new Color(0x212121));
                }
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return lbl;
            }
        });
        return tabela;
    }

    /**
     * Tabela de consultas com linhas coloridas por estado:
     *  - Marcada   → verde suave
     *  - Concluída → azul suave
     *  - Cancelada → vermelho suave
     */
    private JTable criarTabelaConsultas() {
        JTable tabela = criarTabela(modelConsultas);
        tabela.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean focus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, focus, row, col);
                if (!sel) {
                    String estado = (String) t.getValueAt(row, 4);
                    if ("Marcada".equals(estado)) {
                        lbl.setBackground(new Color(0xE8F5E9));
                        lbl.setForeground(new Color(0x1B5E20));
                    } else if ("Concluída".equals(estado)) {
                        lbl.setBackground(new Color(0xE3F2FD));
                        lbl.setForeground(new Color(0x0D47A1));
                    } else if ("Cancelada".equals(estado)) {
                        lbl.setBackground(new Color(0xFFEBEE));
                        lbl.setForeground(new Color(0xB71C1C));
                    } else {
                        lbl.setBackground(Color.WHITE);
                        lbl.setForeground(new Color(0x212121));
                    }
                }
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return lbl;
            }
        });
        return tabela;
    }

    // ─── Utilitários de layout ────────────────────────────────────────────────

    private JPanel construirForm(Object... pares) {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.fill   = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < pares.length; i += 2) {
            int linha = i / 2;
            c.gridx = 0; c.gridy = linha; c.weightx = 0;
            form.add(rotuloBold(pares[i].toString()), c);
            c.gridx = 1; c.weightx = 1;
            form.add((Component) pares[i + 1], c);
        }
        return form;
    }

    private JPanel construirBarraBusca(String rotulo, JTextField campo, JButton btn) {
        JPanel p = new JPanel(new BorderLayout(6, 0));
        p.setOpaque(false);
        p.add(new JLabel(rotulo), BorderLayout.WEST);
        p.add(campo,              BorderLayout.CENTER);
        p.add(btn,                BorderLayout.EAST);
        return p;
    }

    private JPanel construirPainelBotoes(JButton... botoes) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        p.setOpaque(false);
        for (JButton b : botoes) p.add(b);
        return p;
    }

    private void configurarLargurasColuna(JTable tabela, int... larguras) {
        for (int i = 0; i < larguras.length && i < tabela.getColumnCount(); i++)
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
    }

    private JLabel rotuloBold(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Arial", Font.BOLD, 13));
        return lbl;
    }

    private void estilizarCampoBusca(JTextField campo) {
        campo.setFont(new Font("Arial", Font.PLAIN, 13));
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xCCCCCC)),
            new EmptyBorder(4, 8, 4, 8)));
    }

    private JTextArea criarAreaTexto() {
        JTextArea ta = new JTextArea(3, 30);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setFont(new Font("Arial", Font.PLAIN, 13));
        ta.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xCCCCCC)),
            new EmptyBorder(4, 8, 4, 8)));
        return ta;
    }

    private boolean confirmar(String titulo, Object conteudo) {
        return JOptionPane.showConfirmDialog(
            this, conteudo, titulo,
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        ) == JOptionPane.OK_OPTION;
    }

    private void aviso(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private void erro(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    // ─── Utilitários de dados ─────────────────────────────────────────────────

    private String extrairLetraSexo(JComboBox<String> cb) {
        String s = cb.getSelectedItem().toString();
        return s.substring(s.indexOf('(') + 1, s.indexOf(')'));
    }

    private String traduzirEstado(AppointmentStatus status) {
        if (status == AppointmentStatus.SCHEDULED) return "Marcada";
        if (status == AppointmentStatus.COMPLETED) return "Concluída";
        if (status == AppointmentStatus.CANCELLED) return "Cancelada";
        return status.toString();
    }

    private String encontrarNomePaciente(List<Patient> lista, int id) {
        for (Patient p : lista) if (p.getId() == id) return p.getName();
        return "ID " + id;
    }

    private String encontrarNomeMedico(List<Doctor> lista, int id) {
        for (Doctor d : lista) if (d.getId() == id) return d.getName();
        return "ID " + id;
    }
}
