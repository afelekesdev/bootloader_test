package br.com.bootloader.application.auth;

import br.com.bootloader.domain.auth.AuthUser;

import java.sql.SQLException;

/**
 * Coordena autenticação e criação de contas sem depender da interface gráfica.
 */
public final class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    /**
     * Cria o serviço de autenticação.
     *
     * @param userRepository repositório de usuários
     * @param passwordHasher componente de proteção de senha
     */
    public AuthenticationService(UserRepository userRepository, PasswordHasher passwordHasher) {
        if (userRepository == null) {
            throw new IllegalArgumentException("O repositório de usuários não pode ser nulo.");
        }
        if (passwordHasher == null) {
            throw new IllegalArgumentException("O componente de hash não pode ser nulo.");
        }
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    /**
     * Autentica um usuário usando o mesmo algoritmo PBKDF2 armazenado no banco.
     *
     * @param username nome informado pelo usuário
     * @param password senha informada pelo usuário
     * @return usuário autenticado, ou {@code null} quando as credenciais forem inválidas
     * @throws SQLException quando ocorrer uma falha no acesso aos dados
     */
    public AuthUser authenticate(String username, char[] password) throws SQLException {
        if (username == null || password == null) {
            return null;
        }

        String normalizedUsername = username.trim();
        if (normalizedUsername.isEmpty() || password.length == 0) {
            return null;
        }

        UserCredentials credentials = userRepository.findCredentialsByUsername(normalizedUsername);
        if (credentials == null) {
            return null;
        }

        byte[] actualHash = passwordHasher.hashPassword(
                password,
                credentials.getPasswordSalt(),
                credentials.getIterations());

        if (!passwordHasher.matches(credentials.getPasswordHash(), actualHash)) {
            return null;
        }

        return new AuthUser(credentials.getUserId(), credentials.getUsername());
    }

    /**
     * Cria uma conta usando salt individual e 120.000 iterações.
     *
     * @param username nome do novo usuário
     * @param password senha do novo usuário
     * @return usuário criado
     * @throws SQLException quando ocorrer uma falha no acesso aos dados
     */
    public AuthUser register(String username, char[] password) throws SQLException {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe o nome de usuário.");
        }
        if (password == null) {
            throw new IllegalArgumentException("Informe a senha.");
        }

        byte[] salt = passwordHasher.newSalt();
        byte[] passwordHash = passwordHasher.hashPassword(
                password,
                salt,
                PasswordHasher.PASSWORD_ITERATIONS);

        return userRepository.register(
                username.trim(),
                salt,
                passwordHash,
                PasswordHasher.PASSWORD_ITERATIONS);
    }
}
