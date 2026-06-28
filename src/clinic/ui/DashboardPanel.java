package clinic.ui;

import clinic.model.*;
import clinic.service.DatabaseService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Dashboard principal — exibido após autenticação bem-sucedida.
 *
 * Organiza todas as funcionalidades em 4 abas:
 *  1. Pacientes   → cadastro, edição, remoção e pesquisa
 *  2. Médicos     → cadastro, edição, remoção e pesquisa
 *  3. Consultas   → agendamento, cancelamento, reagendamento e conclusão
 *  4. Histórico   → registo completo de consultas realizadas (diagnóstico + receita)
 *
 * Controlo de acesso por perfil (Role):
 *  • ADMIN        → acesso e edição total em todas as abas
 *  • RECEPTIONIST → gere pacientes, marca/cancela/reagenda consultas; vê médicos
 *  • DOCTOR       → vê pacientes e médicos; conclui consultas; vê histórico completo
 *
 * Design:
 *  - Tabelas com linhas alternadas (zebra) para melhor legibilidade
 *  - Botões arredondados com cores semânticas (verde=adicionar, vermelho=remover, etc.)
 *  - Pesquisa em tempo real para pacientes e médicos
 *  - Formulários de consulta usam dropdowns (sem necessidade de saber IDs)
 */
public class DashboardPanel extends JPanel {

    // ─── Serviço de base de dados ─────────────────────────────────────────────
    private final DatabaseService db;

    // ─── Navegação ────────────────────────────────────────────────────────────
    private final JPanel root;
    private final CardLayout cards;

    // ─── Utilizador autenticado actualmente ──────────────────────────────────
    // Actualizado pelo GuiApp sempre que há login; determina permissões visíveis
    private User currentUser;
    private JLabel userBadge; // exibido na barra de topo: "nome | perfil"

    // ─── Formatadores de data/hora ────────────────────────────────────────────
    // DTF_EXIBIR → formato amigável para mostrar nas tabelas
    // DTF_ENTRADA → formato de entrada nos formulários (padrão ISO)
    private static final DateTimeFormatter DTF_EXIBIR  = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DTF_ENTRADA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // ─── Modelos das tabelas (fonte de dados para cada JTable) ────────────────
    // isCellEditable → false em todos: o utilizador não pode editar directamente nas células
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

    // ─── Instâncias das tabelas Swing ─────────────────────────────────────────
    private JTable tblPacientes, tblMedicos, tblConsultas, tblHistorico;

    // ─── Botões cuja visibilidade depende do perfil ───────────────────────────
    private JButton btnAddPaciente, btnEditPaciente, btnDelPaciente;
    private JButton btnAddMedico,   btnEditMedico,   btnDelMedico;
    private JButton btnMarcar, btnCancelar, btnReagendar, btnConcluir;

    // ─── Campos de pesquisa ───────────────────────────────────────────────────
    private JTextField searchPacientes, searchMedicos;

    // ─── Cores do tema (importadas do LoginPanel para consistência) ───────────
    private static final Color COR_PRIMARIA = LoginPanel.COR_PRIMARIA;
    private static final Color COR_FUNDO    = LoginPanel.COR_FUNDO;
    private static final Color COR_SUCESSO  = new Color(0x2E7D32); // verde — adicionar
    private static final Color COR_PERIGO   = new Color(0xC62828); // vermelho — remover/cancelar
    private static final Color COR_INFO     = new Color(0x1565C0); // azul — editar/pesquisar
    private static final Color COR_AVISO    = new Color(0x6A1B9A); // roxo — concluir consulta
    private static final Color COR_NEUTRO   = new Color(0x455A64); // cinza-azul — refresh/sair

    // ─── Constructor ──────────────────────────────────────────────────────────

    /**
     * Constrói o dashboard.
     *
     * @param root   painel raiz (CardLayout) para poder voltar ao login
     * @param cards  gestor de layout para navegação
     * @param db     serviço de base de dados partilhado com o LoginPanel
     */
    public DashboardPanel(JPanel root, CardLayout cards, DatabaseService db) {
        this.root  = root;
        this.cards = cards;
        this.db    = db;
        setLayout(new BorderLayout());
        setBackground(COR_FUNDO);
        construirInterface();
    }

    // ─── Construção da interface ──────────────────────────────────────────────

