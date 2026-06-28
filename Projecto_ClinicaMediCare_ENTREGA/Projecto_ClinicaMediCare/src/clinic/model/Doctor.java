package clinic.model;

/**
 * Médico da clínica.
 *
 * Estende {@link Pessoa} — herda id, name e phone.
 * Acrescenta os atributos profissionais específicos:
 *  - specialty → área de especialização médica
 *  - schedule  → horário de atendimento
 *
 * Herança: Doctor → Pessoa (implements Serializable)
 * Associação: Doctor é referenciado por Appointment (via doctorId)
 */
public class Doctor extends Pessoa {

    private static final long serialVersionUID = 1L;

    // Atributos profissionais específicos do Médico
    private String specialty; // especialidade (ex: Cardiologia, Cirurgia)
    private String schedule;  // horário (ex: Seg-Sex 08:00-16:00)

    /** Construtor vazio — necessário para serialização. */
    public Doctor() {}

    /**
     * Construtor completo.
     *
     * @param id        identificador único (vem da BD)
     * @param name      nome completo
     * @param specialty área de especialização
     * @param phone     telefone (herdado de Pessoa)
     * @param schedule  horário de atendimento
     */
    public Doctor(int id, String name, String specialty, String phone, String schedule) {
        super(id, name, phone); // inicializar campos herdados de Pessoa
        this.specialty = specialty;
        this.schedule  = schedule;
    }

    /**
     * Implementação do método abstracto de Pessoa.
     * Retorna uma linha descritiva do médico (para logs, listagens, etc.)
     */
    @Override
    public String descricao() {
        return "[" + id + "] Dr. " + name + " — " + specialty + "  Tel: " + phone;
    }

    // ── Getters e Setters dos atributos próprios ──────────────────────────

    public String getSpecialty()                { return specialty; }
    public void setSpecialty(String specialty)  { this.specialty = specialty; }

    public String getSchedule()                 { return schedule; }
    public void setSchedule(String schedule)    { this.schedule = schedule; }

    /** Representação textual completa do médico. */
    @Override
    public String toString() {
        return descricao() + " — " + schedule;
    }
}
