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

        setTitle("Wired Roots");
        setSize(1280, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        backgroundPanel = new BackgroundPanel();
        backgroundPanel.setLayout(new BorderLayout());

        createDialogueInterface();
        setContentPane(backgroundPanel);
        displayCurrentScene();
    }

    private void createDialogueInterface() {
        JPanel dialoguePanel = new JPanel();
        dialoguePanel.setLayout(
            new BoxLayout(dialoguePanel, BoxLayout.Y_AXIS)
        );
        dialoguePanel.setBackground(new Color(15, 22, 18, 230));
        dialoguePanel.setBorder(
            BorderFactory.createEmptyBorder(18, 25, 18, 25)
        );

        characterLabel = new JLabel("Narrator");
        characterLabel.setFont(new Font("Serif", Font.BOLD, 24));
        characterLabel.setForeground(Color.WHITE);
        characterLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        dialogueArea = new JTextArea(3, 50);
        dialogueArea.setFont(new Font("SansSerif", Font.PLAIN, 19));
        dialogueArea.setForeground(Color.WHITE);
        dialogueArea.setBackground(new Color(15, 22, 18, 230));
        dialogueArea.setLineWrap(true);
        dialogueArea.setWrapStyleWord(true);
        dialogueArea.setEditable(false);
        dialogueArea.setFocusable(false);
        dialogueArea.setOpaque(false);

        choicesPanel = new JPanel();
        choicesPanel.setLayout(
            new BoxLayout(choicesPanel, BoxLayout.Y_AXIS)
        );
        choicesPanel.setOpaque(false);

        nextButton = new JButton("Next");
        nextButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        nextButton.setBackground(new Color(76, 105, 70));
        nextButton.setForeground(Color.WHITE);
        nextButton.setFocusPainted(false);
        nextButton.setAlignmentX(Component.RIGHT_ALIGNMENT);

        nextButton.addActionListener(e -> {
            if (controller.advanceToNextScene()) {
                displayCurrentScene();
            }
        });

        JPanel controlsPanel = new JPanel(new BorderLayout(0, 10));
        controlsPanel.setOpaque(false);
        controlsPanel.add(choicesPanel, BorderLayout.CENTER);
        controlsPanel.add(nextButton, BorderLayout.SOUTH);

        dialoguePanel.add(characterLabel);
        dialoguePanel.add(Box.createVerticalStrut(10));
        dialoguePanel.add(dialogueArea);
        dialoguePanel.add(Box.createVerticalStrut(12));
        dialoguePanel.add(controlsPanel);

        backgroundPanel.add(dialoguePanel, BorderLayout.SOUTH);
    }

    private void displayCurrentScene() {
        StoryNode currentScene = controller.getCurrentScene();

        if (currentScene == null) {
            characterLabel.setText("Error");
            dialogueArea.setText("Unable to load this scene.");
            choicesPanel.removeAll();
            nextButton.setVisible(false);
            return;
        }

        backgroundPanel.setBackgroundImage(
            currentScene.getBackgroundPath()
        );

        choicesPanel.removeAll();

        // Display the protagonist's selected response without changing scenes.
        if (controller.hasPendingChoiceResponse()) {
            characterLabel.setText(controller.getPlayerName());
            dialogueArea.setText(controller.getPendingChoiceDialogue());
            dialogueArea.setCaretPosition(0);

            nextButton.setText("Next");
            nextButton.setVisible(true);
            nextButton.setEnabled(true);

        } else {
            String characterName = currentScene.getCharacterName();

            if (characterName == null || characterName.isEmpty()) {
                characterName = "Narrator";
            } else if (characterName.equals("Protagonist")) {
                characterName = controller.getPlayerName();
            }

            characterLabel.setText(characterName);
            dialogueArea.setText(currentScene.getDialogue());
            dialogueArea.setCaretPosition(0);

            if (!currentScene.getChoices().isEmpty()) {
                for (int i = 0; i < currentScene.getChoices().size(); i++) {
                    final int choiceIndex = i;
                    Choice choice = currentScene.getChoices().get(i);

                    JButton choiceButton = new JButton(
                        choice.getChoiceText()
                    );
                    choiceButton.setFont(
                        new Font("SansSerif", Font.PLAIN, 15)
                    );
                    choiceButton.setAlignmentX(Component.LEFT_ALIGNMENT);

                    choiceButton.addActionListener(e -> {
                        StoryNode selectedScene = controller.getCurrentScene();
                        boolean isGenderSelection =
                            selectedScene != null
                            && selectedScene.getSceneId().equals("S01_SELECT");

                        if (controller.selectChoice(choiceIndex)) {
                            if (isGenderSelection) {
                                askForPlayerName();
                            }
                            displayCurrentScene();
                        }
                    });

                    choicesPanel.add(choiceButton);
                    choicesPanel.add(Box.createVerticalStrut(8));
                }

                nextButton.setVisible(false);

            } else {
                String nextSceneId = currentScene.getNextSceneId();
                boolean hasNextScene =
                    nextSceneId != null && !nextSceneId.isEmpty();

                nextButton.setVisible(true);
                nextButton.setEnabled(hasNextScene);
                nextButton.setText(hasNextScene ? "Next" : "The End");
            }
        }

        choicesPanel.revalidate();
        choicesPanel.repaint();
        backgroundPanel.repaint();
    }

    private void askForPlayerName() {
        String enteredName = JOptionPane.showInputDialog(
            this,
            "What would you like your character to be called?",
            "Choose Your Name",
            JOptionPane.QUESTION_MESSAGE
        );

        // Canceling or submitting a blank name keeps the default display name.
        controller.setPlayerName(enteredName);
    }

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

            GradientPaint gradient = new GradientPaint(
                0, 0,
                new Color(67, 91, 64),
                0, getHeight(),
                new Color(20, 35, 29)
            );

            g2.setPaint(gradient);
            g2.fillRect(0, 0, getWidth(), getHeight());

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
