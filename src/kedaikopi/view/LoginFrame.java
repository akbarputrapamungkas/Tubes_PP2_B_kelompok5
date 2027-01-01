package kedaikopi.view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import kedaikopi.dao.PenggunaDAO;
import kedaikopi.dao.impl.PenggunaDAOImpl;
import kedaikopi.model.Pengguna;
import kedaikopi.util.PasswordUtil;
import kedaikopi.util.SessionManager;
import kedaikopi.util.ValidationUtil;

/**
 * Form autentikasi pengguna (F1) dengan validasi hash SHA-256 ke tabel pengguna.
 */
public class LoginFrame extends JFrame {
    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final JButton btnLogin = new JButton("Masuk");
    private final PenggunaDAO penggunaDAO = new PenggunaDAOImpl();

    public LoginFrame() {
        setTitle("Login - Kasir dan Stok Kedai Kopi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 260);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel lblTitle = new JLabel("Sistem Kasir & Stok Kedai Kopi", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        root.add(lblTitle, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Username"), gbc);
        gbc.gridx = 1;
        form.add(txtUsername, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("Password"), gbc);
        gbc.gridx = 1;
        form.add(txtPassword, gbc);

        root.add(form, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.add(btnLogin);
        root.add(bottom, BorderLayout.SOUTH);

        btnLogin.addActionListener(e -> doLogin());
        txtPassword.addActionListener(e -> doLogin());

        setContentPane(root);
    }

    private void doLogin() {
        final String username;
        final String rawPassword;
        try {
            username = ValidationUtil.requireNonEmpty(txtUsername.getText(), "Username");
            rawPassword = ValidationUtil.requireNonEmpty(new String(txtPassword.getPassword()), "Password");
        } catch (IllegalArgumentException ex) {
            ValidationUtil.showError(this, ex.getMessage());
            return;
        }

        final String hash = PasswordUtil.sha256(rawPassword);
        btnLogin.setEnabled(false);

        SwingWorker<Pengguna, Void> worker = new SwingWorker<Pengguna, Void>() {
            @Override
            protected Pengguna doInBackground() throws Exception {
                return penggunaDAO.login(username, hash);
            }

            @Override
            protected void done() {
                btnLogin.setEnabled(true);
                try {
                    Pengguna user = get();
                    if (user == null) {
                        ValidationUtil.showError(LoginFrame.this, "Username atau kata sandi salah.");
                        return;
                    }
                    SessionManager.setCurrentUser(user);
                    MainFrame mainFrame = new MainFrame();
                    mainFrame.setVisible(true);
                    dispose();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    ValidationUtil.showError(LoginFrame.this, "Gagal menghubungi basis data: " + cause.getMessage());
                }
            }
        };
        worker.execute();
    }
}
