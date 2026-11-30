package br.com.bootloader.application.auth;

import br.com.bootloader.domain.auth.AuthUser;

import java.sql.SQLException;

/**
 * Contrato de persistência para usuários e autenticação.
 */
public interface UserRepository {
    /**
     * Consulta os dados necessários para autenticar um usuário pelo nome.
     *
     * @param username nome de usuário
     * @return dados de autenticação, ou {@code null} quando o usuário não existir
     * @throws SQLException quando ocorrer uma falha no acesso aos dados
     */
    UserCredentials findCredentialsByUsername(String username) throws SQLException;

    /**
     * Cria uma conta de usuário.
     *
     * @param username nome de usuário
     * @param passwordSalt salt da senha
     * @param passwordHash hash da senha
     * @param iterations número de iterações usadas no hash
     * @return usuário criado
     * @throws SQLException quando ocorrer uma falha no acesso aos dados
     */
    AuthUser register(String username, byte[] passwordSalt, byte[] passwordHash, int iterations) throws SQLException;
}
