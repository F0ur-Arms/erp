package edu.univ.erp;

import edu.univ.erp.ui.common.Ui;
import edu.univ.erp.auth.PasswordHash;
import edu.univ.erp.ui.LoginWindow;

import javax.swing.*;

/**
 * Main entry point for the University ERP System
 */
public class Main {
    public static void main(String[] args) {
        // TEMPORARY: Generate password hash for "password123"
        // Remove this after fixing passwords in database
        if (args.length > 0 && "genhash".equals(args[0])) {
            String hash = PasswordHash.hashPassword("password123");
            System.out.println("\n========================================");
            System.out.println("Password Hash for 'password123':");
            System.out.println(hash);
            System.out.println("========================================");
            System.out.println("\nUse this hash in MySQL:");
            System.out.println("UPDATE users_auth SET password_hash = '" + hash + "' WHERE username IN ('admin1', 'inst1', 'inst2', 'inst3', 'stu1', 'stu2', 'stu3', 'stu4');\n");
            return;
        }
        
        // Set Look and Feel
        Ui.initLookAndFeel();

        // Schedule GUI creation on Event Dispatch Thread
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

