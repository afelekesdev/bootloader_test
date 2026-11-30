package br.com.bootloader.application.auth;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.SQLException;

/**
 * Responsável por gerar e verificar hashes PBKDF2 das senhas.
 */
public final class PasswordHasher {

    public static final int PASSWORD_ITERATIONS = 120_000;
    public static final int SALT_LENGTH = 16;
    public static final int HASH_LENGTH = 32;

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private final SecureRandom secureRandom;

    /**
     * Cria o componente de hash usando uma fonte segura de aleatoriedade.
     */
    public PasswordHasher() {
        this(new SecureRandom());
    }

    /**
     * Cria o componente de hash com a fonte segura informada.
     *
     * @param secureRandom gerador usado para criar novos salts
     */
    PasswordHasher(SecureRandom secureRandom) {
        if (secureRandom == null) {
            throw new IllegalArgumentException("A fonte de aleatoriedade não pode ser nula.");
        }
        this.secureRandom = secureRandom;
    }

    /**
     * Gera um novo salt de comprimento fixo.
     *
     * @return salt aleatório
     */
    public byte[] newSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        secureRandom.nextBytes(salt);
        return salt;
    }

    /**
     * Calcula o hash PBKDF2-SHA256 da senha.
     *
     * @param password senha fornecida pelo usuário
     * @param salt salt associado à senha
     * @param iterations número de iterações
     * @return hash calculado
     * @throws SQLException quando a implementação criptográfica não estiver disponível
     */
    public byte[] hashPassword(char[] password, byte[] salt, int iterations) throws SQLException {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, HASH_LENGTH * 8);
        try {
            return SecretKeyFactory.getInstance(ALGORITHM)
                    .generateSecret(spec)
                    .getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new SQLException("Não foi possível proteger a senha.", ex);
        } finally {
            spec.clearPassword();
        }
    }

    /**
     * Compara dois hashes em tempo resistente a ataques por comparação de conteúdo.
     *
     * @param expectedHash hash armazenado
     * @param actualHash hash calculado
     * @return {@code true} quando os hashes forem iguais
     */
    public boolean matches(byte[] expectedHash, byte[] actualHash) {
        return MessageDigest.isEqual(expectedHash, actualHash);
    }
}
