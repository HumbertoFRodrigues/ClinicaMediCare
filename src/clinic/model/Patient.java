package clinic.model;

/**
 * Paciente da clínica.
 *
 * Estende {@link Pessoa} — herda id, name e phone.
 * Acrescenta os atributos clínicos específicos do paciente:
 *  - age     → idade em anos
 *  - sex     → sexo (M / F / O)
 *  - address → morada/endereço
 *
 * Herança: Patient → Pessoa (implements Serializable)
 * Associação: Patient é referenciado por Appointment (via patientId)
 */
public class Patient extends Pessoa {

    private static final long serialVersionUID = 1L;

    // Atributos específicos do Paciente (os comuns estão em Pessoa)
    private int    age;      // idade em anos
    private String sex;      // sexo: M, F ou O
    private String address;  // morada completa

    /** Construtor vazio — necessário para serialização. */
    public Patient() {}

    /**
     * Construtor completo.
     *
     * @param id      identificador único (vem da BD)
     * @param name    nome completo
     * @param age     idade em anos
     * @param sex     sexo (M / F / O)
     * @param phone   telefone (herdado de Pessoa)
     * @param address endereço/morada
     */
    public Patient(int id, String name, int age, String sex, String phone, String address) {
        super(id, name, phone); // inicializar campos herdados de Pessoa
        this.age     = age;
        this.sex     = sex;
        this.address = address;
    }

    /**
     * Implementação do método abstracto de Pessoa.
     * Retorna uma linha descritiva do paciente (para logs, listagens, etc.)
     */
    @Override
    public String descricao() {
        return "[" + id + "] " + name + " (" + age + " anos, " + sex + ")  Tel: " + phone;
    }

    // ── Getters e Setters dos atributos próprios ──────────────────────────

    public int getAge()                   { return age; }
    public void setAge(int age)           { this.age = age; }

    public String getSex()                { return sex; }
    public void setSex(String sex)        { this.sex = sex; }

    public String getAddress()            { return address; }
    public void setAddress(String addr)   { this.address = addr; }

    /** Representação textual completa do paciente. */
    @Override
    public String toString() {
        return descricao() + " — " + address;
    }
}
