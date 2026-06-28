package clinic.service;

import clinic.model.*;

import java.io.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servico alternativo de gestao de dados — usa serializacao Java em vez de SQLite.
 *
 * Esta classe guarda os dados em ficheiros .dat na pasta de dados da aplicacao.
 * Cada lista (pacientes, medicos, consultas) e guardada num ficheiro separado.
 * E uma alternativa mais simples ao DatabaseService mas sem SQL.
 *
 * Quando usar:
 *   - Se nao quiser usar base de dados SQLite
 *   - Para ambientes sem o driver SQLite disponivel
 *
 * Os dados ficam em ficheiros como:
 *   patients.dat, doctors.dat, appointments.dat
 *
 * NOTA: o projeto principal usa DatabaseService (SQLite). Esta classe
 * existe como alternativa e e usada pela ConsoleUI.
 */
public class ClinicService {

    // Listas em memoria — tudo o que existe fica aqui carregado
    private List<Patient>     patients     = new ArrayList<>();
    private List<Doctor>      doctors      = new ArrayList<>();
    private List<Appointment> appointments = new ArrayList<>();

    // Contadores de IDs — cada novo registo recebe o proximo numero
    // Inicializo com 1 e incremento a cada novo registo
    private int nextPatientId     = 1;
    private int nextDoctorId      = 1;
    private int nextAppointmentId = 1;

    // Pasta onde os ficheiros .dat ficam guardados
    private final File dataDir;

    /**
     * Construtor: recebe a pasta de dados, cria-a se nao existir,
     * e carrega tudo o que ja estava guardado em disco.
     *
     * @param dataDir pasta onde guardar e carregar os ficheiros .dat
     */
    public ClinicService(File dataDir) {
        this.dataDir = dataDir;
        if (!dataDir.exists()) dataDir.mkdirs(); // criar a pasta se nao existir
        carregarTudo();
    }

    // ─── Metodos privados de persistencia ────────────────────────────────────

