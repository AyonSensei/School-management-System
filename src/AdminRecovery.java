import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import javax.swing.*;

/** Local recovery tool for the owner of the school's data file. */
public final class AdminRecovery {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                SchoolFiles.prepare();
                Path file = SchoolFiles.DATA;
                if (!Files.exists(file)) {
                    JOptionPane.showMessageDialog(null, "Open the web portal to create your first administrator.");
                    return;
                }
                var school = SchoolManagementSystem.load(file);
                var first = new JPasswordField(20);
                var second = new JPasswordField(20);
                Object[] fields = {"Admin: " + school.admin.id(), "New password (8+ characters)", first,
                                   "Confirm new password", second};
                if (JOptionPane.showConfirmDialog(null, fields, "Reset admin password",
                        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
                char[] password = first.getPassword();
                char[] confirmation = second.getPassword();
                try {
                    if (!Arrays.equals(password, confirmation)) throw new InvalidPasswordException("Passwords differ.");
                    Credential credential = new Credential(password);
                    school = SchoolManagementSystem.load(file);
                    Path backup = Files.createTempFile(file.getParent(), "school-before-reset-", ".bak");
                    Files.copy(file, backup, StandardCopyOption.REPLACE_EXISTING);
                    school.admin = new Admin(school.admin.id(), school.admin.name(), credential);
                    school.save(file);
                    JOptionPane.showMessageDialog(null, "Password reset. Sign in to the web portal as " + school.admin.id());
                } finally {
                    Arrays.fill(password, (char) 0);
                    Arrays.fill(confirmation, (char) 0);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Password reset", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
