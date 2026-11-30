package br.com.bootloader.domain.auth;

import java.util.Objects;

/**
 * Representa o usuário autenticado na aplicação.
 */
public final class AuthUser {

    private final long id;
    private final String username;

    /**
     * Cria uma representação de usuário autenticado.
     *
     * @param id identificador único do usuário
     * @param username nome de usuário autenticado
     * @throws IllegalArgumentException quando o nome de usuário estiver vazio
     */
    public AuthUser(long id, String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome de usuário não pode estar vazio.");
        }
        this.id = id;
        this.username = username.trim();
    }

    /**
     * Obtém o identificador único do usuário.
     *
     * @return identificador do usuário
     */
    public long getId() {
        return id;
    }

    /**
     * Obtém o nome de usuário autenticado.
     *
     * @return nome de usuário
     */
    public String getUsername() {
        return username;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof AuthUser other)) {
            return false;
        }
        return id == other.id && username.equals(other.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, username);
    }

    @Override
    public String toString() {
        return "AuthUser{id=" + id + ", username='" + username + "'}";
    }
}
