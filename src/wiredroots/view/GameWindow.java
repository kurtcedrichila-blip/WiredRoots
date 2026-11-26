
package wiredroots.view;

import java.awt.*;
import javax.swing.*;
import wiredroots.controller.GameController;
import wiredroots.model.Choice;
import wiredroots.model.StoryNode;

public class GameWindow extends JFrame {
    private GameController controller;
    private BackgroundPanel backgroundPanel;
    private JLabel characterLabel;
    private JTextArea dialogueArea;
    private JPanel choicesPanel;
    private JButton nextButton;

    public GameWindow(GameController controller) {
        this.controller = controller;

        // Window configuration
        setTitle("Wired Roots");
        setSize(1280, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main background panel
        backgroundPanel = new BackgroundPanel();
        backgroundPanel.setLayout(new BorderLayout());

        // Dialogue interface
        createDialogueInterface();

        setContentPane(backgroundPanel);

        // Display the starting scene
        displayCurrentScene();
    }

    private void createDialogueInterface() {
        // Main dialogue container
        JPanel dialoguePanel = new JPanel();
        dialoguePanel.setLayout(
            new BoxLayout(dialoguePanel, BoxLayout.Y_AXIS)
        );
        dialoguePanel.setBackground(
            new Color(15, 22, 18, 230)
        );
        dialoguePanel.setBorder(
            BorderFactory.createEmptyBorder(18, 25, 18, 25)
        );

        // Character name
        characterLabel = new JLabel("Narrator");
        characterLabel.setFont(
            new Font("Serif", Font.BOLD, 24)
        );
        characterLabel.setForeground(Color.WHITE);
        characterLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Dialogue text
        dialogueArea = new JTextArea(3, 50);
        dialogueArea.setFont(
            new Font("SansSerif", Font.PLAIN, 19)
        );
        dialogueArea.setForeground(Color.WHITE);
        dialogueArea.setBackground(
            new Color(15, 22, 18, 230)
        );
        dialogueArea.setLineWrap(true);
        dialogueArea.setWrapStyleWord(true);
        dialogueArea.setEditable(false);
        dialogueArea.setFocusable(false);
        dialogueArea.setOpaque(false);

        // Choice buttons container
        choicesPanel = new JPanel();
        choicesPanel.setLayout(
            new BoxLayout(choicesPanel, BoxLayout.Y_AXIS)
        );
        choicesPanel.setOpaque(false);

        // Next button
        nextButton = new JButton("Next");
        nextButton.setFont(
            new Font("SansSerif", Font.BOLD, 16)
        );
        nextButton.setBackground(
            new Color(76, 105, 70)
        );
        nextButton.setForeground(Color.WHITE);
        nextButton.setFocusPainted(false);
        nextButton.setAlignmentX(Component.RIGHT_ALIGNMENT);

        nextButton.addActionListener(e -> {
            if (controller.advanceToNextScene()) {
                displayCurrentScene();
            }
        });

        // Button container
        JPanel controlsPanel = new JPanel(
            new BorderLayout(0, 10)
        );
        controlsPanel.setOpaque(false);
        controlsPanel.add(choicesPanel, BorderLayout.CENTER);
        controlsPanel.add(nextButton, BorderLayout.SOUTH);

        // Assemble dialogue interface
        dialoguePanel.add(characterLabel);
        dialoguePanel.add(Box.createVerticalStrut(10));
        dialoguePanel.add(dialogueArea);
        dialoguePanel.add(Box.createVerticalStrut(12));
        dialoguePanel.add(controlsPanel);

        backgroundPanel.add(
            dialoguePanel,
            BorderLayout.SOUTH
        );
    }

    // Displays the current story scene
    private void displayCurrentScene() {

        StoryNode currentScene = controller.getCurrentScene();

        if (currentScene == null) {
            characterLabel.setText("Error");
            dialogueArea.setText("Unable to load this scene.");
            choicesPanel.removeAll();
            nextButton.setVisible(false);
            return;
        }

        // Update background
        backgroundPanel.setBackgroundImage(
            currentScene.getBackgroundPath()
        );

        // Update character name
        String characterName = currentScene.getCharacterName();

        if (characterName == null || characterName.isEmpty()) {
            characterName = "Narrator";
        }

        characterLabel.setText(characterName);

        // Update dialogue
        dialogueArea.setText(currentScene.getDialogue());
        dialogueArea.setCaretPosition(0);

        // Remove previous choices
        choicesPanel.removeAll();

        // Display available choices
        if (!currentScene.getChoices().isEmpty()) {

            for (int i = 0;
                    i < currentScene.getChoices().size();
                    i++) {

                final int choiceIndex = i;

                Choice choice = currentScene.getChoices().get(i);

                JButton choiceButton = new JButton(
                    choice.getChoiceText()
                );

                choiceButton.setFont(
                    new Font("SansSerif", Font.PLAIN, 15)
                );
                choiceButton.setAlignmentX(
                    Component.LEFT_ALIGNMENT
                );

                choiceButton.addActionListener(e -> {

                    if (controller.selectChoice(choiceIndex)) {
                        displayCurrentScene();
                    }
                });

                choicesPanel.add(choiceButton);
                choicesPanel.add(
                    Box.createVerticalStrut(8)
                );
            }

            nextButton.setVisible(false);

        } else {

            // Show Next only when automatic progression exists
            String nextSceneId = currentScene.getNextSceneId();

            boolean hasNextScene =
                nextSceneId != null && !nextSceneId.isEmpty();

            nextButton.setVisible(true);
            nextButton.setEnabled(hasNextScene);

            if (hasNextScene) {
                nextButton.setText("Next");
            } else {
                nextButton.setText("The End");
            }
        }

        // Refresh interface
        choicesPanel.revalidate();
        choicesPanel.repaint();

        backgroundPanel.repaint();
    }

    // Handles background image rendering
    private class BackgroundPanel extends JPanel {

        private Image backgroundImage;

        public void setBackgroundImage(String path) {

            backgroundImage = null;

            if (path != null && !path.isEmpty()) {

                ImageIcon imageIcon = new ImageIcon(path);

                if (imageIcon.getIconWidth() > 0) {
                    backgroundImage = imageIcon.getImage();
                }
            }

            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            // Default forest-colored background
            GradientPaint gradient = new GradientPaint(
                0, 0,
                new Color(67, 91, 64),
                0, getHeight(),
                new Color(20, 35, 29)
            );

            g2.setPaint(gradient);
            g2.fillRect(0, 0, getWidth(), getHeight());

            // Draw background image if available
            if (backgroundImage != null) {

                g2.drawImage(
                    backgroundImage,
                    0,
                    0,
                    getWidth(),
                    getHeight(),
                    this
                );
            }

            g2.dispose();
        }
    }
}