package edu.univ.erp;

import edu.univ.erp.ui.common.Ui;
import edu.univ.erp.auth.PasswordHash;
import edu.univ.erp.ui.LoginWindow;

import javax.swing.*;

// main entry point
public class Main {
    public static void main(String[] args) {
        // generate password hash
        if (args.length > 0 && "genhash".equals(args[0])) {
            String hash = PasswordHash.hashPassword("password");
            System.out.println("\n========================================");
            System.out.println("Password Hash for 'password':");
            System.out.println(hash);
            System.out.println("========================================");
            System.out.println("\nUse this hash in MySQL:");
            System.out.println("UPDATE users_auth SET password_hash = '" + hash + "' WHERE username IN ('admin1', 'inst1', 'inst2', 'inst3', 'stu1', 'stu2', 'stu3', 'stu4');\n");
            return;
        }
        
        // init ui
        Ui.initLookAndFeel();

        // create gui
        SwingUtilities.invokeLater(() -> {
            try {
                new LoginWindow().setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                    "Failed to start application: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        });
    }
}

