package clinic.ui;

import clinic.model.*;
import clinic.service.*;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Interface de linha de comandos (consola) do sistema de clinica.
 *
 * Esta classe permite usar o sistema sem interface grafica, apenas com texto
 * no terminal. E util para testes rapidos ou servidores sem ambiente grafico.
 *
 * Usa o ClinicService para dados (ficheiros .dat) e o AuthService para login.
 * A interface grafica (GuiApp) usa o DatabaseService (SQLite) em vez deste.
 *
 * Para iniciar: criar uma instancia com a pasta de dados e chamar start().
 */
public class ConsoleUI {

    private final ClinicService svc;   // gestao de dados (pacientes, medicos, consultas)
    private final AuthService auth;    // gestao de login (autenticacao)
    private final Scanner sc = new Scanner(System.in); // leitura do que o utilizador escreve
    private User currentUser;          // utilizador que esta agora na sessao
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * Construtor: prepara os servicos usando a pasta de dados indicada.
     * Os ficheiros .dat de dados e o users.dat de contas ficam todos la dentro.
     *
     * @param dataDir pasta onde guardar e carregar os dados
     */
    public ConsoleUI(File dataDir) {
        svc  = new ClinicService(dataDir);
        auth = new AuthService(dataDir);
    }

    /**
     * Ponto de entrada da consola — primeiro faz login, depois abre o menu.
     * So sai quando o utilizador escolher a opcao de sair do menu principal.
     */
    public void start() {
        loginLoop();
        mainLoop();
    }

    /**
     * Ciclo de login — fica aqui ate as credenciais estarem certas.
     * Nao ha limite de tentativas (simples para uso academico).
     */
    private void loginLoop() {
        while (true) {
            System.out.print("Utilizador: ");
            String u = sc.nextLine().trim();
            System.out.print("Senha: ");
            String p = sc.nextLine().trim();
            Optional<User> opt = auth.authenticate(u, p);
            if (opt.isPresent()) {
                currentUser = opt.get();
                System.out.println("Bem-vindo: " + currentUser.getUsername()
                    + " (" + currentUser.getRole() + ")");
                return; // login feito, sair do ciclo
            }
            System.out.println("Credenciais invalidas. Tente novamente.");
        }
    }

