import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class AdventureEscape extends JFrame {

    CardLayout cardLayout = new CardLayout();
    JPanel mainPanel = new JPanel(cardLayout);

    public AdventureEscape() {
        setTitle("Adventure Escape");
        setSize(900, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        mainPanel.add(new MainMenu(), "menu");
        mainPanel.add(new LevelSelect(), "levels");

        add(mainPanel);
        setVisible(true);
    }

    // ================= MAIN MENU =================

    class MainMenu extends JPanel {
        public MainMenu() {
            setLayout(null);
            setBackground(new Color(40, 70, 110));

            JLabel title = new JLabel("ADVENTURE ESCAPE");
            title.setFont(new Font("Arial", Font.BOLD, 40));
            title.setForeground(Color.WHITE);
            title.setBounds(200, 120, 600, 50);
            add(title);

            JButton survival = new JButton("SURVIVAL");
            survival.setBounds(325, 300, 250, 50);
            add(survival);

            JButton exit = new JButton("EXIT");
            exit.setBounds(325, 380, 250, 50);
            add(exit);

            survival.addActionListener(e ->
                    cardLayout.show(mainPanel, "levels"));

            exit.addActionListener(e -> System.exit(0));
        }
    }

    // ================= LEVEL SELECT =================

    class LevelSelect extends JPanel {

        int currentPage = 0;
        JPanel gridPanel;

        final int TOTAL_LEVELS = 100;
        final int LEVELS_PER_PAGE = 20;

        public LevelSelect() {

            setLayout(new BorderLayout());

            gridPanel = new JPanel(new GridLayout(4, 5, 10, 10));
            gridPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            add(gridPanel, BorderLayout.CENTER);

            JPanel bottomPanel = new JPanel();

            JButton prevBtn = new JButton("Previous");
            JButton nextBtn = new JButton("Next");
            JButton backBtn = new JButton("Back");

            bottomPanel.add(prevBtn);
            bottomPanel.add(nextBtn);
            bottomPanel.add(backBtn);

            add(bottomPanel, BorderLayout.SOUTH);

            prevBtn.addActionListener(e -> {
                if (currentPage > 0) {
                    currentPage--;
                    loadLevels();
                }
            });

            nextBtn.addActionListener(e -> {
                if ((currentPage + 1) * LEVELS_PER_PAGE < TOTAL_LEVELS) {
                    currentPage++;
                    loadLevels();
                }
            });

            backBtn.addActionListener(e ->
                    cardLayout.show(mainPanel, "menu"));

            loadLevels();
        }

        private void loadLevels() {
            gridPanel.removeAll();

            int start = currentPage * LEVELS_PER_PAGE + 1;
            int end = Math.min(start + LEVELS_PER_PAGE - 1, TOTAL_LEVELS);

            for (int i = start; i <= end; i++) {
                int level = i;
                JButton btn = new JButton(String.valueOf(level));
                btn.addActionListener(e -> startGame(level));
                gridPanel.add(btn);
            }

            gridPanel.revalidate();
            gridPanel.repaint();
        }
    }

    // ================= GAME START METHOD =================

    private void startGame(int level) {
        GamePanel game = new GamePanel(level);
        mainPanel.add(game, "game");
        cardLayout.show(mainPanel, "game");
        game.requestFocusInWindow();
    }

    // ================= GAME PANEL =================

    class GamePanel extends JPanel implements ActionListener, KeyListener {

        Timer gameTimer;
        Timer countdownTimer;

        Random rand = new Random();

        int playerX = 400;
        int playerY = 300;
        int playerSize = 50;
        int playerHealth = 100;

        boolean up, down, left, right;

        int level;
        int timeLeft = 180; // 3 minutes

        boolean levelCleared = false;
        boolean gameOver = false;

        Image playerImage = new ImageIcon("player.png").getImage();
        Image skeletonImage = new ImageIcon("skelton.png").getImage();

        ArrayList<Rectangle> skeletons = new ArrayList<>();

        public GamePanel(int level) {

            this.level = level;

            setLayout(null);
            setFocusable(true);
            addKeyListener(this);

            spawnSkeletons(3 + level);

            gameTimer = new Timer(16, this);
            gameTimer.start();

            countdownTimer = new Timer(1000, e -> {
                if (!levelCleared && !gameOver) {
                    timeLeft--;
                    if (timeLeft <= 0) {
                        gameOver = true;
                        stopTimers();
                    }
                    repaint();
                }
            });
            countdownTimer.start();

            SwingUtilities.invokeLater(this::requestFocusInWindow);
        }

        private void spawnSkeletons(int count) {
            for (int i = 0; i < count; i++) {
                skeletons.add(new Rectangle(
                        rand.nextInt(800),
                        rand.nextInt(550),
                        50,
                        50
                ));
            }
        }

        private void stopTimers() {
            gameTimer.stop();
            countdownTimer.stop();
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            setBackground(Color.BLACK);

            g.drawImage(playerImage, playerX, playerY, playerSize, playerSize, this);

            for (Rectangle s : skeletons) {
                g.drawImage(skeletonImage, s.x, s.y, s.width, s.height, this);
            }

            g.setColor(Color.WHITE);
            g.drawString("Health: " + playerHealth, 20, 20);
            g.drawString("Time: " + timeLeft, 20, 40);
            g.drawString("Level: " + level, 20, 60);

            if (gameOver) {
                g.setFont(new Font("Arial", Font.BOLD, 40));
                g.drawString("YOU LOST!", 320, 300);
            }

            if (!gameOver && skeletons.isEmpty()) {
                levelCleared = true;
                stopTimers();
                g.setFont(new Font("Arial", Font.BOLD, 40));
                g.drawString("LEVEL CLEARED!", 250, 300);
            }
        }

        public void actionPerformed(ActionEvent e) {

            if (gameOver || levelCleared) return;

            if (up) playerY -= 4;
            if (down) playerY += 4;
            if (left) playerX -= 4;
            if (right) playerX += 4;

            playerX = Math.max(0, Math.min(playerX, 850));
            playerY = Math.max(0, Math.min(playerY, 550));

            Rectangle playerRect = new Rectangle(playerX, playerY, playerSize, playerSize);

            for (int i = 0; i < skeletons.size(); i++) {

                Rectangle s = skeletons.get(i);

                if (s.x < playerX) s.x++;
                if (s.x > playerX) s.x--;
                if (s.y < playerY) s.y++;
                if (s.y > playerY) s.y--;

                if (playerRect.intersects(s)) {
                    playerHealth--;
                    skeletons.remove(i);
                    i--;

                    if (playerHealth <= 0) {
                        gameOver = true;
                        stopTimers();
                    }
                }
            }

            repaint();
        }

        public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_W) up = true;
            if (e.getKeyCode() == KeyEvent.VK_S) down = true;
            if (e.getKeyCode() == KeyEvent.VK_A) left = true;
            if (e.getKeyCode() == KeyEvent.VK_D) right = true;
        }

        public void keyReleased(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_W) up = false;
            if (e.getKeyCode() == KeyEvent.VK_S) down = false;
            if (e.getKeyCode() == KeyEvent.VK_A) left = false;
            if (e.getKeyCode() == KeyEvent.VK_D) right = false;
        }

        public void keyTyped(KeyEvent e) {}
    }

    public static void main(String[] args) {
        new AdventureEscape();
    }
}