    /** Monta a estrutura geral: barra de topo + painel de abas. */
    private void construirInterface() {
        add(construirBarraTopo(), BorderLayout.NORTH);
        add(construirAbas(),     BorderLayout.CENTER);
    }

    /**
     * Barra superior azul com nome da aplicação, badge do utilizador e botão de logout.
     * O badge é actualizado em setLoggedUser() após cada autenticação.
     */
    private JPanel construirBarraTopo() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(COR_PRIMARIA);
        barra.setBorder(new EmptyBorder(10, 20, 10, 20));
        barra.setPreferredSize(new Dimension(0, 60));

        // Nome da aplicação (lado esquerdo)
        JLabel nomApp = new JLabel("♥  Clínica MediCare — Dashboard");
        nomApp.setFont(new Font("Arial", Font.BOLD, 16));
        nomApp.setForeground(Color.WHITE);

        // Badge do utilizador + botão logout (lado direito)
        JPanel ladoDireito = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 5));
        ladoDireito.setOpaque(false);

        userBadge = new JLabel("—");
        userBadge.setFont(new Font("Arial", Font.PLAIN, 13));
        userBadge.setForeground(new Color(0xBBDEFB));

        // Separador vertical decorativo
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

    /** Cria o painel de abas com ícones e as quatro secções da aplicação. */
    private JTabbedPane construirAbas() {
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(new Font("Arial", Font.BOLD, 13));
        tabs.setBackground(COR_FUNDO);

        // Cada aba tem um ícone Unicode + espaçamento para melhor leitura
        // Nomes simples sem emojis para compatibilidade com fontes Windows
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

        // Barra de pesquisa no topo
        searchPacientes = new JTextField();
        searchPacientes.setFont(new Font("Arial", Font.PLAIN, 13));
        searchPacientes.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xCCCCCC)),
            new EmptyBorder(4, 8, 4, 8)
        ));
        JButton btnPesq = LoginPanel.criarBotao("Pesquisar", COR_INFO);
        btnPesq.setPreferredSize(new Dimension(110, 32));
        btnPesq.addActionListener(e -> pesquisarPacientes());
        searchPacientes.addActionListener(e -> pesquisarPacientes());

        JPanel barraPesq = new JPanel(new BorderLayout(6, 0));
        barraPesq.setOpaque(false);
        barraPesq.add(new JLabel("  Pesquisar: "), BorderLayout.WEST);
        barraPesq.add(searchPacientes, BorderLayout.CENTER);
        barraPesq.add(btnPesq,         BorderLayout.EAST);

        // Tabela de pacientes
        tblPacientes = criarTabela(modelPacientes);

        // Botões de ação
        btnAddPaciente  = LoginPanel.criarBotao("+ Adicionar", COR_SUCESSO);
        btnEditPaciente = LoginPanel.criarBotao("✎  Editar",   COR_INFO);
        btnDelPaciente  = LoginPanel.criarBotao("✕  Remover",  COR_PERIGO);
        JButton btnRef  = LoginPanel.criarBotao("↻  Todos",    COR_NEUTRO);

        btnAddPaciente.addActionListener(e -> dialogAdicionarPaciente());
        btnEditPaciente.addActionListener(e -> dialogEditarPaciente());
        btnDelPaciente.addActionListener(e -> removerPaciente());
        btnRef.addActionListener(e -> { searchPacientes.setText(""); carregarPacientes(); });

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        botoes.setOpaque(false);
        botoes.add(btnAddPaciente); botoes.add(btnEditPaciente);
        botoes.add(btnDelPaciente); botoes.add(btnRef);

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
        searchMedicos.setFont(new Font("Arial", Font.PLAIN, 13));
        searchMedicos.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xCCCCCC)),
            new EmptyBorder(4, 8, 4, 8)
        ));
        JButton btnPesq = LoginPanel.criarBotao("Pesquisar", COR_INFO);
        btnPesq.setPreferredSize(new Dimension(110, 32));
        btnPesq.addActionListener(e -> pesquisarMedicos());
        searchMedicos.addActionListener(e -> pesquisarMedicos());

        JPanel barraPesq = new JPanel(new BorderLayout(6, 0));
        barraPesq.setOpaque(false);
        barraPesq.add(new JLabel("  Pesquisar: "), BorderLayout.WEST);
        barraPesq.add(searchMedicos, BorderLayout.CENTER);
        barraPesq.add(btnPesq,       BorderLayout.EAST);

        tblMedicos = criarTabela(modelMedicos);

        btnAddMedico  = LoginPanel.criarBotao("+ Adicionar", COR_SUCESSO);
        btnEditMedico = LoginPanel.criarBotao("✎  Editar",   COR_INFO);
        btnDelMedico  = LoginPanel.criarBotao("✕  Remover",  COR_PERIGO);
        JButton btnRef = LoginPanel.criarBotao("↻  Todos",   COR_NEUTRO);

        btnAddMedico.addActionListener(e -> dialogAdicionarMedico());
        btnEditMedico.addActionListener(e -> dialogEditarMedico());
        btnDelMedico.addActionListener(e -> removerMedico());
        btnRef.addActionListener(e -> { searchMedicos.setText(""); carregarMedicos(); });

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        botoes.setOpaque(false);
        botoes.add(btnAddMedico); botoes.add(btnEditMedico);
        botoes.add(btnDelMedico); botoes.add(btnRef);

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

        // Legenda de estados para ajudar o utilizador
        JLabel legenda = new JLabel(
            "  Estados: 🟢 Marcada   🔴 Cancelada   ✅ Concluída   (selecione uma linha para actuar)",
            SwingConstants.LEFT
        );
        legenda.setFont(new Font("Arial", Font.ITALIC, 12));
        legenda.setForeground(new Color(0x546E7A));
        legenda.setBorder(new EmptyBorder(0, 0, 6, 0));

        tblConsultas = criarTabela(modelConsultas);

        btnMarcar    = LoginPanel.criarBotao("+ Marcar",    COR_SUCESSO);
        btnCancelar  = LoginPanel.criarBotao("✕ Cancelar",  COR_PERIGO);
        btnReagendar = LoginPanel.criarBotao("↻ Reagendar", COR_INFO);
        btnConcluir  = LoginPanel.criarBotao("✓ Concluir",  COR_AVISO);
        JButton btnRef = LoginPanel.criarBotao("↻ Atualizar", COR_NEUTRO);

        btnMarcar.addActionListener(e -> dialogMarcarConsulta());
        btnCancelar.addActionListener(e -> cancelarConsulta());
        btnReagendar.addActionListener(e -> dialogReagendarConsulta());
        btnConcluir.addActionListener(e -> dialogConcluirConsulta());
        btnRef.addActionListener(e -> carregarConsultas());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        botoes.setOpaque(false);
        botoes.add(btnMarcar); botoes.add(btnCancelar);
        botoes.add(btnReagendar); botoes.add(btnConcluir); botoes.add(btnRef);

        painel.add(legenda, BorderLayout.NORTH);
        painel.add(new JScrollPane(tblConsultas), BorderLayout.CENTER);
        painel.add(botoes, BorderLayout.SOUTH);
        return painel;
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

    /** Recarrega todas as tabelas — chamado após login e quando o utilizador carrega no botão de refresh. */
    private void carregarTudo() {
        carregarPacientes();
        carregarMedicos();
        carregarConsultas();
        carregarHistorico();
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

    /**
     * Carrega consultas com nomes reais de paciente e médico (não IDs).
     * Faz lookup nas listas já carregadas para evitar múltiplas queries à BD.
     */
    private void carregarConsultas() {
        modelConsultas.setRowCount(0);
        List<Patient> pacientes = db.listPatients();
        List<Doctor>  medicos   = db.listDoctors();
        for (Appointment a : db.listAppointments()) {
            String nomePaciente = encontrarNomePaciente(pacientes, a.getPatientId());
            String nomeMedico   = encontrarNomeMedico(medicos, a.getDoctorId());
            modelConsultas.addRow(new Object[]{
                a.getId(), nomePaciente, nomeMedico,
                a.getDateTime().format(DTF_EXIBIR),
                traduzirEstado(a.getStatus())
            });
        }
    }

    /** Carrega apenas as consultas com estado COMPLETED para o histórico clínico. */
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
                a.getDiagnosis(),
                a.getObservations(),
                a.getPrescription()
            });
        }
    }

    // ─── Pesquisa ─────────────────────────────────────────────────────────────

    private void pesquisarPacientes() {
        String query = searchPacientes.getText().trim();
        modelPacientes.setRowCount(0);
        List<Patient> lista = query.isEmpty() ? db.listPatients() : db.searchPatients(query);
        for (Patient p : lista)
            modelPacientes.addRow(new Object[]{
                p.getId(), p.getName(), p.getAge(), p.getSex(), p.getPhone(), p.getAddress()
            });
    }

    private void pesquisarMedicos() {
        String query = searchMedicos.getText().trim();
        modelMedicos.setRowCount(0);
        List<Doctor> lista = query.isEmpty() ? db.listDoctors() : db.searchDoctors(query);
        for (Doctor d : lista)
            modelMedicos.addRow(new Object[]{
                d.getId(), d.getName(), d.getSpecialty(), d.getPhone(), d.getSchedule()
            });
    }

    // ─── Diálogos: Pacientes ──────────────────────────────────────────────────

    /** Abre formulário para criar um novo paciente. */
    private void dialogAdicionarPaciente() {
        JTextField fNome  = new JTextField(22);
        JTextField fIdade = new JTextField(5);
        JComboBox<String> fSexo = new JComboBox<>(new String[]{"Masculino (M)", "Feminino (F)", "Outro (O)"});
        JTextField fTel   = new JTextField(15);
        JTextField fEnde  = new JTextField(25);

        JPanel form = construirForm(
            "Nome:",     fNome,
            "Idade:",    fIdade,
            "Sexo:",     fSexo,
            "Telefone:", fTel,
            "Endereço:", fEnde
        );

        if (confirmar("Adicionar Paciente", form)) {
            try {
                // Extrair a letra do sexo do item selecionado ("Masculino (M)" → "M")
                String sexoLetra = fSexo.getSelectedItem().toString();
                sexoLetra = sexoLetra.substring(sexoLetra.indexOf('(') + 1, sexoLetra.indexOf(')'));
                db.addPatient(
                    fNome.getText().trim(),
                    Integer.parseInt(fIdade.getText().trim()),
                    sexoLetra,
                    fTel.getText().trim(),
                    fEnde.getText().trim()
                );
                carregarPacientes();
            } catch (NumberFormatException ex) {
                erro("A idade deve ser um número inteiro.");
            } catch (Exception ex) {
                erro("Erro ao adicionar paciente: " + ex.getMessage());
            }
        }
    }

    /** Abre formulário com os dados do paciente seleccionado para editar. */
    private void dialogEditarPaciente() {
        int row = tblPacientes.getSelectedRow();
        if (row < 0) { aviso("Selecione um paciente na tabela primeiro."); return; }
        int id = (int) tblPacientes.getValueAt(row, 0);
        var opt = db.findPatient(id);
        if (opt.isEmpty()) return;
        Patient p = opt.get();

        JTextField fNome  = new JTextField(p.getName(), 22);
        JTextField fIdade = new JTextField(String.valueOf(p.getAge()), 5);
        JComboBox<String> fSexo = new JComboBox<>(new String[]{"Masculino (M)", "Feminino (F)", "Outro (O)"});
        if ("F".equalsIgnoreCase(p.getSex())) fSexo.setSelectedIndex(1);
        JTextField fTel  = new JTextField(p.getPhone(), 15);
        JTextField fEnde = new JTextField(p.getAddress(), 25);

        JPanel form = construirForm(
            "Nome:",     fNome,
            "Idade:",    fIdade,
            "Sexo:",     fSexo,
            "Telefone:", fTel,
            "Endereço:", fEnde
        );

        if (confirmar("Editar Paciente — " + p.getName(), form)) {
            try {
                String sexoLetra = fSexo.getSelectedItem().toString();
                sexoLetra = sexoLetra.substring(sexoLetra.indexOf('(') + 1, sexoLetra.indexOf(')'));
                p.setName(fNome.getText().trim());
                p.setAge(Integer.parseInt(fIdade.getText().trim()));
                p.setSex(sexoLetra);
                p.setPhone(fTel.getText().trim());
                p.setAddress(fEnde.getText().trim());
                db.updatePatient(p);
                carregarPacientes();
            } catch (NumberFormatException ex) {
                erro("A idade deve ser um número inteiro.");
            } catch (Exception ex) {
                erro("Erro ao actualizar paciente: " + ex.getMessage());
            }
        }
    }

    /** Remove o paciente seleccionado após confirmação. */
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
            carregarConsultas(); // as consultas do paciente ficam mas sem nome
        }
    }

    // ─── Diálogos: Médicos ────────────────────────────────────────────────────

    private void dialogAdicionarMedico() {
        JTextField fNome  = new JTextField(22);
        JTextField fEspec = new JTextField(22);
        JTextField fTel   = new JTextField(15);
        JTextField fHor   = new JTextField("Seg-Sex 08:00-17:00", 22);

        JPanel form = construirForm(
            "Nome:",          fNome,
            "Especialidade:", fEspec,
            "Telefone:",      fTel,
            "Horário:",       fHor
        );

        if (confirmar("Adicionar Médico", form)) {
            try {
                db.addDoctor(fNome.getText().trim(), fEspec.getText().trim(),
                    fTel.getText().trim(), fHor.getText().trim());
                carregarMedicos();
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

        JTextField fNome  = new JTextField(d.getName(), 22);
        JTextField fEspec = new JTextField(d.getSpecialty(), 22);
        JTextField fTel   = new JTextField(d.getPhone(), 15);
        JTextField fHor   = new JTextField(d.getSchedule(), 22);

        JPanel form = construirForm(
            "Nome:",          fNome,
            "Especialidade:", fEspec,
            "Telefone:",      fTel,
            "Horário:",       fHor
        );

        if (confirmar("Editar Médico — " + d.getName(), form)) {
            try {
                d.setName(fNome.getText().trim());
                d.setSpecialty(fEspec.getText().trim());
                d.setPhone(fTel.getText().trim());
                d.setSchedule(fHor.getText().trim());
                db.updateDoctor(d);
                carregarMedicos();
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
        }
    }

    // ─── Diálogos: Consultas ──────────────────────────────────────────────────

    /**
     * Marca uma nova consulta usando dropdowns com nomes reais.
     * O utilizador não precisa de saber os IDs do paciente e do médico.
     */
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

        // Data/hora pré-preenchida com amanhã às 09:00 (exemplo útil)
        JTextField fData = new JTextField(
            LocalDateTime.now().plusDays(1).withHour(9).withMinute(0).format(DTF_ENTRADA), 20
        );

        JPanel form = construirForm(
            "Paciente:",    cbPac,
            "Médico:",      cbDoc,
            "Data/Hora:",   fData
        );

        JLabel hint = new JLabel("<html><small><i>Formato da data: aaaa-MM-dd HH:mm  (ex: 2026-06-20 14:00)</i></small></html>");
        hint.setForeground(Color.GRAY);
        JPanel total = new JPanel(new BorderLayout(0, 8));
        total.add(form, BorderLayout.CENTER);
        total.add(hint, BorderLayout.SOUTH);

        if (confirmar("Marcar Nova Consulta", total)) {
            try {
                int pid = pacientes.get(cbPac.getSelectedIndex()).getId();
                int did = medicos.get(cbDoc.getSelectedIndex()).getId();
                LocalDateTime dt = LocalDateTime.parse(fData.getText().trim(), DTF_ENTRADA);
                db.scheduleAppointment(pid, did, dt);
                carregarConsultas();
            } catch (Exception ex) {
                erro("Formato de data inválido. Use: aaaa-MM-dd HH:mm");
            }
        }
    }

    /** Cancela a consulta seleccionada (apenas se estiver Marcada). */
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
        }
    }

    /** Reagenda a consulta seleccionada para uma nova data/hora. */
    private void dialogReagendarConsulta() {
        int row = tblConsultas.getSelectedRow();
        if (row < 0) { aviso("Selecione uma consulta na tabela primeiro."); return; }
        String estado = (String) tblConsultas.getValueAt(row, 4);
        if ("Concluída".equals(estado)) { aviso("Não é possível reagendar uma consulta já concluída."); return; }
        if ("Cancelada".equals(estado)) { aviso("Não é possível reagendar uma consulta cancelada."); return; }

        JTextField fData = new JTextField(
            LocalDateTime.now().plusDays(1).withHour(9).withMinute(0).format(DTF_ENTRADA), 20
        );
        JPanel form = construirForm("Nova Data/Hora:", fData);

        JLabel hint = new JLabel("<html><small><i>Formato: aaaa-MM-dd HH:mm</i></small></html>");
        hint.setForeground(Color.GRAY);
        JPanel total = new JPanel(new BorderLayout(0, 6));
        total.add(form, BorderLayout.CENTER);
        total.add(hint, BorderLayout.SOUTH);

        if (confirmar("Reagendar Consulta", total)) {
            try {
                LocalDateTime dt = LocalDateTime.parse(fData.getText().trim(), DTF_ENTRADA);
                db.rescheduleAppointment((int) tblConsultas.getValueAt(row, 0), dt);
                carregarConsultas();
            } catch (Exception ex) {
                erro("Formato de data inválido. Use: aaaa-MM-dd HH:mm");
            }
        }
    }

    /**
     * Conclui uma consulta, pedindo ao médico o diagnóstico, observações e receita.
     * Após guardar, a consulta aparece no Histórico com esses dados.
     */
    private void dialogConcluirConsulta() {
        int row = tblConsultas.getSelectedRow();
        if (row < 0) { aviso("Selecione uma consulta na tabela primeiro."); return; }
        String estado = (String) tblConsultas.getValueAt(row, 4);
        if ("Concluída".equals(estado)) { aviso("Esta consulta já foi concluída."); return; }
        if ("Cancelada".equals(estado)) { aviso("Não é possível concluir uma consulta cancelada."); return; }

        // Campos de texto multi-linha para informação clínica
        JTextArea taDiag = new JTextArea(3, 30); taDiag.setLineWrap(true); taDiag.setWrapStyleWord(true);
        JTextArea taObs  = new JTextArea(3, 30); taObs.setLineWrap(true);  taObs.setWrapStyleWord(true);
        JTextArea taRec  = new JTextArea(3, 30); taRec.setLineWrap(true);  taRec.setWrapStyleWord(true);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.fill   = GridBagConstraints.BOTH;
        c.weightx = 1.0;

        // Linha 0: Diagnóstico
        c.gridy = 0; c.gridx = 0; c.weightx = 0; c.weighty = 0;
        form.add(rotuloBold("Diagnóstico:"), c);
        c.gridx = 1; c.weightx = 1; c.weighty = 1;
        form.add(new JScrollPane(taDiag), c);

        // Linha 1: Observações
        c.gridy = 1; c.gridx = 0; c.weightx = 0; c.weighty = 0;
        form.add(rotuloBold("Observações:"), c);
        c.gridx = 1; c.weightx = 1; c.weighty = 1;
        form.add(new JScrollPane(taObs), c);

        // Linha 2: Receita médica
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
            JOptionPane.showMessageDialog(this,
                "Consulta concluída com sucesso!\nRegisto guardado no Histórico.",
                "Consulta Concluída", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ─── Controlo de acesso por perfil ────────────────────────────────────────

    /**
     * Actualiza o dashboard para o utilizador autenticado:
     *  1. Exibe nome e perfil na barra de topo
     *  2. Habilita/desabilita botões conforme o perfil (Role)
     *  3. Recarrega todos os dados da base de dados
     *
     * Chamado pelo GuiApp imediatamente antes de mostrar o dashboard.
     *
     * @param user utilizador autenticado
     */
    public void setLoggedUser(User user) {
        this.currentUser = user;

        // Determinar texto do perfil em português
        String perfil;
        if (user.getRole() == Role.ADMIN)             perfil = "Administrador";
        else if (user.getRole() == Role.RECEPTIONIST)  perfil = "Recepcionista";
        else                                            perfil = "Médico";

        // Actualizar badge no cabeçalho: "nome  |  Perfil"
        userBadge.setText(user.getUsername() + "   |   " + perfil);

        boolean isAdmin = user.getRole() == Role.ADMIN;
        boolean isRecep = user.getRole() == Role.RECEPTIONIST;
        boolean isDoc   = user.getRole() == Role.DOCTOR;

        // ── Permissões por aba ──────────────────────────────────────────────
        // Usamos setVisible() em vez de setEnabled():
        //  → botões DESAPARECEM para utilizadores sem permissão
        //  → torna o controlo de acesso visualmente óbvio (interface diferente por perfil)

        // Pacientes: Admin e Recepcionista editam; Médico apenas vê (sem botões de edição)
        btnAddPaciente.setVisible(isAdmin || isRecep);
        btnEditPaciente.setVisible(isAdmin || isRecep);
        btnDelPaciente.setVisible(isAdmin); // só Admin pode remover

        // Médicos: apenas Admin gere (Médico e Recep só vêem)
        btnAddMedico.setVisible(isAdmin);
        btnEditMedico.setVisible(isAdmin);
        btnDelMedico.setVisible(isAdmin);

        // Consultas: Recepcionista agenda/cancela/reagenda; Médico conclui; Admin faz tudo
        btnMarcar.setVisible(isAdmin || isRecep);
        btnCancelar.setVisible(isAdmin || isRecep);
        btnReagendar.setVisible(isAdmin || isRecep);
        btnConcluir.setVisible(isAdmin || isDoc); // médico conclui com diagnóstico

        // Recarregar dados frescos após cada login
        carregarTudo();
    }

    /** Efectua logout: limpa o utilizador e volta ao painel de login. */
    private void fazerLogout() {
        if (currentUser == null) return; // protecção: não há sessão activa
        currentUser = null;
        userBadge.setText("—");
        cards.show(root, "login");
    }

    // ─── Utilitários de interface ─────────────────────────────────────────────

    /**
     * Cria uma tabela com aparência cuidada:
     *  - Cabeçalho azul com texto branco (forçado via renderer personalizado)
     *  - Linhas alternadas (zebra) para facilitar a leitura
     *  - Não editável (edição feita via diálogos dedicados)
     *
     * Nota: usamos um renderer personalizado no cabeçalho porque o
     * Look & Feel do sistema às vezes ignora setBackground() directo.
     */
    private JTable criarTabela(DefaultTableModel model) {
        JTable tabela = new JTable(model);
        tabela.setRowHeight(28);
        tabela.setFont(new Font("Arial", Font.PLAIN, 13));
        tabela.setSelectionBackground(new Color(0xBBDEFB));
        tabela.setSelectionForeground(Color.BLACK);
        tabela.setGridColor(new Color(0xDDDDDD));
        tabela.setShowGrid(true);
        tabela.setFillsViewportHeight(true);
        tabela.getTableHeader().setReorderingAllowed(false);

        // Renderer do CABEÇALHO — força azul independente do Look & Feel
        tabela.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            {
                setHorizontalAlignment(SwingConstants.LEFT);
                setOpaque(true);
            }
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

        // Renderer das LINHAS — cores alternadas (zebra: branco / azul muito claro)
        tabela.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean focus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, focus, row, col);
                if (!sel) {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xEEF5FF));
                    lbl.setForeground(new Color(0x212121));
                }
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return lbl;
            }
        });

        return tabela;
    }

    /**
     * Constrói um painel de formulário com pares (rótulo, campo).
     * Aceita qualquer subclasse de Component como campo — JTextField, JComboBox, etc.
     *
     * @param pares sequência alternada de Strings (rótulo) e Components (campo)
     */
    private JPanel construirForm(Object... pares) {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.fill   = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        for (int i = 0; i < pares.length; i += 2) {
            int linha = i / 2;
            // Rótulo (esquerda)
            c.gridx = 0; c.gridy = linha; c.weightx = 0;
            form.add(rotuloBold(pares[i].toString()), c);
            // Campo (direita, expansível)
            c.gridx = 1; c.weightx = 1;
            form.add((Component) pares[i + 1], c);
        }
        return form;
    }

    /** Cria um JLabel a negrito para rótulos de formulário. */
    private JLabel rotuloBold(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Arial", Font.BOLD, 13));
        return lbl;
    }

    /** Mostra um diálogo de confirmação OK/Cancelar com o conteúdo fornecido. */
    private boolean confirmar(String titulo, Object conteudo) {
        int res = JOptionPane.showConfirmDialog(
            this, conteudo, titulo,
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        return res == JOptionPane.OK_OPTION;
    }

    /** Exibe um aviso (WARNING) ao utilizador. */
    private void aviso(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    /** Exibe uma mensagem de erro ao utilizador. */
    private void erro(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    // ─── Utilitários de dados ─────────────────────────────────────────────────

    /** Traduz o enum AppointmentStatus para português legível. */
    private String traduzirEstado(AppointmentStatus status) {
        if (status == AppointmentStatus.SCHEDULED)  return "Marcada";
        if (status == AppointmentStatus.COMPLETED)  return "Concluída";
        if (status == AppointmentStatus.CANCELLED)  return "Cancelada";
        return status.toString();
    }

    /** Encontra o nome de um paciente pelo ID ou retorna "ID X" se não encontrado. */
    private String encontrarNomePaciente(List<Patient> lista, int id) {
        for (Patient p : lista) if (p.getId() == id) return p.getName();
        return "ID " + id;
    }

    /** Encontra o nome de um médico pelo ID ou retorna "ID X" se não encontrado. */
    private String encontrarNomeMedico(List<Doctor> lista, int id) {
        for (Doctor d : lista) if (d.getId() == id) return d.getName();
        return "ID " + id;
    }
}