    /**
     * Menu principal — fica a mostrar opcoes ate o utilizador escolher sair.
     * Cada opcao vai para um submenu especifico.
     */
    private void mainLoop() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- Menu Principal ---");
            System.out.println("1) Gestao de Pacientes");
            System.out.println("2) Gestao de Medicos");
            System.out.println("3) Agendar/Consultar Consultas");
            System.out.println("4) Historico de Consultas");
            System.out.println("0) Sair");
            System.out.print("> ");
            String opt = sc.nextLine().trim();
            switch (opt) {
                case "1": patientsMenu();     break;
                case "2": doctorsMenu();      break;
                case "3": appointmentsMenu(); break;
                case "4": historyMenu();      break;
                case "0": running = false;    break;
                default: System.out.println("Opcao invalida");
            }
        }
        System.out.println("Adeus.");
    }

    // ─── Submenu de Pacientes ─────────────────────────────────────────────────

    /**
     * Submenu de gestao de pacientes.
     * O medico nao tem acesso — so admin e recepcionista podem gerir pacientes.
     */
    private void patientsMenu() {
        if (currentUser.getRole() == Role.DOCTOR) {
            System.out.println("Sem permissao para gerir pacientes.");
            return;
        }
        while (true) {
            System.out.println("\n-- Pacientes --");
            System.out.println("1) Cadastrar");
            System.out.println("2) Editar");
            System.out.println("3) Remover");
            System.out.println("4) Pesquisar");
            System.out.println("5) Listar todos");
            System.out.println("0) Voltar");
            System.out.print("> ");
            String o = sc.nextLine().trim();
            switch (o) {
                case "1": createPatient(); break;
                case "2": editPatient();   break;
                case "3": removePatient(); break;
                case "4": searchPatient(); break;
                case "5": listPatients();  break;
                case "0": return;
                default: System.out.println("Opcao invalida");
            }
        }
    }

    /** Pede os dados de um novo paciente e regista no sistema. */
    private void createPatient() {
        System.out.print("Nome: ");      String name  = sc.nextLine();
        System.out.print("Idade: ");     int age      = Integer.parseInt(sc.nextLine());
        System.out.print("Sexo: ");      String sex   = sc.nextLine();
        System.out.print("Telefone: ");  String phone = sc.nextLine();
        System.out.print("Endereco: ");  String addr  = sc.nextLine();
        Patient p = svc.addPatient(name, age, sex, phone, addr);
        System.out.println("Paciente criado: " + p);
    }

    /**
     * Edita um paciente ja existente.
     * Se o utilizador deixar um campo em branco, mantem o valor atual.
     */
    private void editPatient() {
        System.out.print("ID do paciente: ");
        int id = Integer.parseInt(sc.nextLine());
        svc.findPatient(id).ifPresentOrElse(p -> {
            System.out.print("Nome (" + p.getName() + "): ");
            String name = sc.nextLine(); if (!name.isEmpty()) p.setName(name);
            System.out.print("Idade (" + p.getAge() + "): ");
            String age = sc.nextLine();  if (!age.isEmpty()) p.setAge(Integer.parseInt(age));
            System.out.print("Sexo (" + p.getSex() + "): ");
            String sex = sc.nextLine();  if (!sex.isEmpty()) p.setSex(sex);
            System.out.print("Telefone (" + p.getPhone() + "): ");
            String phone = sc.nextLine(); if (!phone.isEmpty()) p.setPhone(phone);
            System.out.print("Endereco (" + p.getAddress() + "): ");
            String addr = sc.nextLine();  if (!addr.isEmpty()) p.setAddress(addr);
            svc.updatePatient(p);
            System.out.println("Atualizado: " + p);
        }, () -> System.out.println("Paciente nao encontrado."));
    }

    /** Remove um paciente pelo ID. */
    private void removePatient() {
        System.out.print("ID do paciente: ");
        int id = Integer.parseInt(sc.nextLine());
        if (svc.removePatient(id)) System.out.println("Removido.");
        else System.out.println("Nao encontrado.");
    }

    /** Pesquisa pacientes por nome ou ID e mostra os resultados. */
    private void searchPatient() {
        System.out.print("Pesquisar (nome ou id): ");
        String q = sc.nextLine();
        List<Patient> rs = svc.searchPatients(q);
        if (rs.isEmpty()) System.out.println("Nenhum resultado.");
        else rs.forEach(System.out::println);
    }

    /** Lista todos os pacientes registados. */
    private void listPatients() {
        List<Patient> todos = svc.listPatients();
        if (todos.isEmpty()) System.out.println("Nenhum paciente registado.");
        else todos.forEach(System.out::println);
    }

    // ─── Submenu de Medicos ───────────────────────────────────────────────────

    /**
     * Submenu de gestao de medicos.
     * O medico (DOCTOR) nao pode aceder — so admin e recepcionista.
     */
    private void doctorsMenu() {
        if (currentUser.getRole() == Role.RECEPTIONIST || currentUser.getRole() == Role.ADMIN) {
            while (true) {
                System.out.println("\n-- Medicos --");
                System.out.println("1) Cadastrar");
                System.out.println("2) Editar");
                System.out.println("3) Remover");
                System.out.println("4) Pesquisar");
                System.out.println("5) Listar todos");
                System.out.println("0) Voltar");
                System.out.print("> ");
                String o = sc.nextLine().trim();
                switch (o) {
                    case "1": createDoctor(); break;
                    case "2": editDoctor();   break;
                    case "3": removeDoctor(); break;
                    case "4": searchDoctor(); break;
                    case "5": listDoctors();  break;
                    case "0": return;
                    default: System.out.println("Opcao invalida");
                }
            }
        } else {
            System.out.println("Sem permissao para gerir medicos.");
        }
    }

    /** Pede os dados de um novo medico e regista no sistema. */
    private void createDoctor() {
        System.out.print("Nome: ");                  String name  = sc.nextLine();
        System.out.print("Especialidade: ");         String spec  = sc.nextLine();
        System.out.print("Telefone: ");              String phone = sc.nextLine();
        System.out.print("Horario atendimento: ");   String sched = sc.nextLine();
        Doctor d = svc.addDoctor(name, spec, phone, sched);
        System.out.println("Medico criado: " + d);
    }

    /**
     * Edita um medico ja existente.
     * Campos em branco mantem o valor original.
     */
    private void editDoctor() {
        System.out.print("ID do medico: ");
        int id = Integer.parseInt(sc.nextLine());
        Optional<Doctor> opt = svc.findDoctor(id);
        if (opt.isEmpty()) { System.out.println("Nao encontrado."); return; }
        Doctor d = opt.get();
        System.out.print("Nome (" + d.getName() + "): ");
        String name = sc.nextLine(); if (!name.isEmpty()) d.setName(name);
        System.out.print("Especialidade (" + d.getSpecialty() + "): ");
        String spec = sc.nextLine(); if (!spec.isEmpty()) d.setSpecialty(spec);
        System.out.print("Telefone (" + d.getPhone() + "): ");
        String phone = sc.nextLine(); if (!phone.isEmpty()) d.setPhone(phone);
        System.out.print("Horario (" + d.getSchedule() + "): ");
        String sched = sc.nextLine(); if (!sched.isEmpty()) d.setSchedule(sched);
        svc.updateDoctor(d);
        System.out.println("Atualizado: " + d);
    }

    /** Remove um medico pelo ID. */
    private void removeDoctor() {
        System.out.print("ID do medico: ");
        int id = Integer.parseInt(sc.nextLine());
        if (svc.removeDoctor(id)) System.out.println("Removido.");
        else System.out.println("Nao encontrado.");
    }

    /** Pesquisa medicos por nome, especialidade ou ID. */
    private void searchDoctor() {
        System.out.print("Pesquisar (nome, id, especialidade): ");
        String q = sc.nextLine();
        svc.searchDoctors(q).forEach(System.out::println);
    }

    /** Lista todos os medicos. */
    private void listDoctors() {
        svc.listDoctors().forEach(System.out::println);
    }

    // ─── Submenu de Consultas ─────────────────────────────────────────────────

    /**
     * Submenu de gestao de consultas — marcar, cancelar, reagendar, concluir.
     * A opcao "concluir" so funciona para utilizadores com perfil DOCTOR.
     */
    private void appointmentsMenu() {
        while (true) {
            System.out.println("\n-- Consultas --");
            System.out.println("1) Marcar");
            System.out.println("2) Cancelar");
            System.out.println("3) Reagendar");
            System.out.println("4) Marcar como realizada (medico)");
            System.out.println("5) Consultar agenda");
            System.out.println("0) Voltar");
            System.out.print("> ");
            String o = sc.nextLine().trim();
            switch (o) {
                case "1": markAppointment();       break;
                case "2": cancelAppointment();     break;
                case "3": rescheduleAppointment(); break;
                case "4": completeAppointment();   break;
                case "5": viewAgenda();            break;
                case "0": return;
                default: System.out.println("Opcao invalida");
            }
        }
    }

    /** Marca uma nova consulta — pede IDs do paciente e medico, e a data/hora. */
    private void markAppointment() {
        System.out.print("ID Paciente: "); int pid = Integer.parseInt(sc.nextLine());
        System.out.print("ID Medico: ");   int did = Integer.parseInt(sc.nextLine());
        System.out.print("Data e hora (yyyy-MM-dd HH:mm): ");
        LocalDateTime dt = LocalDateTime.parse(sc.nextLine(), dtf);
        Appointment a = svc.scheduleAppointment(pid, did, dt);
        System.out.println("Agendada: " + a);
    }

    /** Cancela uma consulta pelo ID. */
    private void cancelAppointment() {
        System.out.print("ID Consulta: ");
        int id = Integer.parseInt(sc.nextLine());
        if (svc.cancelAppointment(id)) System.out.println("Cancelada.");
        else System.out.println("Nao encontrada.");
    }

    /** Reagenda uma consulta para uma nova data/hora. */
    private void rescheduleAppointment() {
        System.out.print("ID Consulta: "); int id = Integer.parseInt(sc.nextLine());
        System.out.print("Nova data (yyyy-MM-dd HH:mm): ");
        LocalDateTime dt = LocalDateTime.parse(sc.nextLine(), dtf);
        if (svc.rescheduleAppointment(id, dt)) System.out.println("Reagendada.");
        else System.out.println("Nao encontrada.");
    }

    /**
     * Conclui uma consulta — so o medico pode fazer isto.
     * Pede o diagnostico, observacoes e receita antes de gravar.
     */
    private void completeAppointment() {
        if (currentUser.getRole() != Role.DOCTOR) {
            System.out.println("Apenas medicos podem marcar consultas como realizadas.");
            return;
        }
        System.out.print("ID Consulta: "); int id = Integer.parseInt(sc.nextLine());
        System.out.print("Diagnostico: "); String diag  = sc.nextLine();
        System.out.print("Observacoes: "); String obs   = sc.nextLine();
        System.out.print("Receita: ");     String presc = sc.nextLine();
        if (svc.completeAppointment(id, diag, obs, presc))
            System.out.println("Consulta finalizada.");
        else
            System.out.println("Nao encontrada.");
    }

    /** Mostra consultas filtradas por paciente, medico ou todas. */
    private void viewAgenda() {
        System.out.println("Filtrar por: 1) Paciente  2) Medico  3) Todas");
        String o = sc.nextLine().trim();
        switch (o) {
            case "1":
                System.out.print("ID Paciente: ");
                int pid = Integer.parseInt(sc.nextLine());
                svc.appointmentsByPatient(pid).forEach(System.out::println);
                break;
            case "2":
                System.out.print("ID Medico: ");
                int did = Integer.parseInt(sc.nextLine());
                svc.appointmentsByDoctor(did).forEach(System.out::println);
                break;
            default:
                svc.listAppointments().forEach(System.out::println);
        }
    }

    // ─── Historico de Consultas ───────────────────────────────────────────────

    /**
     * Mostra o historico clinico de um paciente — so as consultas concluidas,
     * com diagnostico, observacoes e receita registados pelo medico.
     */
    private void historyMenu() {
        System.out.print("Mostrar historico de qual paciente (ID): ");
        int pid = Integer.parseInt(sc.nextLine());
        svc.appointmentsByPatient(pid).stream()
            .filter(a -> a.getStatus() == AppointmentStatus.COMPLETED)
            .forEach(a -> {
                System.out.println(a);
                System.out.println("Diagnostico: " + a.getDiagnosis());
                System.out.println("Observacoes: " + a.getObservations());
                System.out.println("Receita:     " + a.getPrescription());
                System.out.println("---");
            });
    }
}
