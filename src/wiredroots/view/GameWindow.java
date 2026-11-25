package wiredroots.view;

import java.awt.*;
import javax.swing.*;

public class GameWindow extends JFrame {
    public GameWindow() {
        // Window configuration
        setTitle("Wired Roots");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main layout
        setLayout(new BorderLayout());

        // Temporary title
        JLabel titleLabel = new JLabel(
            "WIRED ROOTS",
            SwingConstants.CENTER
        );
        titleLabel.setFont(
            new Font("Serif", Font.BOLD, 36)
        );
        add(titleLabel, BorderLayout.CENTER);
    }
}
