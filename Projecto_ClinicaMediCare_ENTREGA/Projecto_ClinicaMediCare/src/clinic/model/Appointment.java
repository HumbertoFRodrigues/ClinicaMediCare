package clinic.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Representa uma consulta medica marcada na clinica.
 *
 * Uma consulta liga um paciente a um medico numa data e hora especificas.
 * Em vez de guardar os objetos Patient e Doctor diretamente, guardo apenas
 * os seus IDs (patientId e doctorId). Isto evita duplicar dados e e assim
 * que as bases de dados relacionais funcionam — com chaves estrangeiras.
 *
 * O estado da consulta muda ao longo do tempo:
 *   SCHEDULED → foi marcada pela recepcionista, ainda nao aconteceu
 *   COMPLETED → o medico concluiu e registou diagnostico + receita
 *   CANCELLED → foi cancelada, nao vai acontecer
 *
 * Os campos diagnosis, observations e prescription so sao preenchidos
 * quando o medico clica em "Concluir" na interface. Antes disso ficam null.
 */
public class Appointment implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;                   // identificador unico da consulta na BD
    private int patientId;            // ID do paciente (referencia a tabela patients)
    private int doctorId;             // ID do medico (referencia a tabela doctors)
    private LocalDateTime dateTime;   // data e hora da consulta
    private AppointmentStatus status; // estado atual (SCHEDULED, COMPLETED, CANCELLED)

    // Estes tres campos so sao preenchidos quando a consulta e concluida
    private String diagnosis;     // o que o medico diagnosticou
    private String observations;  // notas adicionais do medico
    private String prescription;  // receita medica / medicamentos

    /** Construtor vazio — necessario para a serializacao Java. */
    public Appointment() {}

    /**
     * Cria uma nova consulta no estado SCHEDULED (marcada).
     * O estado comeca sempre como SCHEDULED — nao faz sentido criar
     * uma consulta ja concluida ou cancelada.
     *
     * @param id        identificador (vem da base de dados)
     * @param patientId ID do paciente que vai a consulta
     * @param doctorId  ID do medico que vai atender
     * @param dateTime  data e hora marcadas
     */
    public Appointment(int id, int patientId, int doctorId, LocalDateTime dateTime) {
        this.id        = id;
        this.patientId = patientId;
        this.doctorId  = doctorId;
        this.dateTime  = dateTime;
        this.status    = AppointmentStatus.SCHEDULED; // sempre comeca como marcada
    }

    // Getters — para ler os dados da consulta
    public int getId()                  { return id; }
    public int getPatientId()           { return patientId; }
    public int getDoctorId()            { return doctorId; }
    public LocalDateTime getDateTime()  { return dateTime; }
    public AppointmentStatus getStatus(){ return status; }

    // Setters — para mudar o estado e a data (quando se reagenda ou conclui)
    public void setStatus(AppointmentStatus status) { this.status   = status; }
    public void setDateTime(LocalDateTime dt)       { this.dateTime = dt; }

    // Getters e setters do registo clinico (preenchidos ao concluir a consulta)
    public String getDiagnosis()                  { return diagnosis; }
    public void setDiagnosis(String diagnosis)    { this.diagnosis = diagnosis; }

    public String getObservations()               { return observations; }
    public void setObservations(String obs)       { this.observations = obs; }

    public String getPrescription()               { return prescription; }
    public void setPrescription(String presc)     { this.prescription = presc; }

    /** Texto simples para identificar a consulta (util em logs e consola). */
    @Override
    public String toString() {
        return "[" + id + "] Paciente:" + patientId + " Medico:" + doctorId
             + " em " + dateTime + " → " + status;
    }
}