    /**
     * Carrega uma lista de objetos de um ficheiro .dat.
     * Se o ficheiro nao existir, devolve uma lista vazia (primeira execucao).
     * Se der erro a ler, tambem devolve lista vazia (melhor que crashar).
     */
    @SuppressWarnings("unchecked")
    private <T> List<T> carregarLista(String nomeFicheiro) {
        File ficheiro = new File(dataDir, nomeFicheiro);
        if (!ficheiro.exists()) return new ArrayList<>(); // primeira vez, ainda nao ha dados
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(ficheiro))) {
            return (List<T>) entrada.readObject();
        } catch (Exception e) {
            // se o ficheiro estiver corrompido, comecar do zero e melhor que parar tudo
            return new ArrayList<>();
        }
    }

    /**
     * Guarda uma lista de objetos num ficheiro .dat.
     * Sobrescreve o ficheiro anterior com os dados atualizados.
     */
    private <T> void guardarLista(String nomeFicheiro, List<T> lista) {
        File ficheiro = new File(dataDir, nomeFicheiro);
        try (ObjectOutputStream saida = new ObjectOutputStream(new FileOutputStream(ficheiro))) {
            saida.writeObject(lista);
        } catch (IOException e) {
            e.printStackTrace(); // se falhar a gravar, mostrar o erro
        }
    }

    /** Carrega todas as listas dos ficheiros quando o programa abre. */
    private void carregarTudo() {
        patients     = carregarLista("patients.dat");
        doctors      = carregarLista("doctors.dat");
        appointments = carregarLista("appointments.dat");

        // Descobrir qual e o maior ID ja existente para continuar a partir dai
        // (evitar repetir IDs que ja foram usados)
        nextPatientId     = patients.stream().mapToInt(Patient::getId).max().orElse(0) + 1;
        nextDoctorId      = doctors.stream().mapToInt(Doctor::getId).max().orElse(0) + 1;
        nextAppointmentId = appointments.stream().mapToInt(Appointment::getId).max().orElse(0) + 1;
    }

    /** Guarda todas as listas nos ficheiros apos cada alteracao. */
    private void guardarTudo() {
        guardarLista("patients.dat",     patients);
        guardarLista("doctors.dat",      doctors);
        guardarLista("appointments.dat", appointments);
    }

    // ─── CRUD de Pacientes ────────────────────────────────────────────────────

    /** Cria um novo paciente com um ID automatico e guarda em disco. */
    public Patient addPatient(String name, int age, String sex, String phone, String address) {
        Patient novo = new Patient(nextPatientId++, name, age, sex, phone, address);
        patients.add(novo);
        guardarTudo();
        return novo;
    }

    /**
     * Substitui o paciente com o mesmo ID pelo objeto atualizado.
     * Percorro a lista ate encontrar o ID certo, substituo e gravo.
     */
    public boolean updatePatient(Patient atualizado) {
        for (int i = 0; i < patients.size(); i++) {
            if (patients.get(i).getId() == atualizado.getId()) {
                patients.set(i, atualizado);
                guardarTudo();
                return true;
            }
        }
        return false; // nao encontrou o ID — nao devia acontecer
    }

    /** Remove o paciente com o ID dado e grava a lista atualizada. */
    public boolean removePatient(int id) {
        boolean removeu = patients.removeIf(p -> p.getId() == id);
        if (removeu) guardarTudo();
        return removeu;
    }

    /** Pesquisa pacientes por nome (parcial) ou ID exato. */
    public List<Patient> searchPatients(String pesquisa) {
        String p = pesquisa.toLowerCase();
        return patients.stream()
            .filter(pac -> pac.getName().toLowerCase().contains(p)
                        || String.valueOf(pac.getId()).equals(pesquisa))
            .collect(Collectors.toList());
    }

    /** Devolve uma copia de todos os pacientes (nao a lista interna). */
    public List<Patient> listPatients() { return new ArrayList<>(patients); }

    /** Encontra um paciente pelo ID. Devolve Optional vazio se nao existir. */
    public Optional<Patient> findPatient(int id) {
        return patients.stream().filter(p -> p.getId() == id).findFirst();
    }

    // ─── CRUD de Medicos ──────────────────────────────────────────────────────

    /** Cria um novo medico com ID automatico e guarda em disco. */
    public Doctor addDoctor(String name, String specialty, String phone, String schedule) {
        Doctor novo = new Doctor(nextDoctorId++, name, specialty, phone, schedule);
        doctors.add(novo);
        guardarTudo();
        return novo;
    }

    /** Atualiza os dados do medico com o mesmo ID. */
    public boolean updateDoctor(Doctor atualizado) {
        for (int i = 0; i < doctors.size(); i++) {
            if (doctors.get(i).getId() == atualizado.getId()) {
                doctors.set(i, atualizado);
                guardarTudo();
                return true;
            }
        }
        return false;
    }

    /** Remove o medico com o ID dado. */
    public boolean removeDoctor(int id) {
        boolean removeu = doctors.removeIf(d -> d.getId() == id);
        if (removeu) guardarTudo();
        return removeu;
    }

    /** Pesquisa medicos por nome, especialidade ou ID. */
    public List<Doctor> searchDoctors(String pesquisa) {
        String p = pesquisa.toLowerCase();
        return doctors.stream()
            .filter(d -> d.getName().toLowerCase().contains(p)
                      || String.valueOf(d.getId()).equals(pesquisa)
                      || d.getSpecialty().toLowerCase().contains(p))
            .collect(Collectors.toList());
    }

    /** Devolve todos os medicos. */
    public List<Doctor> listDoctors() { return new ArrayList<>(doctors); }

    /** Encontra um medico pelo ID. */
    public Optional<Doctor> findDoctor(int id) {
        return doctors.stream().filter(d -> d.getId() == id).findFirst();
    }

    // ─── Gestao de Consultas ──────────────────────────────────────────────────

    /** Marca uma nova consulta entre um paciente e um medico numa data/hora. */
    public Appointment scheduleAppointment(int patientId, int doctorId, LocalDateTime dt) {
        Appointment nova = new Appointment(nextAppointmentId++, patientId, doctorId, dt);
        appointments.add(nova);
        guardarTudo();
        return nova;
    }

    /** Cancela uma consulta — muda o estado para CANCELLED. */
    public boolean cancelAppointment(int id) {
        for (Appointment a : appointments) {
            if (a.getId() == id) {
                a.setStatus(AppointmentStatus.CANCELLED);
                guardarTudo();
                return true;
            }
        }
        return false;
    }

    /** Reagenda uma consulta para uma nova data/hora e volta ao estado SCHEDULED. */
    public boolean rescheduleAppointment(int id, LocalDateTime novaData) {
        for (Appointment a : appointments) {
            if (a.getId() == id) {
                a.setDateTime(novaData);
                a.setStatus(AppointmentStatus.SCHEDULED); // volta a estar marcada
                guardarTudo();
                return true;
            }
        }
        return false;
    }

    /**
     * Conclui uma consulta com o registo clinico do medico.
     * Muda o estado para COMPLETED e grava diagnostico, observacoes e receita.
     */
    public boolean completeAppointment(int id, String diagnosis, String observations, String prescription) {
        for (Appointment a : appointments) {
            if (a.getId() == id) {
                a.setStatus(AppointmentStatus.COMPLETED);
                a.setDiagnosis(diagnosis);
                a.setObservations(observations);
                a.setPrescription(prescription);
                guardarTudo();
                return true;
            }
        }
        return false;
    }

    /** Devolve todas as consultas. */
    public List<Appointment> listAppointments() { return new ArrayList<>(appointments); }

    /** Devolve so as consultas de um paciente especifico. */
    public List<Appointment> appointmentsByPatient(int patientId) {
        return appointments.stream()
            .filter(a -> a.getPatientId() == patientId)
            .collect(Collectors.toList());
    }

    /** Devolve so as consultas de um medico especifico. */
    public List<Appointment> appointmentsByDoctor(int doctorId) {
        return appointments.stream()
            .filter(a -> a.getDoctorId() == doctorId)
            .collect(Collectors.toList());
    }
}
