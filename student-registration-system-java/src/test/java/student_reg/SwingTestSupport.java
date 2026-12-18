package student_reg;

import java.awt.AWTEvent;
import java.awt.Component;
import java.awt.Container;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.AWTEventListener;
import java.awt.event.WindowEvent;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Headless-safe Swing test utilities:
 * <ul>
 *   <li>Intercepts modal {@link JOptionPane} dialogs, records their messages, and disposes them immediately.</li>
 *   <li>Executes Swing interactions synchronously on the EDT.</li>
 *   <li>Provides reflection helpers for private NetBeans-generated form components.</li>
 *   <li>Disposes all opened windows after each test.</li>
 * </ul>
 */
public final class SwingTestSupport {

    private static final List<String> CAPTURED_DIALOGS = Collections.synchronizedList(new ArrayList<>());
    private static AWTEventListener dialogListener;

    private SwingTestSupport() {
    }

    public static void installDialogInterceptor() {
        CAPTURED_DIALOGS.clear();
        if (dialogListener == null) {
            dialogListener = event -> {
                if (event instanceof WindowEvent we && we.getID() == WindowEvent.WINDOW_OPENED) {
                    Window w = we.getWindow();
                    if (w instanceof JDialog dialog) {
                        JOptionPane pane = findOptionPane(dialog);
                        if (pane != null && pane.getMessage() != null) {
                            CAPTURED_DIALOGS.add(String.valueOf(pane.getMessage()));
                        }
                        dialog.dispose();
                    }
                }
            };
            Toolkit.getDefaultToolkit().addAWTEventListener(dialogListener, AWTEvent.WINDOW_EVENT_MASK);
        }
    }

    public static List<String> getCapturedDialogs() {
        synchronized (CAPTURED_DIALOGS) {
            return new ArrayList<>(CAPTURED_DIALOGS);
        }
    }

    public static void clearCapturedDialogs() {
        CAPTURED_DIALOGS.clear();
    }

    public static void disposeAllWindows() {
        onEdt(() -> {
            for (Window w : Window.getWindows()) {
                if (w.isDisplayable()) {
                    w.dispose();
                }
            }
        });
    }

    public static void onEdt(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
        } else {
            try {
                SwingUtilities.invokeAndWait(action);
            } catch (Exception e) {
                throw new RuntimeException("EDT execution failed", e);
            }
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T onEdtGet(Supplier<T> supplier) {
        if (SwingUtilities.isEventDispatchThread()) {
            return supplier.get();
        }
        final Object[] holder = new Object[1];
        onEdt(() -> holder[0] = supplier.get());
        return (T) holder[0];
    }

    public static void setText(Object target, String fieldName, String value) {
        onEdt(() -> {
            Object comp = getField(target, fieldName);
            if (comp instanceof JPasswordField pf) {
                pf.setText(value);
            } else if (comp instanceof JTextField tf) {
                tf.setText(value);
            } else {
                throw new IllegalArgumentException("Unsupported text component: " + fieldName);
            }
        });
    }

    public static String getText(Object target, String fieldName) {
        return onEdtGet(() -> {
            Object comp = getField(target, fieldName);
            if (comp instanceof JPasswordField pf) {
                return new String(pf.getPassword());
            } else if (comp instanceof JTextField tf) {
                return tf.getText();
            } else if (comp instanceof JLabel lbl) {
                return lbl.getText();
            }
            throw new IllegalArgumentException("Unsupported component: " + fieldName);
        });
    }

    public static void click(Object target, String buttonFieldName) {
        onEdt(() -> {
            JButton button = (JButton) getField(target, buttonFieldName);
            button.doClick();
        });
    }

    public static void setSelected(Object target, String radioFieldName, boolean selected) {
        onEdt(() -> {
            JRadioButton radio = (JRadioButton) getField(target, radioFieldName);
            radio.setSelected(selected);
        });
    }

    public static boolean isSelected(Object target, String radioFieldName) {
        return onEdtGet(() -> ((JRadioButton) getField(target, radioFieldName)).isSelected());
    }

    public static void selectItem(Object target, String comboFieldName, String item) {
        onEdt(() -> {
            @SuppressWarnings("unchecked")
            JComboBox<String> combo = (JComboBox<String>) getField(target, comboFieldName);
            combo.setSelectedItem(item);
        });
    }

    public static String getSelectedItem(Object target, String comboFieldName) {
        return onEdtGet(() -> {
            @SuppressWarnings("unchecked")
            JComboBox<String> combo = (JComboBox<String>) getField(target, comboFieldName);
            Object sel = combo.getSelectedItem();
            return sel != null ? sel.toString() : null;
        });
    }

    public static int getTableRowCount(Object target, String tableFieldName) {
        return onEdtGet(() -> ((JTable) getField(target, tableFieldName)).getRowCount());
    }

    public static Object getTableValueAt(Object target, String tableFieldName, int row, int col) {
        return onEdtGet(() -> ((JTable) getField(target, tableFieldName)).getValueAt(row, col));
    }

    public static <T extends JFrame> T findOpenFrame(Class<T> frameClass) {
        return onEdtGet(() -> {
            Window[] windows = Window.getWindows();
            for (int i = windows.length - 1; i >= 0; i--) {
                Window w = windows[i];
                if (w.isDisplayable() && frameClass.isInstance(w)) {
                    return frameClass.cast(w);
                }
            }
            return null;
        });
    }

    private static Object getField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException("Failed to access field '" + fieldName + "' on " + target.getClass().getSimpleName(), e);
        }
    }

    private static JOptionPane findOptionPane(Container container) {
        for (Component c : container.getComponents()) {
            if (c instanceof JOptionPane pane) {
                return pane;
            }
            if (c instanceof Container child) {
                JOptionPane found = findOptionPane(child);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
