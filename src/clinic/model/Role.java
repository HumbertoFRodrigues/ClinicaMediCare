package clinic.model;

/**
 * Este enum define os tres tipos de conta que existem no sistema.
 *
 * Cada utilizador tem um destes perfis, e e o perfil que decide o que
 * ele pode ou nao fazer na aplicacao. Por exemplo, so o ADMIN pode
 * apagar medicos, e so o DOCTOR pode concluir consultas.
 *
 * Usei enum em vez de String para o Java me avisar se eu escrever
 * um perfil errado — muito mais seguro do que confiar em Strings soltas.
 */
public enum Role {

    ADMIN,        // administrador — acesso total, pode fazer tudo
    RECEPTIONIST, // recepcionista — gere pacientes e agenda consultas
    DOCTOR        // medico — conclui consultas e regista diagnosticos
}
