// © Donatella Mueller 1DI - Stand 26.05.2026  11:59

import javax.swing.*;
import javax.swing.Timer;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class minesweep {

    static JFrame frame = new JFrame("Minesweeper");

    static JPanel topPanel;
    static JPanel gamePanel;

    static JButton retryButton;
    static JComboBox<String> difficultyBox;
    static JCheckBox leftHandMode;

    static JLabel flagsLabel;

    static Cell[][] board;

    static int rows;
    static int cols;
    static int mines;

    static int flagsLeft;

    static boolean gameOver = false;

    static int CELL_SIZE;
    static int FONT_SIZE;

    static ArrayList<Particle> particles = new ArrayList<>();

    static ParticlePanel particlePanel;

    static class Cell extends JButton {

        int row, col;

        boolean mine = false;
        boolean revealed = false;
        boolean flagged = false;

        int neighbors = 0;

        Cell(int row, int col) {

            this.row = row;
            this.col = col;

            setFocusPainted(false);

            setMargin(new Insets(0, 0, 0, 0));

            setOpaque(true);

            setBorder(
                    BorderFactory.createLineBorder(Color.GRAY));
        }
    }

    static class Particle {

        float x, y;

        float vx, vy;

        float life = 1f;

        int size;

        Particle(
                float x,
                float y,
                float vx,
                float vy,
                int size
        ) {

            this.x = x;
            this.y = y;

            this.vx = vx;
            this.vy = vy;

            this.size = size;
        }

        void update() {

            x += vx;

            y += vy;

            vy += 0.15f;

            life -= 0.03f;
        }
    }

    static class ParticlePanel extends JPanel {

        ParticlePanel() {

            setOpaque(false);

            Timer timer = new Timer(16, e -> {

                Iterator<Particle> it =
                        particles.iterator();

                while (it.hasNext()) {

                    Particle p = it.next();

                    p.update();

                    if (p.life <= 0)
                        it.remove();
                }

                repaint();
            });

            timer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;

            for (Particle p : particles) {

                g2.setComposite(
                        AlphaComposite.getInstance(
                                AlphaComposite.SRC_OVER,
                                p.life
                        )
                );

                g2.setColor(
                        new Color(150, 150, 150));

                g2.fillRect(
                        (int)p.x,
                        (int)p.y,
                        p.size,
                        p.size
                );
            }
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            frame.setDefaultCloseOperation(
                    JFrame.EXIT_ON_CLOSE);

            frame.setLayout(new BorderLayout());

            particlePanel = new ParticlePanel();

            frame.setGlassPane(particlePanel);

            particlePanel.setVisible(true);

            createTopPanel();

            setupKeyBindings();

            startGame("Normal");

            frame.setVisible(true);
        });
    }

    static void setupKeyBindings() {

        InputMap im =
                frame.getRootPane().getInputMap(
                        JComponent.WHEN_IN_FOCUSED_WINDOW);

        ActionMap am =
                frame.getRootPane().getActionMap();

        im.put(KeyStroke.getKeyStroke('R'), "retry");
        im.put(KeyStroke.getKeyStroke('r'), "retry");

        am.put("retry", new AbstractAction() {

            @Override
            public void actionPerformed(
                    java.awt.event.ActionEvent e
            ) {

                startGame(
                        (String) difficultyBox.getSelectedItem());
            }
        });
    }

    static void createTopPanel() {

        topPanel = new JPanel();

        retryButton = new JButton("Retry (R)");

        flagsLabel = new JLabel("Flags: 0");

        String[] difficulties = {
                "Easy",
                "Normal",
                "Hard",
                "Extreme",
                "Insanity",
                "Unbeatable"
        };

        difficultyBox =
                new JComboBox<>(difficulties);

        difficultyBox.setSelectedItem("Normal");

        leftHandMode =
                new JCheckBox("Right Hand Mode");

        // leftHandMode.setSelected(true); // *caso querer q ja esteja escolhido no comeco

        retryButton.addActionListener(e ->
                startGame(
                        (String) difficultyBox.getSelectedItem()));

        difficultyBox.addActionListener(e ->
                startGame(
                        (String) difficultyBox.getSelectedItem()));

        topPanel.add(flagsLabel);

        topPanel.add(retryButton);

        topPanel.add(new JLabel("Difficulty:"));

        topPanel.add(difficultyBox);

        topPanel.add(leftHandMode);

        frame.add(topPanel, BorderLayout.NORTH);
    }

    static void startGame(String difficulty) {

        gameOver = false;

        switch (difficulty) {

            case "Easy" -> {
                rows = 8;
                cols = 8;
                mines = 10;
            }

            case "Normal" -> {
                rows = 12;
                cols = 12;
                mines = 20;
            }

            case "Hard" -> {
                rows = 16;
                cols = 16;
                mines = 40;
            }

            case "Extreme" -> {
                rows = 24;
                cols = 24;
                mines = 99;
            }

            case "Insanity" -> {
                rows = 48;
                cols = 48;
                mines = 450;
            }

            case "Unbeatable" -> {
                rows = 100;
                cols = 100;
                mines = 2500;
            }
        }

        flagsLeft = mines;

        updateFlagsLabel();

        calculateSizes();

        board = new Cell[rows][cols];

        if (gamePanel != null)
            frame.remove(gamePanel);

        gamePanel =
                new JPanel(new GridLayout(rows, cols));

        gamePanel.setBackground(Color.BLACK);

        createBoard();

        placeMines();

        calculateNeighbors();

        frame.add(gamePanel, BorderLayout.CENTER);

        frame.pack();

        frame.setLocationRelativeTo(null);

        frame.revalidate();
        frame.repaint();
    }

    static void createBoard() {

        for (int r = 0; r < rows; r++) {

            for (int c = 0; c < cols; c++) {

                Cell cell = new Cell(r, c);

                cell.setPreferredSize(
                        new Dimension(
                                CELL_SIZE,
                                CELL_SIZE));

                cell.setFont
                        (new Font
                                ("Arial",
                                        Font.BOLD,
                                        FONT_SIZE));

                cell.setBackground(
                        new Color(190, 190, 190));

                board[r][c] = cell;

                cell.addMouseListener(
                        new MouseAdapter() {

                            @Override
                            public void mousePressed(MouseEvent e) {

                                if (gameOver)
                                    return;

                                boolean left =
                                        SwingUtilities
                                                .isLeftMouseButton(e);

                                boolean right =
                                        SwingUtilities
                                                .isRightMouseButton(e);

                                boolean revealClick = left;

                                boolean flagClick = right;

                                if (leftHandMode.isSelected()) {

                                    revealClick = right;

                                    flagClick = left;
                                }

                                if (flagClick)
                                    toggleFlag(cell);

                                else if (revealClick)
                                    reveal(cell);
                            }
                        });

                gamePanel.add(cell);
            }
        }
    }

    static void calculateSizes() {

        Dimension screen =
                Toolkit.getDefaultToolkit()
                        .getScreenSize();

        int max =
                (int)(Math.min(
                        screen.width,
                        screen.height) * 0.75);

        CELL_SIZE =
                (rows >= 40)
                        ? Math.max(
                        10,
                        max / Math.max(rows, cols))
                        : Math.max(
                        25,
                        max / Math.max(rows, cols));

        FONT_SIZE =
                Math.max(14, CELL_SIZE / 2);
    }

    static void placeMines() {

        Random r = new Random();

        int placed = 0;

        while (placed < mines) {

            int x = r.nextInt(rows);

            int y = r.nextInt(cols);

            if (!board[x][y].mine) {

                board[x][y].mine = true;

                placed++;
            }
        }
    }

    static void calculateNeighbors() {

        for (int r = 0; r < rows; r++) {

            for (int c = 0; c < cols; c++) {

                if (board[r][c].mine)
                    continue;

                int count = 0;

                for (int dr = -1; dr <= 1; dr++) {

                    for (int dc = -1; dc <= 1; dc++) {

                        int nr = r + dr;

                        int nc = c + dc;

                        if (isValid(nr, nc)
                                && board[nr][nc].mine)

                            count++;
                    }
                }

                board[r][c].neighbors = count;
            }
        }
    }

    static void spawnParticles(Cell cell) {

        Point p =
                SwingUtilities.convertPoint(
                        cell.getParent(),
                        cell.getLocation(),
                        particlePanel);

        int centerX = p.x + CELL_SIZE / 2;

        int centerY = p.y + CELL_SIZE / 2;

        Random rand = new Random();

        for (int i = 0; i < 16; i++) {

            float angle =
                    (float)(rand.nextFloat()
                            * Math.PI * 2);

            float speed =
                    2f + rand.nextFloat() * 2f;

            float vx =
                    (float)Math.cos(angle) * speed;

            float vy =
                    (float)Math.sin(angle) * speed;

            particles.add(

                    new Particle(
                            centerX,
                            centerY,
                            vx,
                            vy,
                            2 + rand.nextInt(4)
                    )
            );
        }
    }

    static void animateReveal(Cell cell) {

        Color start =
                new Color(190, 190, 190);

        Color end =
                Color.WHITE;

        Timer timer =
                new Timer(4, null);

        final int[] step = {0};

        int totalSteps = 20;

        timer.addActionListener(e -> {

            float t =
                    (float) step[0] / totalSteps;

            int r =
                    (int)(start.getRed()
                            + t *
                            (end.getRed()
                                    - start.getRed()));

            int g =
                    (int)(start.getGreen()
                            + t *
                            (end.getGreen()
                                    - start.getGreen()));

            int b =
                    (int)(start.getBlue()
                            + t *
                            (end.getBlue()
                                    - start.getBlue()));

            cell.setBackground(
                    new Color(r, g, b));

            step[0]++;

            if (step[0] > totalSteps) {

                cell.setBackground(end);

                timer.stop();
            }
        });

        timer.start();
    }

    static void animateFlagIn(Cell cell) {

        Timer timer =
                new Timer(15, null);

        final int[] alpha = {0};

        timer.addActionListener(e -> {

            alpha[0] += 25;

            if (alpha[0] > 255)
                alpha[0] = 255;

            cell.setForeground(
                    new Color(
                            255,
                            255,
                            255,
                            alpha[0]));

            if (alpha[0] >= 255)
                timer.stop();
        });

        timer.start();
    }

    static void animateFlagOut(Cell cell) {

        Timer timer =
                new Timer(15, null);

        final int[] alpha = {255};

        timer.addActionListener(e -> {

            alpha[0] -= 25;

            if (alpha[0] < 0)
                alpha[0] = 0;

            cell.setForeground(
                    new Color(
                            255,
                            255,
                            255,
                            alpha[0]));

            if (alpha[0] <= 0) {

                cell.setText("");

                timer.stop();
            }
        });

        timer.start();
    }

    static void reveal(Cell cell) {

        if (cell.revealed
                || cell.flagged
                || gameOver)

            return;

        cell.revealed = true;

        spawnParticles(cell);

        animateReveal(cell);

        if (cell.mine) {

            cell.setText("X");

            cell.setBackground(Color.RED);

            revealAllMines();

            gameOver = true;

            JOptionPane.showMessageDialog(
                    frame,
                    "Game Over!");

            drawSadFace();

            return;
        }

        if (cell.neighbors > 0) {

            cell.setText(
                    String.valueOf(
                            cell.neighbors));

            setColor(cell);

        } else {

            for (int dr = -1; dr <= 1; dr++) {

                for (int dc = -1; dc <= 1; dc++) {

                    int nr = cell.row + dr;

                    int nc = cell.col + dc;

                    if (isValid(nr, nc))
                        reveal(board[nr][nc]);
                }
            }
        }

        checkWin();
    }

    static void toggleFlag(Cell cell) {

        if (cell.revealed || gameOver)
            return;

        if (!cell.flagged
                && flagsLeft <= 0)

            return;

        cell.flagged = !cell.flagged;

        if (cell.flagged) {

            flagsLeft--;

            cell.setText("M");

            cell.setForeground(Color.WHITE);

            cell.setBackground(Color.BLACK);

            animateFlagIn(cell);

        } else {

            flagsLeft++;

            animateFlagOut(cell);

            cell.setBackground(
                    new Color(190, 190, 190));
        }

        updateFlagsLabel();
    }

    static void checkWin() {

        int opened = 0;

        for (int r = 0; r < rows; r++) {

            for (int c = 0; c < cols; c++) {

                if (board[r][c].revealed)
                    opened++;
            }
        }

        if (opened == rows * cols - mines) {

            gameOver = true;

            showWin();
        }
    }

    static void showWin() {

        JOptionPane.showMessageDialog(
                frame,
                "(\\\\(\\\\\n( -.-)\no_(\")(\")\n\nYOU WON!!!",
                "Victory 🐰",
                JOptionPane.INFORMATION_MESSAGE
        );

        drawSmiley();
    }

    static void drawSmiley() {

        for (int r = 0; r < rows; r++) {

            for (int c = 0; c < cols; c++) {

                board[r][c]
                        .setBackground(Color.YELLOW);

                board[r][c].setText("");
            }
        }

        int eyeRow = rows / 3;

        int l = cols / 3;

        int r = cols * 2 / 3;

        board[eyeRow][l]
                .setBackground(Color.BLACK);

        board[eyeRow][r]
                .setBackground(Color.BLACK);

        int mouth = rows * 2 / 3;

        for (int c = cols / 3;
             c <= cols * 2 / 3;
             c++) {

            if (c == cols / 3
                    || c == cols * 2 / 3)

                board[mouth - 1][c]
                        .setBackground(Color.BLACK);

            else

                board[mouth][c]
                        .setBackground(Color.BLACK);
        }
    }

    static void drawSadFace() {

        for (int r = 0; r < rows; r++) {

            for (int c = 0; c < cols; c++) {

                board[r][c]
                        .setBackground(Color.BLACK);

                board[r][c].setText("");
            }
        }

        int eyeRow = rows / 3;

        int l = cols / 3;

        int r = cols * 2 / 3;

        board[eyeRow][l]
                .setBackground(Color.WHITE);

        board[eyeRow][r]
                .setBackground(Color.WHITE);

        int mouth = rows * 2 / 3;

        for (int c = cols / 3;
             c <= cols * 2 / 3;
             c++) {

            if (c == cols / 3
                    || c == cols * 2 / 3)

                board[mouth + 1][c]
                        .setBackground(Color.WHITE);

            else

                board[mouth][c]
                        .setBackground(Color.WHITE);
        }
    }

    static void revealAllMines() {

        for (int r = 0; r < rows; r++) {

            for (int c = 0; c < cols; c++) {

                if (board[r][c].mine) {

                    board[r][c].setText("X");

                    board[r][c]
                            .setBackground(Color.RED);
                }
            }
        }
    }

    static void updateFlagsLabel() {

        flagsLabel.setText(
                "Mines left: " + flagsLeft);
    }

    static void setColor(Cell cell) {

        switch (cell.neighbors) {

            case 1 ->
                    cell.setForeground(Color.BLUE);

            case 2 ->
                    cell.setForeground(
                            new Color(0, 160, 0));

            case 3 ->
                    cell.setForeground(
                            new Color(180, 140, 0));

            case 4 ->
                    cell.setForeground(Color.ORANGE);

            case 5 ->
                    cell.setForeground(
                            new Color(255, 140, 0));

            case 6 ->
                    cell.setForeground(
                            new Color(128, 0, 128));

            default ->
                    cell.setForeground(Color.BLACK);
        }
    }

    static boolean isValid(int r, int c) {

        return r >= 0
                && r < rows
                && c >= 0
                && c < cols;
    }
}
