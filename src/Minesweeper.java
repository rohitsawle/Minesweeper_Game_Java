import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;


class Minesweeper {

    // --- Inner class for each tile ---
    private static class MineTile extends JButton {
        int r, c;
        public MineTile(int r, int c) {
            this.r = r;
            this.c = c;
            setFocusable(false);
            setMargin(new Insets(0, 0, 0, 0));
            setFont(new Font("Arial Unicode MS", Font.BOLD, 30));
            setHorizontalAlignment(SwingConstants.CENTER);
            setVerticalAlignment(SwingConstants.CENTER);
        }
    }

    // --- Game settings ---
    int tileSize = 70;
    int numRows = 8;
    int numCols = numRows;
    int boardWidth = numCols * tileSize;
    int boardHeight = numRows * tileSize;
    int mineCount = 10;

    // --- UI Components ---
    JFrame frame = new JFrame("Minesweeper");
    JLabel textLabel = new JLabel();
    JPanel textPanel = new JPanel();
    JPanel boardPanel = new JPanel();

    // --- Game data ---
    MineTile[][] board = new MineTile[numRows][numCols];
    ArrayList<MineTile> mineList = new ArrayList<>();
    Random random = new Random();
    int tileClicked = 0;
    boolean gameOver = false;

    // --- Constructor ---
    Minesweeper() {
        setupFrame();
        setupBoard();
        setMines();
    }

    // --- UI Setup ---
    void setupFrame() {
        frame.setSize(boardWidth, boardHeight + 100);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        textLabel.setFont(new Font("Arial", Font.BOLD, 25));
        textLabel.setHorizontalAlignment(JLabel.CENTER);
        textLabel.setOpaque(true);
        textLabel.setText("Minesweeper: " + mineCount + " mines");

        textPanel.setLayout(new BorderLayout());
        textPanel.add(textLabel);
        frame.add(textPanel, BorderLayout.NORTH);

        boardPanel.setLayout(new GridLayout(numRows, numCols));
        frame.add(boardPanel);

        // Restart shortcut
        frame.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyChar() == 'r' || e.getKeyChar() == 'R') {
                    frame.dispose();
                    new Minesweeper();
                }
            }
        });

        frame.setVisible(true);
    }

    // --- Create grid tiles ---
    void setupBoard() {
        for (int r = 0; r < numRows; r++) {
            for (int c = 0; c < numCols; c++) {
                MineTile tile = new MineTile(r, c);
                board[r][c] = tile;

                tile.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        if (gameOver) return;

                        MineTile tile = (MineTile) e.getSource();

                        // Left click
                        if (e.getButton() == MouseEvent.BUTTON1) {
                            if (tile.getText().equals("🚩")) return; // don’t click flagged tiles
                            if (mineList.contains(tile)) {
                                revealMines();
                            } else {
                                checkMine(tile.r, tile.c);
                            }
                        }

                        // Right click (flag/unflag)
                        else if (e.getButton() == MouseEvent.BUTTON3) {
                            if (tile.getText().isEmpty() && tile.isEnabled()) {
                                tile.setText("🚩");
                            } else if (tile.getText().equals("🚩")) {
                                tile.setText("");
                            }
                        }
                    }
                });

                boardPanel.add(tile);
            }
        }
    }

    // --- Random mine placement ---
    void setMines() {
        int mineLeft = mineCount;
        while (mineLeft > 0) {
            int r = random.nextInt(numRows);
            int c = random.nextInt(numCols);
            MineTile tile = board[r][c];
            if (!mineList.contains(tile)) {
                mineList.add(tile);
                mineLeft--;
            }
        }
    }

    // --- Show all mines ---
    void revealMines() {
        for (MineTile tile : mineList) {
            tile.setText("💣");
            tile.setEnabled(false);
        }
        gameOver = true;
        textLabel.setText("Game Over! Press 'R' to restart");
    }

    // --- Check tile recursively ---
    void checkMine(int r, int c) {
        if (r < 0 || r >= numRows || c < 0 || c >= numCols) return;

        MineTile tile = board[r][c];
        if (!tile.isEnabled()) return;

        tile.setEnabled(false);
        tileClicked++;

        int minesFound = countAdjacentMines(r, c);

        if (minesFound > 0) {
            tile.setText(Integer.toString(minesFound));
        } else {
            tile.setText("");
            // recursively open neighbors
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    if (dr != 0 || dc != 0)
                        checkMine(r + dr, c + dc);
                }
            }
        }

        if (tileClicked == numRows * numCols - mineList.size()) {
            gameOver = true;
            textLabel.setText("🎉 Mines Cleared! Press 'R' to play again");
            revealAllSafeTiles();
        }
    }

    // --- Count adjacent mines ---
    int countAdjacentMines(int r, int c) {
        int count = 0;
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                int nr = r + dr, nc = c + dc;
                if (nr >= 0 && nr < numRows && nc >= 0 && nc < numCols) {
                    if (mineList.contains(board[nr][nc])) count++;
                }
            }
        }
        return count;
    }

    // --- Reveal all safe tiles when winning ---
    void revealAllSafeTiles() {
        for (int r = 0; r < numRows; r++) {
            for (int c = 0; c < numCols; c++) {
                MineTile tile = board[r][c];
                if (!mineList.contains(tile)) tile.setEnabled(false);
            }
        }
    }
}
