package br.com.bootloader.ui.auth;

import br.com.bootloader.application.auth.AuthenticationService;
import br.com.bootloader.domain.auth.AuthUser;
import br.com.bootloader.ui.common.AccessibilitySettings;
import br.com.bootloader.ui.common.AppTheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.sql.SQLException;
import java.util.Arrays;

/**
 * Janela de login e cadastro separada da regra de autenticação.
 */
public final class LoginDialog extends JDialog {

    private final AuthenticationService authenticationService;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private AuthUser authenticatedUser;

    public LoginDialog(AuthenticationService authenticationService) {
        super((JFrame) null, "Bootloader Finance | Entrar", true);
        if (authenticationService == null) {
            throw new IllegalArgumentException("O serviço de autenticação não pode ser nulo.");
        }
        this.authenticationService = authenticationService;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(480, 560);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppTheme.BG);
        root.add(createHeader(), BorderLayout.NORTH);
        cardPanel.setOpaque(false);
        cardPanel.setBorder(new EmptyBorder(24, 34, 30, 34));
        cardPanel.add(createLoginPanel(), "login");
        cardPanel.add(createRegisterPanel(), "register");
        root.add(cardPanel, BorderLayout.CENTER);
        setContentPane(root);
        cardLayout.show(cardPanel, "login");
        AccessibilitySettings.applyToWindow(this);
    }

    public AuthUser showDialog() {
        setVisible(true);
        return authenticatedUser;
    }

    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setBackground(AppTheme.NAVY);
        header.setBorder(new EmptyBorder(28, 34, 24, 34));
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("Bootloader Finance");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 24));
        JLabel subtitle = new JLabel("PLANEJAMENTO FINANCEIRO PESSOAL");
        subtitle.setForeground(new Color(145, 177, 161));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 10));
        header.add(brand);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);
        return header;
    }

    private JPanel createLoginPanel() {
        JPanel panel = createFormPanel();
        panel.add(authTitle("Bem-vindo de volta", "Entre na sua conta para continuar."));
        panel.add(Box.createVerticalStrut(22));
        JTextField username = authTextField();
        JPasswordField password = authPasswordField();
        addAuthField(panel, "Usuário", username);
        addAuthField(panel, "Senha", password);
        panel.add(Box.createVerticalStrut(14));

        JButton login = authButton("Entrar");
        login.addActionListener(event -> {
            char[] enteredPassword = password.getPassword();
            try {
                if (username.getText().trim().isEmpty() || enteredPassword.length == 0) {
                    showAuthMessage("Informe seu usuário e sua senha.");
                    return;
                }
                authenticatedUser = authenticationService.authenticate(
                        username.getText(), enteredPassword);
                if (authenticatedUser == null) {
                    showAuthMessage("Usuário ou senha incorretos.");
                    password.setText("");
                    return;
                }
                dispose();
            } catch (SQLException ex) {
                showAuthError("Não foi possível entrar: " + ex.getMessage());
            } finally {
                Arrays.fill(enteredPassword, '\0');
            }
        });
        panel.add(login);
        panel.add(Box.createVerticalStrut(14));
        panel.add(authLink("Não tem uma conta? Criar conta", "register"));
        return panel;
    }

    private JPanel createRegisterPanel() {
        JPanel panel = createFormPanel();
        panel.add(authTitle("Criar sua conta", "Seus dados ficam armazenados localmente."));
        panel.add(Box.createVerticalStrut(18));
        JTextField username = authTextField();
        JPasswordField password = authPasswordField();
        JPasswordField confirmPassword = authPasswordField();
        addAuthField(panel, "Usuário", username);
        addAuthField(panel, "Senha (mínimo 8 caracteres)", password);
        addAuthField(panel, "Confirme a senha", confirmPassword);
        panel.add(Box.createVerticalStrut(8));

        JButton register = authButton("Criar conta");
        register.addActionListener(event -> {
            String enteredUsername = username.getText().trim();
            char[] enteredPassword = password.getPassword();
            char[] confirmation = confirmPassword.getPassword();
            try {
                if (!enteredUsername.matches("[A-Za-z0-9._-]{3,32}")) {
                    showAuthMessage(
                            "Use um usuário de 3 a 32 caracteres: letras, números, ponto, hífen ou sublinhado.");
                    return;
                }
                if (enteredPassword.length < 8) {
                    showAuthMessage("A senha deve ter pelo menos 8 caracteres.");
                    return;
                }
                if (!Arrays.equals(enteredPassword, confirmation)) {
                    showAuthMessage("As senhas não coincidem.");
                    return;
                }
                authenticatedUser = authenticationService.register(
                        enteredUsername, enteredPassword);
                dispose();
            } catch (SQLException ex) {
                if (ex.getMessage() != null
                        && ex.getMessage().contains("users.username")) {
                    showAuthMessage("Esse nome de usuário já está em uso.");
                } else {
                    showAuthError("Não foi possível criar a conta: " + ex.getMessage());
                }
            } finally {
                Arrays.fill(enteredPassword, '\0');
                Arrays.fill(confirmation, '\0');
            }
        });
        panel.add(register);
        panel.add(Box.createVerticalStrut(10));
        panel.add(authLink("Já tem uma conta? Entrar", "login"));
        return panel;
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    private JLabel authTitle(String title, String subtitle) {
        JLabel label = new JLabel("<html><div style='text-align:center'>" +
                "<span style='font-weight:bold'>" + title +
                "</span><br><span style='color:" + AppTheme.toHex(AppTheme.MUTED) + "'>" +
                subtitle + "</span></div></html>");
        label.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        label.setForeground(AppTheme.TEXT);
        return label;
    }

    private void addAuthField(JPanel panel, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setForeground(new Color(74, 91, 82));
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        field.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);
        panel.add(Box.createVerticalStrut(12));
    }

    private JTextField authTextField() {
        JTextField field = new JTextField();
        styleAuthField(field);
        return field;
    }

    private JPasswordField authPasswordField() {
        JPasswordField field = new JPasswordField();
        styleAuthField(field);
        return field;
    }

    private void styleAuthField(JTextField field) {
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setPreferredSize(new Dimension(340, 38));
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBackground(Color.WHITE);
        field.setBorder(new CompoundBorder(
                new LineBorder(new Color(222, 231, 226)),
                new EmptyBorder(8, 10, 8, 10)));
    }

    private JButton authButton(String text) {
        JButton button = new JButton(text);
        button.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setPreferredSize(new Dimension(340, 42));
        button.setForeground(AppTheme.GREEN);
        button.setBackground(AppTheme.LIGHT_GREEN);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 15, 10, 15));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton authLink(String text, String card) {
        JButton button = new JButton(text);
        button.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        button.setForeground(AppTheme.GREEN);
        button.setBackground(AppTheme.BG);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(event -> cardLayout.show(cardPanel, card));
        return button;
    }

    private void showAuthMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Atenção",
                JOptionPane.WARNING_MESSAGE);
    }

    private void showAuthError(String message) {
        JOptionPane.showMessageDialog(this, message, "Erro de autenticação",
                JOptionPane.ERROR_MESSAGE);
    }
}
