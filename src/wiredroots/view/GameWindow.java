package wiredroots.view;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.imageio.ImageIO;
import javax.swing.Timer;
import wiredroots.controller.GameController;
import wiredroots.model.Choice;
import wiredroots.model.StoryNode;

public class GameWindow extends JFrame {
    private static final String DEFAULT_BACKGROUND =
            "assets/backgrounds/Sunlit Anime Countryside Village Street.png";
    private static final String TITLE_BACKGROUND =
            "assets/backgrounds/Wired Roots_ Sunset Valley Village.png";

    private final GameController controller;
    private final CardLayout cardLayout;
    private final JPanel rootPanel;

    private BackgroundPanel gameBackground;
    private JLayeredPane gameLayer;
    private JPanel genderChoicesPanel;
    private JLabel speakerLabel;
    private CharacterStage characterStage;
    private JTextArea dialogueArea;
    private JPanel choicesPanel;
    private JPanel choicesHolder;
    private JLabel clickHint;
    private Timer typewriterTimer;
    private String fullDialogueText = "";
    private int visibleCharacterCount;
    private boolean isTyping;
    private boolean revealGenderChoicesAfterTyping;
    private boolean revealStoryChoicesAfterTyping;

    public GameWindow(GameController controller) {
        this.controller = controller;

        setTitle("Wired Roots");
        setSize(1280, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout = new CardLayout();
        rootPanel = new JPanel(cardLayout);

        createGameScreen();
        rootPanel.add(createTitleScreen(), "TITLE");
        rootPanel.add(gameLayer, "GAME");

        setContentPane(rootPanel);
        installAdvanceControls();
        cardLayout.show(rootPanel, "TITLE");
    }

    private JPanel createTitleScreen() {
        BackgroundPanel titlePanel = new BackgroundPanel();
        titlePanel.setBackgroundImage(TITLE_BACKGROUND);
        titlePanel.setLayout(new BorderLayout());

        JPanel shade = new JPanel();
        shade.setOpaque(false);
        shade.setBackground(new Color(9, 20, 15, 95));
        shade.setLayout(new BoxLayout(shade, BoxLayout.Y_AXIS));
        shade.setBorder(BorderFactory.createEmptyBorder(90, 30, 70, 30));

        JButton startButton = createMenuButton("START GAME");
        startButton.addActionListener(e -> {
            cardLayout.show(rootPanel, "GAME");
            displayCurrentScene();
            gameBackground.requestFocusInWindow();
        });

        JButton exitButton = createMenuButton("EXIT");
        exitButton.addActionListener(e -> dispose());

        shade.add(Box.createVerticalGlue());
        // This spacer shifts the menu group approximately 90 px below center.
        shade.add(Box.createVerticalStrut(180));
        shade.add(startButton);
        shade.add(Box.createVerticalStrut(18));
        shade.add(exitButton);
        shade.add(Box.createVerticalGlue());

        titlePanel.add(shade, BorderLayout.CENTER);
        return titlePanel;
    }

    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);

