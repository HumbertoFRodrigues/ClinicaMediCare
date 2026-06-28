package clinic.service;

import clinic.model.*;

import java.io.*;
import java.util.*;

/**
 * Serviço de Autenticação - gerencia login e utilizadores do sistema.
 * Verifica credenciais e mantém lista de utilizadores com seus perfis.
 */
public class AuthService {
    private List<User> users = new ArrayList<>(); // Lista de utilizadores registados
    private final File usersFile;                  // Ficheiro onde guardamos os utilizadores

    /**
     * Construtor que carrega os utilizadores do ficheiro ou cria os padrão
     */
    public AuthService(File dataDir) {
        usersFile = new File(dataDir, "users.dat");
        loadUsers();
    }

    /**
     * Carrega utilizadores do ficheiro ou cria os padrão se não existir
     */
    @SuppressWarnings("unchecked")
    private void loadUsers(){
        if (!usersFile.exists()){
            // Criar utilizadores padrão na primeira vez
            users.add(new User("admin", "admin", Role.ADMIN));
            users.add(new User("recep", "recep", Role.RECEPTIONIST));
            users.add(new User("med", "med", Role.DOCTOR));
            saveUsers();
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(usersFile))){
            users = (List<User>) ois.readObject();
        } catch (Exception e){
            users = new ArrayList<>();
        }
    }

    /**
     * Guarda utilizadores no ficheiro
     */
    private void saveUsers(){
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(usersFile))){
            oos.writeObject(users);
        } catch (IOException e){ e.printStackTrace(); }
    }

    /**
     * Autentica um utilizador verificando username e password
     * Retorna Optional com o User se credenciais válidas
     */
    public Optional<User> authenticate(String username, String password){
        return users.stream().filter(u->u.getUsername().equals(username) && u.getPassword().equals(password)).findFirst();
    }

    /**
     * Adiciona um novo utilizador ao sistema
     * Retorna false se o utilizador já existe
     */
    public boolean addUser(String username, String password, Role role){
        if (users.stream().anyMatch(u->u.getUsername().equals(username))) return false;
        users.add(new User(username,password,role));
        saveUsers();
        return true;
    }
}
