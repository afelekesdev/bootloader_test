package br.com.bootloader.application.auth;

/**
 * Dados persistidos necessários para verificar a senha de um usuário.
 */
public final class UserCredentials {

    private final long userId;
    private final String username;
    private final byte[] passwordSalt;
    private final byte[] passwordHash;
    private final int iterations;

    /**
     * Cria um registro de credenciais.
     *
     * @param userId identificador do usuário
     * @param username nome armazenado do usuário
     * @param passwordSalt salt da senha
     * @param passwordHash hash armazenado da senha
     * @param iterations quantidade de iterações PBKDF2
     */
    public UserCredentials(long userId, String username, byte[] passwordSalt, byte[] passwordHash, int iterations) {
        this.userId = userId;
        this.username = username;
        this.passwordSalt = passwordSalt.clone();
        this.passwordHash = passwordHash.clone();
        this.iterations = iterations;
    }

    /**
     * @return identificador do usuário
     */
    public long getUserId() {
        return userId;
    }

    /**
     * @return nome armazenado do usuário
     */
    public String getUsername() {
        return username;
    }

    /**
     * @return cópia do salt armazenado
     */
    public byte[] getPasswordSalt() {
        return passwordSalt.clone();
    }

    /**
     * @return cópia do hash armazenado
     */
    public byte[] getPasswordHash() {
        return passwordHash.clone();
    }

    /**
     * @return número de iterações PBKDF2
     */
    public int getIterations() {
        return iterations;
    }
}
