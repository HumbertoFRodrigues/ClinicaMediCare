package clinic.model;

/**
 * Este enum representa os estados possiveis de uma consulta.
 *
 * Usei um enum aqui porque uma consulta so pode estar num de tres estados.
 * Se usasse uma String normal, nada impedia alguem de escrever "marcada"
 * em vez de "SCHEDULED" e o codigo todo partiria. Com enum, o Java ja
 * recusa qualquer valor que nao seja um destes tres.
 */
public enum AppointmentStatus {

    SCHEDULED,  // a consulta foi marcada mas ainda nao aconteceu
    COMPLETED,  // a consulta ja foi realizada e tem diagnostico registado
    CANCELLED   // a consulta foi cancelada (nao vai acontecer)
}
