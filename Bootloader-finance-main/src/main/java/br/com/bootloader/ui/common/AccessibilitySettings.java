package br.com.bootloader.ui.common;

import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.AWTEvent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.AWTEventListener;
import java.awt.event.WindowEvent;
import java.util.prefs.Preferences;

/**
 * Preferências de acessibilidade e atualização global da interface Swing.
 */
public final class AccessibilitySettings {

    private static final String FONT_PROPERTY = "accessibility.baseFont";
    private static final String BACKGROUND_PROPERTY = "accessibility.baseBackground";
    private static final String FOREGROUND_PROPERTY = "accessibility.baseForeground";
    private static final String BORDER_PROPERTY = "accessibility.baseBorder";
    private static final Preferences PREFERENCES =
            Preferences.userNodeForPackage(AccessibilitySettings.class);

    private static boolean initialized;
    private static boolean enlargedFont;
    private static boolean darkMode;

    private AccessibilitySettings() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }
        enlargedFont = PREFERENCES.getBoolean("enlargedFont", false);
        darkMode = PREFERENCES.getBoolean("darkMode", false);
        initialized = true;
        configureTheme();
        Toolkit.getDefaultToolkit().addAWTEventListener(
                new AWTEventListener() {
                    @Override
                    public void eventDispatched(AWTEvent event) {
                        if (event instanceof WindowEvent
                                && ((WindowEvent) event).getID()
                                == WindowEvent.WINDOW_OPENED) {
                            Window window = ((WindowEvent) event).getWindow();
                            SwingUtilities.invokeLater(
                                    () -> applyToWindow(window));
                        }
                    }
                },
                AWTEvent.WINDOW_EVENT_MASK);
    }

    public static boolean isEnlargedFont() {
        return enlargedFont;
    }

    public static boolean isDarkMode() {
        return darkMode;
    }

    public static void apply(boolean useEnlargedFont, boolean useDarkMode) {
        if (!initialized) {
            initialize();
        }
        enlargedFont = useEnlargedFont;
        darkMode = useDarkMode;
        PREFERENCES.putBoolean("enlargedFont", enlargedFont);
        PREFERENCES.putBoolean("darkMode", darkMode);
        configureTheme();

        for (Window window : Window.getWindows()) {
            if (window.isDisplayable()) {
                applyToWindow(window);
            }
        }
    }

    public static void applyToWindow(Window window) {
        captureOriginalStyles(window);
        SwingUtilities.updateComponentTreeUI(window);
        applyStyles(window);
        window.setBackground(AppTheme.BG);
        window.invalidate();
        window.validate();
        window.repaint();
    }

    private static void configureTheme() {
        AppTheme.setDarkMode(darkMode);
        AppTheme.setFontScale(enlargedFont ? 1.2f : 1.0f);

        UIManager.put("control", AppTheme.BG);
        UIManager.put("info", AppTheme.SURFACE);
        UIManager.put("nimbusBase", AppTheme.NAVY);
        UIManager.put("nimbusLightBackground", AppTheme.SURFACE);
        UIManager.put("text", AppTheme.TEXT);
        UIManager.put("window", AppTheme.BG);
        UIManager.put("Panel.background", AppTheme.BG);
        UIManager.put("Viewport.background", AppTheme.BG);
        UIManager.put("ScrollPane.background", AppTheme.BG);
        UIManager.put("ScrollBar.background", AppTheme.BG);
        UIManager.put("ScrollBar.foreground", AppTheme.MUTED);
        UIManager.put("ScrollBar.track", AppTheme.BG);
        UIManager.put("ScrollBar.thumb", AppTheme.LIGHT_GREEN);
        UIManager.put("Label.foreground", AppTheme.TEXT);
        UIManager.put("Button.background", AppTheme.LIGHT_GREEN);
        UIManager.put("Button.foreground", AppTheme.GREEN);
        UIManager.put("CheckBox.background", AppTheme.BG);
        UIManager.put("CheckBox.foreground", AppTheme.TEXT);
        UIManager.put("RadioButton.background", AppTheme.BG);
        UIManager.put("RadioButton.foreground", AppTheme.TEXT);
        UIManager.put("TextField.background", AppTheme.SURFACE);
        UIManager.put("TextField.foreground", AppTheme.TEXT);
        UIManager.put("TextField.caretForeground", AppTheme.TEXT);
        UIManager.put("PasswordField.background", AppTheme.SURFACE);
        UIManager.put("PasswordField.foreground", AppTheme.TEXT);
        UIManager.put("PasswordField.caretForeground", AppTheme.TEXT);
        UIManager.put("TextArea.background", AppTheme.SURFACE);
        UIManager.put("TextArea.foreground", AppTheme.TEXT);
        UIManager.put("TextArea.caretForeground", AppTheme.TEXT);
        UIManager.put("TextPane.background", AppTheme.SURFACE);
        UIManager.put("TextPane.foreground", AppTheme.TEXT);
        UIManager.put("FormattedTextField.background", AppTheme.SURFACE);
        UIManager.put("FormattedTextField.foreground", AppTheme.TEXT);
        UIManager.put("Spinner.background", AppTheme.SURFACE);
        UIManager.put("Spinner.foreground", AppTheme.TEXT);
        UIManager.put("ComboBox.background", AppTheme.SURFACE);
        UIManager.put("ComboBox.foreground", AppTheme.TEXT);
        UIManager.put("List.background", AppTheme.SURFACE);
        UIManager.put("List.foreground", AppTheme.TEXT);
        UIManager.put("Table.background", AppTheme.SURFACE);
        UIManager.put("Table.foreground", AppTheme.TEXT);
        UIManager.put("Table.gridColor", AppTheme.BORDER);
        UIManager.put("Table.selectionBackground", AppTheme.GREEN);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("TableHeader.background", AppTheme.LIGHT_GREEN);
        UIManager.put("TableHeader.foreground", AppTheme.TEXT);
        UIManager.put("TabbedPane.background", AppTheme.BG);
        UIManager.put("TabbedPane.foreground", AppTheme.TEXT);
        UIManager.put("TabbedPane.selected", AppTheme.SURFACE);
        UIManager.put("OptionPane.background", AppTheme.BG);
        UIManager.put("OptionPane.messageForeground", AppTheme.TEXT);
        UIManager.put("OptionPane.foreground", AppTheme.TEXT);
        UIManager.put("ToolTip.background", AppTheme.SURFACE);
        UIManager.put("ToolTip.foreground", AppTheme.TEXT);
        UIManager.put("Separator.foreground", AppTheme.BORDER);
        UIManager.put("Menu.background", AppTheme.BG);
        UIManager.put("Menu.foreground", AppTheme.TEXT);
        UIManager.put("MenuItem.background", AppTheme.BG);
        UIManager.put("MenuItem.foreground", AppTheme.TEXT);
    }

    private static void captureOriginalStyles(Component component) {
        if (component instanceof JComponent) {
            JComponent swingComponent = (JComponent) component;
            if (swingComponent.getClientProperty(FONT_PROPERTY) == null
                    && swingComponent.getFont() != null) {
                swingComponent.putClientProperty(
                        FONT_PROPERTY, swingComponent.getFont());
            }
            if (swingComponent.getClientProperty(BACKGROUND_PROPERTY) == null
                    && swingComponent.getBackground() != null) {
                swingComponent.putClientProperty(
                        BACKGROUND_PROPERTY, swingComponent.getBackground());
            }
            if (swingComponent.getClientProperty(FOREGROUND_PROPERTY) == null
                    && swingComponent.getForeground() != null) {
                swingComponent.putClientProperty(
                        FOREGROUND_PROPERTY, swingComponent.getForeground());
            }
            if (swingComponent.getClientProperty(BORDER_PROPERTY) == null
                    && swingComponent.getBorder() != null) {
                swingComponent.putClientProperty(
                        BORDER_PROPERTY, swingComponent.getBorder());
            }
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                captureOriginalStyles(child);
            }
        }
    }

    private static void applyStyles(Component component) {
        if (component instanceof JComponent) {
            JComponent swingComponent = (JComponent) component;
            Object font = swingComponent.getClientProperty(FONT_PROPERTY);
            if (font instanceof Font) {
                swingComponent.setFont(AppTheme.scaleFont((Font) font));
            }
            Object background =
                    swingComponent.getClientProperty(BACKGROUND_PROPERTY);
            if (background instanceof Color) {
                swingComponent.setBackground(
                        AppTheme.backgroundFor((Color) background));
            }
            Object foreground =
                    swingComponent.getClientProperty(FOREGROUND_PROPERTY);
            if (foreground instanceof Color) {
                swingComponent.setForeground(
                        AppTheme.foregroundFor((Color) foreground));
            }
            Object border = swingComponent.getClientProperty(BORDER_PROPERTY);
            if (border instanceof Border) {
                swingComponent.setBorder(mapBorder((Border) border));
            }
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                applyStyles(child);
            }
        }
    }

    private static Border mapBorder(Border border) {
        if (border instanceof CompoundBorder) {
            CompoundBorder compound = (CompoundBorder) border;
            return new CompoundBorder(
                    mapBorder(compound.getOutsideBorder()),
                    mapBorder(compound.getInsideBorder()));
        }
        if (border instanceof LineBorder) {
            LineBorder line = (LineBorder) border;
            return new LineBorder(AppTheme.borderFor(line.getLineColor()),
                    line.getThickness(), line.getRoundedCorners());
        }
        if (border instanceof EmptyBorder) {
            Insets insets = border.getBorderInsets(null);
            return new EmptyBorder(
                    insets.top, insets.left, insets.bottom, insets.right);
        }
        return border;
    }
}