        // Keep the title menu as text only: no button fill, border, or focus box.
        button.setFont(new Font("Serif", Font.BOLD, 22));
        button.setForeground(new Color(247, 242, 225));
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setFocusable(true);
        button.setMargin(new Insets(4, 12, 4, 12));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setPreferredSize(new Dimension(280, 42));
        button.setMaximumSize(new Dimension(280, 42));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));

        Color normalColor = new Color(247, 242, 225);
        Color hoverColor = new Color(231, 195, 112);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                button.setForeground(hoverColor);
                button.setFont(new Font("Serif", Font.BOLD, 24));
            }

            @Override
            public void mouseExited(MouseEvent event) {
                button.setForeground(normalColor);
                button.setFont(new Font("Serif", Font.BOLD, 22));
            }
        });

        return button;
    }

    private void createGameScreen() {
        // The layered pane lets character sprites extend behind the dialogue box.
        gameLayer = new JLayeredPane();
        gameLayer.setPreferredSize(new Dimension(1280, 720));
        gameLayer.setLayout(null);

        gameBackground = new BackgroundPanel();
        gameBackground.setBounds(0, 0, 1280, 720);
        gameLayer.add(gameBackground, Integer.valueOf(0));

        characterStage = new CharacterStage();
        characterStage.setBounds(0, 0, 1280, 720);
        gameLayer.add(characterStage, Integer.valueOf(100));

        JPanel dialoguePanel = new JPanel(new BorderLayout(0, 10)) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setColor(new Color(12, 22, 18, 238));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                g2.dispose();
                super.paintComponent(graphics);
            }
        };
        dialoguePanel.setOpaque(false);
        dialoguePanel.setBorder(BorderFactory.createEmptyBorder(15, 24, 12, 24));
        dialoguePanel.setBounds(0, 485, 1280, 235);

        speakerLabel = new JLabel("Narrator");
        speakerLabel.setFont(new Font("Serif", Font.BOLD, 25));
        speakerLabel.setForeground(new Color(225, 205, 143));
        dialoguePanel.add(speakerLabel, BorderLayout.NORTH);

        dialogueArea = new JTextArea();
        dialogueArea.setFont(new Font("SansSerif", Font.PLAIN, 19));
        dialogueArea.setForeground(new Color(245, 244, 233));
        dialogueArea.setBackground(new Color(0, 0, 0, 0));
        dialogueArea.setLineWrap(true);
        dialogueArea.setWrapStyleWord(true);
        dialogueArea.setEditable(false);
        dialogueArea.setFocusable(false);
        dialogueArea.setOpaque(false);
        dialogueArea.setBorder(BorderFactory.createEmptyBorder(5, 2, 5, 8));
        dialoguePanel.add(dialogueArea, BorderLayout.CENTER);

        clickHint = new JLabel("CLICK ANYWHERE  •  SPACE / ENTER TO CONTINUE");
        clickHint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        clickHint.setForeground(new Color(190, 197, 179));
        dialoguePanel.add(clickHint, BorderLayout.SOUTH);
        gameLayer.add(dialoguePanel, Integer.valueOf(200));

        // Ordinary story choices sit above the dialogue box, on the right.
        choicesPanel = new JPanel();
        choicesPanel.setOpaque(false);
        choicesPanel.setLayout(new BoxLayout(choicesPanel, BoxLayout.Y_AXIS));
        choicesPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        choicesHolder = new JPanel(new BorderLayout());
        choicesHolder.setOpaque(false);
        choicesHolder.setBounds(850, 265, 405, 210);
        choicesPanel.setLayout(new BoxLayout(choicesPanel, BoxLayout.Y_AXIS));
        choicesPanel.add(Box.createVerticalGlue());
        choicesHolder.add(choicesPanel, BorderLayout.CENTER);
        gameLayer.add(choicesHolder, Integer.valueOf(300));

        // The protagonist selection uses two illustrated cards centered above the dialogue box.
        genderChoicesPanel = new JPanel(new java.awt.FlowLayout(
                java.awt.FlowLayout.CENTER, 34, 0));
        genderChoicesPanel.setOpaque(false);
        genderChoicesPanel.setBounds(0, 220, 1280, 245);
        gameLayer.add(genderChoicesPanel, Integer.valueOf(300));

        addAdvanceListener(gameLayer);
        addAdvanceListener(gameBackground);
        addAdvanceListener(characterStage);
        addAdvanceListener(dialoguePanel);
        addAdvanceListener(speakerLabel);
        addAdvanceListener(dialogueArea);
        addAdvanceListener(clickHint);

        gameLayer.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent event) {
                int width = gameLayer.getWidth();
                int height = gameLayer.getHeight();
                gameBackground.setBounds(0, 0, width, height);
                characterStage.setBounds(0, 0, width, height);
                dialoguePanel.setBounds(0, height - 235, width, 235);
                choicesHolder.setBounds(width - 435, height - 455, 410, 220);
                genderChoicesPanel.setBounds(0, height - 500, width, 245);
            }
        });
    }

    private void addAdvanceListener(JComponent component) {
        component.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                advanceScene();
            }
        });
    }

    private void installAdvanceControls() {
        InputMap inputMap = rootPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        rootPanel.getActionMap().put("advance-dialogue", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                advanceScene();
            }
        });

        inputMap.put(KeyStroke.getKeyStroke("SPACE"), "advance-dialogue");
        inputMap.put(KeyStroke.getKeyStroke("ENTER"), "advance-dialogue");
    }

    private void advanceScene() {
        if (isTyping) {
            finishTypewriter();
            return;
        }

        if (controller.advanceToNextScene()) {
            displayCurrentScene();
        }
    }

    private void startTypewriter(String text, boolean animateSpeaker) {
        stopTypewriter();
        fullDialogueText = text == null ? "" : text;
        visibleCharacterCount = 0;
        isTyping = !fullDialogueText.isEmpty();
        dialogueArea.setText("");

        characterStage.setTalking(animateSpeaker && isTyping);

        if (!isTyping) {
            finishTypewriter();
            return;
        }

        typewriterTimer = new Timer(25, event -> {
            visibleCharacterCount = Math.min(
                    visibleCharacterCount + 2, fullDialogueText.length());
            dialogueArea.setText(fullDialogueText.substring(0, visibleCharacterCount));
            characterStage.advanceTalkingFrame();

            if (visibleCharacterCount >= fullDialogueText.length()) {
                finishTypewriter();
            }
        });
        typewriterTimer.start();
    }

    private void finishTypewriter() {
        if (typewriterTimer != null) {
            typewriterTimer.stop();
            typewriterTimer = null;
        }

        dialogueArea.setText(fullDialogueText);
        dialogueArea.setCaretPosition(0);
        isTyping = false;
        characterStage.setTalking(false);

        if (revealGenderChoicesAfterTyping) {
            genderChoicesPanel.setVisible(true);
        }
        if (revealStoryChoicesAfterTyping) {
            choicesHolder.setVisible(true);
        }

        gameLayer.revalidate();
        gameLayer.repaint();
    }

    private void stopTypewriter() {
        if (typewriterTimer != null) {
            typewriterTimer.stop();
            typewriterTimer = null;
        }
        isTyping = false;
        characterStage.setTalking(false);
    }

    private void displayCurrentScene() {
        stopTypewriter();
        revealGenderChoicesAfterTyping = false;
        revealStoryChoicesAfterTyping = false;

        StoryNode currentScene = controller.getCurrentScene();

        if (currentScene == null) {
            speakerLabel.setText("Error");
            dialogueArea.setText("Unable to load this scene.");
            choicesPanel.removeAll();
            choicesHolder.setVisible(false);
            genderChoicesPanel.setVisible(false);
            characterStage.clearCharacters();
            return;
        }

        gameBackground.setBackgroundImage(currentScene.getBackgroundPath());
        choicesPanel.removeAll();
        choicesPanel.add(Box.createVerticalGlue());
        genderChoicesPanel.removeAll();
        choicesHolder.setVisible(false);
        genderChoicesPanel.setVisible(false);

        String dialogueText;
        boolean animateSpeaker;

        if (controller.hasPendingChoiceResponse()) {
            speakerLabel.setText(controller.getPlayerName());
            dialogueText = controller.getPendingChoiceDialogue();
            animateSpeaker = true;
            characterStage.showCharacters(
                    currentScene.getOnstage(),
                    "Protagonist",
                    currentScene.getExpression());
            clickHint.setText("CLICK ANYWHERE  •  SPACE / ENTER TO CONTINUE");
        } else {
            String characterName = currentScene.getCharacterName();
            if (characterName == null || characterName.trim().isEmpty()) {
                characterName = "Narrator";
            }

            String displayName = characterName;
            if (characterName.startsWith("Protagonist")) {
                displayName = controller.getPlayerName();
                if (characterName.contains("Thought")) {
                    displayName += " (Thought)";
                }
            }
            speakerLabel.setText(displayName);
            dialogueText = currentScene.getDialogue();
            animateSpeaker = !characterName.equals("Narrator");

            if (currentScene.getSceneId().equals("S01_SELECT")) {
                // The gender-selection screen displays only the two portrait cards.
                characterStage.clearCharacters();
            } else {
                characterStage.showCharacters(
                        currentScene.getOnstage(),
                        characterName,
                        currentScene.getExpression());
            }

            if (currentScene.getSceneId().equals("S01_SELECT")) {
                addGenderChoiceButton("Male", "male");
                addGenderChoiceButton("Female", "female");
                revealGenderChoicesAfterTyping = true;
                clickHint.setText("CHOOSE YOUR PROTAGONIST");
            } else if (!currentScene.getChoices().isEmpty()) {
                for (int i = 0; i < currentScene.getChoices().size(); i++) {
                    final int choiceIndex = i;
                    Choice choice = currentScene.getChoices().get(i);

                    JButton choiceButton = new JButton(choice.getChoiceText());
                    choiceButton.setFont(new Font("SansSerif", Font.PLAIN, 14));
                    choiceButton.setForeground(new Color(247, 244, 231));
                    choiceButton.setBackground(new Color(54, 79, 57));
                    choiceButton.setFocusPainted(false);
                    choiceButton.setHorizontalAlignment(SwingConstants.LEFT);
                    choiceButton.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(111, 132, 91)),
                            BorderFactory.createEmptyBorder(9, 12, 9, 12)));
                    choiceButton.setAlignmentX(Component.RIGHT_ALIGNMENT);
                    choiceButton.setPreferredSize(new Dimension(395, 58));
                    choiceButton.setMinimumSize(new Dimension(395, 58));
                    choiceButton.setMaximumSize(new Dimension(395, 58));
                    choiceButton.setCursor(java.awt.Cursor.getPredefinedCursor(
                            java.awt.Cursor.HAND_CURSOR));

                    choiceButton.addActionListener(e -> {
                        if (controller.selectChoice(choiceIndex)) {
                            displayCurrentScene();
                        }
                    });

                    choicesPanel.add(choiceButton);
                    if (i < currentScene.getChoices().size() - 1) {
                        choicesPanel.add(Box.createVerticalStrut(7));
                    }
                }

                revealStoryChoicesAfterTyping = true;
                clickHint.setText("SELECT A RESPONSE");
            } else {
                String nextSceneId = currentScene.getNextSceneId();
                boolean hasNextScene = nextSceneId != null && !nextSceneId.isEmpty();
                clickHint.setText(hasNextScene
                        ? "CLICK ANYWHERE  •  SPACE / ENTER TO CONTINUE"
                        : "THE END");
            }
        }

        startTypewriter(dialogueText, animateSpeaker);
        choicesPanel.revalidate();
        choicesPanel.repaint();
        genderChoicesPanel.revalidate();
        genderChoicesPanel.repaint();
        gameLayer.revalidate();
        gameLayer.repaint();
    }

    private void addGenderChoiceButton(String label, String gender) {
        String folder = "assets/characters/Protagonists/"
                + (gender.equals("female") ? "Female/" : "Male/");
        String prefix = gender.equals("female") ? "female_main_" : "male_main_";
        File spriteFile = new File(folder + prefix + "smug.png");

        // Use a JPanel instead of JButton for the portrait card.
        // JButton's Look-and-Feel UI delegate can paint rollover/pressed
        // icon states independently, which caused the ghost portrait effect.
        JPanel genderCard = new JPanel();
        genderCard.setLayout(new BoxLayout(genderCard, BoxLayout.Y_AXIS));
        genderCard.setOpaque(true);
        genderCard.setBackground(new Color(35, 55, 42, 230));
        genderCard.setPreferredSize(new Dimension(225, 235));
        genderCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(190, 177, 126), 2),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)));
        genderCard.setCursor(java.awt.Cursor.getPredefinedCursor(
                java.awt.Cursor.HAND_CURSOR));

        JLabel portraitLabel = new JLabel();
        portraitLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        portraitLabel.setHorizontalAlignment(SwingConstants.CENTER);

        if (spriteFile.isFile()) {
            ImageIcon original = new ImageIcon(spriteFile.getPath());
            int sourceWidth = original.getIconWidth();
            int sourceHeight = original.getIconHeight();
            int targetHeight = 185;
            int targetWidth = Math.max(1,
                    (int) ((double) sourceWidth / sourceHeight * targetHeight));
            Image scaled = original.getImage().getScaledInstance(
                    targetWidth, targetHeight, Image.SCALE_SMOOTH);
            portraitLabel.setIcon(new ImageIcon(scaled));
        }

        JLabel nameLabel = new JLabel(label);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        nameLabel.setForeground(new Color(247, 244, 231));
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        genderCard.add(Box.createVerticalGlue());
        genderCard.add(portraitLabel);
        genderCard.add(Box.createVerticalStrut(6));
        genderCard.add(nameLabel);
        genderCard.add(Box.createVerticalGlue());

        MouseAdapter selectGender = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                int choiceIndex = gender.equals("male") ? 0 : 1;
                if (controller.selectChoice(choiceIndex)) {
                    askForPlayerName();
                    displayCurrentScene();
                }
            }
        };

        // Mouse events on child labels do not bubble up to their parent panel,
        // so register the same click handler on each visible part of the card.
        genderCard.addMouseListener(selectGender);
        portraitLabel.addMouseListener(selectGender);
        nameLabel.addMouseListener(selectGender);

        genderChoicesPanel.add(genderCard);
    }

    private String getSpritePath(String characterName, String expression) {
        if (characterName == null || characterName.equals("Narrator")) {
            return null;
        }

        String folder;
        String prefix;

        if (characterName.startsWith("Protagonist")) {
            String gender = controller.getPlayerGender();
            folder = "assets/characters/Protagonists/"
                    + (gender.equals("female") ? "Female/" : "Male/");
            prefix = gender.equals("female") ? "female_main_" : "male_main_";

            if (characterName.contains("Thought")) {
                expression = "thinking";
            }
        } else if (characterName.equals("Mika Reyes")) {
            folder = "assets/characters/Mika/";
            prefix = "mika_";
        } else if (characterName.equals("Adrian Cruz")) {
            folder = "assets/characters/Adrian/";
            prefix = "adrian_";
        } else if (characterName.equals("Elias Navarro")) {
            folder = "assets/characters/Elias/";
            prefix = "elias_";
        } else if (characterName.equals("Mayor Roberto Salcedo")) {
            folder = "assets/characters/Mayor Roberto/";
            prefix = "mayor_roberto_";
        } else if (characterName.equals("Records Clerk")) {
            folder = "assets/characters/Records Clerk/";
            prefix = "records_clerk_";
        } else {
            return null;
        }

        if (expression == null || expression.trim().isEmpty()) {
            expression = "neutral";
        }

        // Tired is the visual baseline for Adrian and Mayor Roberto.
        if (expression.equals("neutral")
                && (characterName.equals("Adrian Cruz")
                || characterName.equals("Mayor Roberto Salcedo"))) {
            expression = "tired";
        }

        String requestedPath = folder + prefix + expression + ".png";
        File requestedFile = new File(requestedPath);

        // Fall back to neutral if a requested expression is unavailable.
        if (!requestedFile.isFile()) {
            requestedPath = folder + prefix + "neutral.png";
            if (!new File(requestedPath).isFile()) {
                return null;
            }
        }

        return requestedPath;
    }

    private class CharacterStage extends JPanel {
        private final Map<String, BufferedImage> imageCache = new HashMap<>();
        private final List<StageCharacter> visibleCharacters = new ArrayList<>();
        private boolean talking;
        private int talkingFrame;

        public CharacterStage() {
            setOpaque(false);
        }

        public void clearCharacters() {
            visibleCharacters.clear();
            talking = false;
            repaint();
        }

        public void setTalking(boolean talking) {
            this.talking = talking;
            if (!talking) {
                talkingFrame = 0;
            }
            repaint();
        }

        public void advanceTalkingFrame() {
            talkingFrame = (talkingFrame + 1) % 4;
            repaint();
        }

        public void showCharacters(List<String> onstage,
                String speakerName, String speakerExpression) {
            visibleCharacters.clear();

            List<String> cast = new ArrayList<>();
            if (onstage != null) {
                cast.addAll(onstage);
            }

            // Older story files may not have onstage metadata.
            if (cast.isEmpty() && speakerName != null
                    && !speakerName.equals("Narrator")) {
                cast.add(speakerName);
            }

            for (String characterName : cast) {
                String expression = "neutral";
                if (sameCharacter(characterName, speakerName)) {
                    expression = speakerExpression;
                }

                String path = getSpritePath(characterName, expression);
                if (path == null) {
                    continue;
                }

                BufferedImage image = loadImage(path);
                if (image != null) {
                    boolean isSpeaker = sameCharacter(characterName, speakerName);
                    BufferedImage talkingImage = null;

                    if (isSpeaker) {
                        int expressionSeparator = path.lastIndexOf('_');
                        if (expressionSeparator >= 0) {
                            String talkingPath = path.substring(0, path.length() - 4)
                                    + "_talk.png";
                            talkingImage = loadImage(talkingPath);
                        }
                    }

                    visibleCharacters.add(new StageCharacter(
                            image, talkingImage, isSpeaker));
                }
            }

            repaint();
        }

        private boolean sameCharacter(String first, String second) {
            if (first == null || second == null) {
                return false;
            }
            return normalizeCharacterName(first)
                    .equals(normalizeCharacterName(second));
        }

        private String normalizeCharacterName(String name) {
            if (name.startsWith("Protagonist")) {
                return "Protagonist";
            }
            return name;
        }

        private BufferedImage loadImage(String path) {
            if (imageCache.containsKey(path)) {
                return imageCache.get(path);
            }

            try {
                BufferedImage image = javax.imageio.ImageIO.read(new File(path));
                if (image != null) {
                    imageCache.put(path, image);
                }
                return image;
            } catch (java.io.IOException exception) {
                System.err.println("Unable to load character sprite: " + path);
                return null;
            }
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);

            if (visibleCharacters.isEmpty()) {
                return;
            }

            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            int characterCount = visibleCharacters.size();
            for (int i = 0; i < characterCount; i++) {
                StageCharacter character = visibleCharacters.get(i);
                BufferedImage image = character.image;
                if (talking && character.isSpeaker
                        && character.talkingImage != null
                        && (talkingFrame == 1 || talkingFrame == 3)) {
                    image = character.talkingImage;
                }

                int originalWidth = image.getWidth();
                int originalHeight = image.getHeight();

                // Keep the sprite large but leave room for another character.
                double maximumWidth = characterCount == 1
                        ? 540.0
                        : Math.max(180.0, getWidth() / (characterCount + 0.6));
                // The dialogue panel covers the lower portion of the sprite.
                // Increase the rendered height so the character remains visible
                // from head through torso above the dialogue panel.
                double scale = Math.min(
                        650.0 / originalHeight,
                        maximumWidth / originalWidth);

                int drawWidth = Math.max(1, (int) (originalWidth * scale));
                int drawHeight = Math.max(1, (int) (originalHeight * scale));

                int centerX = (int) ((i + 1.0) * getWidth()
                        / (characterCount + 1.0));
                int x = centerX - drawWidth / 2;
                int talkingOffset = 0;
                if (talking && character.isSpeaker) {
                    if (talkingFrame == 1) {
                        talkingOffset = -1;
                    } else if (talkingFrame == 3) {
                        talkingOffset = 1;
                    }
                }
                int y = getHeight() - drawHeight + talkingOffset;

                // The source sprites face left; flip the left-side character
                // so both participants face toward the center of the scene.
                if (characterCount > 1 && i < characterCount / 2) {
                    g2.drawImage(image,
                            x + drawWidth, y,
                            -drawWidth, drawHeight, this);
                } else {
                    g2.drawImage(image, x, y, drawWidth, drawHeight, this);
                }
            }

            g2.dispose();
        }
    }

    private class StageCharacter {
        private BufferedImage image;
        private BufferedImage talkingImage;
        private boolean isSpeaker;

        public StageCharacter(BufferedImage image,
                BufferedImage talkingImage, boolean isSpeaker) {
            this.image = image;
            this.talkingImage = talkingImage;
            this.isSpeaker = isSpeaker;
        }
    }

    private void askForPlayerName() {
        String enteredName = javax.swing.JOptionPane.showInputDialog(
                this,
                "What would you like your character to be called?",
                "Choose Your Name",
                javax.swing.JOptionPane.QUESTION_MESSAGE
        );
        if (enteredName == null) {
            controller.cancelChoiceSelection();
            displayCurrentScene();
            return;
        }

        controller.setPlayerName(enteredName);
    }

    private class BackgroundPanel extends JPanel {
        private BufferedImage backgroundImage;

        public BackgroundPanel() {
            setOpaque(true);
            setBackground(new Color(35, 45, 38));
        }

        public void setBackgroundImage(String path) {
            File imageFile = findAssetFile(path);
            if (imageFile == null) {
                imageFile = findAssetFile(DEFAULT_BACKGROUND);
            }

            try {
                if (imageFile != null) {
                    backgroundImage = ImageIO.read(imageFile);
                    if (backgroundImage != null) {
                        System.out.println("Loaded background image: "
                                + imageFile.getAbsolutePath());
                    }
                } else {
                    backgroundImage = null;
                }
            } catch (java.io.IOException exception) {
                backgroundImage = null;
                System.err.println("Could not read background image: "
                        + imageFile.getAbsolutePath());
                exception.printStackTrace();
            }

            if (backgroundImage == null) {
                System.err.println("BACKGROUND IMAGE NOT LOADED: " + path);
                System.err.println("Working directory: "
                        + new File("").getAbsolutePath());
                System.err.println("GameWindow class location: "
                        + GameWindow.class.getProtectionDomain()
                                .getCodeSource().getLocation());
            }

            repaint();
        }

        private File findAssetFile(String path) {
            if (path == null || path.trim().isEmpty()) {
                return null;
            }

            File directFile = new File(path);
            if (directFile.isFile()) {
                return directFile.getAbsoluteFile();
            }

            // Search from both the working directory and compiled class
            // directory. This also works when launched through VS Code.
            File workingDirectory = new File("").getAbsoluteFile();
            File found = searchParents(workingDirectory, path);
            if (found != null) {
                return found;
            }

            try {
                File classLocation = new File(
                        GameWindow.class.getProtectionDomain()
                                .getCodeSource().getLocation().toURI());
                if (classLocation.isFile()) {
                    classLocation = classLocation.getParentFile();
                }
                return searchParents(classLocation, path);
            } catch (Exception exception) {
                System.err.println("Could not resolve application location: "
                        + exception.getMessage());
                return null;
            }
        }

        private File searchParents(File directory, String path) {
            for (int depth = 0; directory != null && depth < 8; depth++) {
                File candidate = new File(directory, path);
                if (candidate.isFile()) {
                    return candidate.getAbsoluteFile();
                }
                directory = directory.getParentFile();
            }
            return null;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            if (backgroundImage != null) {
                int imageWidth = backgroundImage.getWidth();
                int imageHeight = backgroundImage.getHeight();

                double scale = Math.max(
                        (double) getWidth() / imageWidth,
                        (double) getHeight() / imageHeight);
                int drawWidth = (int) (imageWidth * scale);
                int drawHeight = (int) (imageHeight * scale);
                int x = (getWidth() - drawWidth) / 2;
                int y = (getHeight() - drawHeight) / 2;
                g2.drawImage(backgroundImage, x, y, drawWidth, drawHeight, this);
            }

            // A subtle overlay keeps the foreground readable.
            g2.setColor(new Color(0, 0, 0, 24));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }
}
