package clinic.model;

import java.io.Serializable;

/**
 * Classe base ABSTRACTA que representa uma Pessoa no sistema.
 *
 * ┌─────────────────────────────────────────────────────────┐
 * │  HERANÇA (POO) — Diagrama de classes:                   │
 * │                                                         │
 * │            ┌──────────┐                                 │
 * │            │  Pessoa  │  ← classe abstracta             │
 * │            │ (base)   │                                 │
 * │            └────┬─────┘                                 │
 * │       ┌─────────┴──────────┐                            │
 * │  ┌────┴────┐          ┌────┴──────┐                     │
 * │  │ Patient │          │  Doctor   │                     │
 * │  └─────────┘          └───────────┘                     │
 * └─────────────────────────────────────────────────────────┘
 *
 * Atributos comuns a Pacientes e Médicos (evita duplicação de código):
 *  - id       → identificador único na base de dados
 *  - name     → nome completo
 *  - phone    → contacto telefónico
 *
 * O método abstracto descricao() obriga cada subclasse a fornecer
 * uma representação textual adequada ao seu contexto.
 */
public abstract class Pessoa implements Serializable {

    private static final long serialVersionUID = 1L;

    // Atributos protegidos — acessíveis nas subclasses (Patient, Doctor)
    protected int    id;
    protected String name;
    protected String phone;

    /** Construtor vazio exigido pela serialização Java. */
    public Pessoa() {}

    /**
     * Construtor base.
     *
     * @param id    identificador (gerado pela BD)
     * @param name  nome completo
     * @param phone contacto telefónico
     */
    public Pessoa(int id, String name, String phone) {
        this.id    = id;
        this.name  = name;
        this.phone = phone;
    }

    /**
     * Método abstracto — cada subclasse deve implementar a sua própria
     * representação textual descritiva.
     * Padrão de projecto: Template Method (GOF)
     *
     * @return texto que descreve esta pessoa no contexto da aplicação
     */
    public abstract String descricao();

    // ── Getters e Setters dos atributos comuns ────────────────────────────

    public int getId()                  { return id; }
    public void setId(int id)           { this.id = id; }

    public String getName()             { return name; }
    public void setName(String name)    { this.name = name; }

    public String getPhone()            { return phone; }
    public void setPhone(String phone)  { this.phone = phone; }

    /** Representação textual base: "[id] nome" */
    @Override
    public String toString() {
        return "[" + id + "] " + name;
    }
}
