package br.com.bootloader;

import br.com.bootloader.application.auth.AuthenticationService;
import br.com.bootloader.application.auth.PasswordHasher;
import br.com.bootloader.domain.auth.AuthUser;
import br.com.bootloader.infrastructure.persistence.sqlite.SqliteConnectionFactory;
import br.com.bootloader.infrastructure.persistence.sqlite.SqliteInventoryRepository;
import br.com.bootloader.infrastructure.persistence.sqlite.SqliteSimulationRepository;
import br.com.bootloader.infrastructure.persistence.sqlite.SqliteStoreOperationsRepository;
import br.com.bootloader.infrastructure.persistence.sqlite.SqliteUserRepository;
import br.com.bootloader.ui.auth.LoginDialog;
import br.com.bootloader.ui.common.AccessibilitySettings;
import br.com.bootloader.ui.main.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.sql.SQLException;

/**
 * Ponto de composição da aplicação Bootloader Finance.
 */
public final class BootloaderFinance {

    private BootloaderFinance() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                ignored.printStackTrace();
            }
            AccessibilitySettings.initialize();

            try {
                SqliteConnectionFactory connectionFactory =
                        new SqliteConnectionFactory();
                SqliteUserRepository userRepository =
                        new SqliteUserRepository(connectionFactory);
                PasswordHasher passwordHasher = new PasswordHasher();
                AuthenticationService authenticationService =
                        new AuthenticationService(userRepository, passwordHasher);

                AuthUser user = new LoginDialog(authenticationService).showDialog();
                if (user == null) {
                    return;
                }

                SqliteSimulationRepository simulationRepository =
                        new SqliteSimulationRepository(connectionFactory);
                SqliteInventoryRepository inventoryRepository =
                        new SqliteInventoryRepository(connectionFactory);
                SqliteStoreOperationsRepository storeOperationsRepository =
                        new SqliteStoreOperationsRepository(connectionFactory);

                MainFrame mainFrame = new MainFrame(
                        user,
                        authenticationService,
                        simulationRepository,
                        inventoryRepository,
                        storeOperationsRepository,
                        () -> {
                            java.awt.Window[] windows =
                                    java.awt.Window.getWindows();
                            for (java.awt.Window window : windows) {
                                window.dispose();
                            }
                            showLogin(authenticationService);
                        });
                mainFrame.setVisible(true);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                        null,
                        "Não foi possível abrir o banco de dados.\n"
                                + ex.getMessage(),
                        "Erro de inicialização",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private static void showLogin(AuthenticationService authenticationService) {
        AuthUser user = new LoginDialog(authenticationService).showDialog();
        if (user == null) {
            return;
        }

        try {
            SqliteConnectionFactory connectionFactory =
                    new SqliteConnectionFactory();
            MainFrame mainFrame = new MainFrame(
                    user,
                    authenticationService,
                    new SqliteSimulationRepository(connectionFactory),
                    new SqliteInventoryRepository(connectionFactory),
                    new SqliteStoreOperationsRepository(connectionFactory),
                    () -> {
                        java.awt.Window[] windows =
                                java.awt.Window.getWindows();
                        for (java.awt.Window window : windows) {
                            window.dispose();
                        }
                        showLogin(authenticationService);
                    });
            mainFrame.setVisible(true);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "Não foi possível abrir o banco de dados.\n"
                            + ex.getMessage(),
                    "Erro de inicialização",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
