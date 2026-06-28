package clinic.model;

import java.io.Serializable;

/**
 * Representa uma conta de utilizador no sistema.
 *
 * Cada pessoa que faz login tem um User com tres coisas:
 *   - o nome de utilizador (que escreve no campo "Utilizador")
 *   - a senha (que escreve no campo "Senha")
 *   - o perfil (ADMIN, RECEPTIONIST ou DOCTOR) — define o que pode fazer
 *
 * Esta classe implementa Serializable porque o AuthService guarda a lista
 * de utilizadores num ficheiro "users.dat". Sem isso nao conseguiamos
 * gravar os objetos para disco e carregar na proxima vez que o programa abre.
 *
 * Nota: neste projeto a senha fica em texto simples por simplicidade.
 * Numa aplicacao real devia usar hashing (ex: BCrypt) para proteger melhor.
 */
public class User implements Serializable {

    // Este numero serve para o Java verificar a compatibilidade do ficheiro
    // quando carrega os dados guardados. Se mudarmos a classe e esquecermos
    // de atualizar este valor, pode dar erro ao carregar dados antigos.
    private static final long serialVersionUID = 1L;

    private String username; // nome de utilizador para o login
    private String password; // senha (texto simples — ver nota acima)
    private Role role;       // perfil que define as permissoes

    /** Construtor vazio — necessario para a serializacao Java funcionar. */
    public User() {}

    /**
     * Cria um utilizador com todos os dados de uma vez.
     * E assim que o AuthService cria as contas padrao (admin, recep, med).
     */
    public User(String username, String password, Role role) {
        this.username = username;
        this.password = password;
        this.role     = role;
    }

    // Getters — so leitura, sem setters porque uma conta nao muda apos criada
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public Role   getRole()     { return role; }
}
