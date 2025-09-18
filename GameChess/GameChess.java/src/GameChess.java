import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameChess extends JFrame {
    private Board board;
    private JTextArea historyArea;
    private JTextArea scoreArea;
    private boolean whiteTurn = true;
    private int whiteScore = 0;
    private int blackScore = 0;

    public GameChess() {
        setTitle("GameChess");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        board = new Board();
        add(board, BorderLayout.CENTER);

        JPanel sidePanel = new JPanel();
        sidePanel.setLayout(new BorderLayout());

        historyArea = new JTextArea();
        historyArea.setEditable(false);
        sidePanel.add(new JScrollPane(historyArea), BorderLayout.CENTER);

        scoreArea = new JTextArea();
        scoreArea.setEditable(false);
        scoreArea.setFont(new Font("Monospaced", Font.BOLD, 14));
        sidePanel.add(scoreArea, BorderLayout.SOUTH);

        add(sidePanel, BorderLayout.EAST);

        updateScoreDisplay();
    }

    private void updateScoreDisplay() {
        scoreArea.setText("Pontos Branco: " + whiteScore + "\nPontos Preto: " + blackScore);
    }

    private void logMove(String move, Piece capturedPiece) {
        if (capturedPiece != null) {
            if (whiteTurn) {
                whiteScore += capturedPiece.value;
            } else {
                blackScore += capturedPiece.value;
            }
            updateScoreDisplay();
            historyArea.append(move + " (captura de " + capturedPiece.symbol + ")\n");
        } else {
            historyArea.append(move + "\n");
        }
    }

    class Board extends JPanel {
        private Piece[][] pieces;
        private int selectedX = -1, selectedY = -1;
        private List<Move> validMoves = new ArrayList<>();

        public Board() {
            pieces = new Piece[8][8];
            setupPieces();
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    handleMouseClick(e);
                }
            });
        }

        // Tabuleiro
        private void setupPieces() {
            for (int i = 0; i < 8; i++) {
                for (int j = 0; j < 8; j++) {
                    pieces[i][j] = null;
                }
            }

            // Peões
            for (int i = 0; i < 8; i++) {
                pieces[i][1] = new Piece("♟", false, 1);
                pieces[i][6] = new Piece("♙", true, 1);
            }
            // Torres, Cavalos, Bispos, Damas e Reis
            pieces[0][0] = new Piece("♜", false, 5);
            pieces[7][0] = new Piece("♜", false, 5);
            pieces[0][7] = new Piece("♖", true, 5);
            pieces[7][7] = new Piece("♖", true, 5);
            pieces[1][0] = new Piece("♞", false, 3);
            pieces[6][0] = new Piece("♞", false, 3);
            pieces[1][7] = new Piece("♘", true, 3);
            pieces[6][7] = new Piece("♘", true, 3);
            pieces[2][0] = new Piece("♝", false, 3);
            pieces[5][0] = new Piece("♝", false, 3);
            pieces[2][7] = new Piece("♗", true, 3);
            pieces[5][7] = new Piece("♗", true, 3);
            pieces[3][0] = new Piece("♛", false, 9);
            pieces[3][7] = new Piece("♕", true, 9);
            pieces[4][0] = new Piece("♚", false, 100);
            pieces[4][7] = new Piece("♔", true, 100);
        }

        private void handleMouseClick(MouseEvent e) {
            int size = getWidth() / 8;
            int x = e.getX() / size;
            int y = e.getY() / size;

            if (selectedX == -1) {
                if (pieces[x][y] != null && pieces[x][y].white == whiteTurn) {
                    selectedX = x;
                    selectedY = y;
                    validMoves.clear();
                    for (int i = 0; i < 8; i++) {
                        for (int j = 0; j < 8; j++) {
                            if (isValidMove(selectedX, selectedY, i, j)) {
                                validMoves.add(new Move(selectedX, selectedY, i, j));
                            }
                        }
                    }
                }
            } else {
                boolean moved = false;
                for (Move m : validMoves) {
                    if (m.toX == x && m.toY == y) {
                        Piece capturedPiece = pieces[x][y];
                        pieces[x][y] = pieces[selectedX][selectedY];
                        pieces[selectedX][selectedY] = null;

                        logMove((whiteTurn ? "Branco" : "Preto") + ": " + getChessNotation(selectedX, selectedY) + " -> " + getChessNotation(x, y), capturedPiece);
                        whiteTurn = !whiteTurn;
                        moved = true;
                        break;
                    }
                }
                selectedX = -1;
                selectedY = -1;
                validMoves.clear();

                if (moved && !whiteTurn) {
                    aiMove();
                }
            }
            repaint();
        }

        @Override
        public void paintComponent(Graphics g) {
            super.paintComponent(g);
            int size = getWidth() / 8;
            for (int y = 0; y < 8; y++) {
                for (int x = 0; x < 8; x++) {
                    if ((x + y) % 2 == 0) g.setColor(Color.LIGHT_GRAY);
                    else g.setColor(Color.DARK_GRAY);
                    g.fillRect(x * size, y * size, size, size);

                    if (x == selectedX && y == selectedY) {
                        g.setColor(new Color(153, 204, 255));
                        g.fillRect(x * size, y * size, size, size);
                    }
                    for (Move m : validMoves) {
                        if (m.toX == x && m.toY == y) {
                            g.setColor(new Color(50, 205, 50, 150));
                            g.fillRect(x * size, y * size, size, size);
                        }
                    }

                    if (pieces[x][y] != null) {
                        g.setColor(Color.BLACK);
                        g.setFont(new Font("Serif", Font.PLAIN, (int)(size * 0.8)));

                        FontMetrics fm = g.getFontMetrics();
                        int textWidth = fm.stringWidth(pieces[x][y].symbol);
                        int textHeight = fm.getAscent();

                        int drawX = x * size + (size - textWidth) / 2;
                        int drawY = y * size + (size + textHeight) / 2;

                        g.drawString(pieces[x][y].symbol, drawX, drawY);
                    }
                }
            }
        }

        private void aiMove() {
            List<Move> allMoves = getAllMoves(false);
            if (!allMoves.isEmpty()) {
                Move bestMove = findBestMove(allMoves);
                if (bestMove != null) {
                    Piece capturedPiece = pieces[bestMove.toX][bestMove.toY];
                    pieces[bestMove.toX][bestMove.toY] = pieces[bestMove.fromX][bestMove.fromY];
                    pieces[bestMove.fromX][bestMove.fromY] = null;
                    logMove("IA move: " + getChessNotation(bestMove.fromX, bestMove.fromY) + " -> " + getChessNotation(bestMove.toX, bestMove.toY), capturedPiece);
                    whiteTurn = true;
                    repaint();
                }
            }
        }

        private Move findBestMove(List<Move> moves) {
            Move bestMove = null;
            int highestValue = -1;
            for (Move m : moves) {
                Piece capturedPiece = pieces[m.toX][m.toY];
                if (capturedPiece != null && capturedPiece.value > highestValue) {
                    highestValue = capturedPiece.value;
                    bestMove = m;
                }
            }
            if (bestMove == null && !moves.isEmpty()) {
                return moves.get(new Random().nextInt(moves.size()));
            }
            return bestMove;
        }

        private List<Move> getAllMoves(boolean white) {
            List<Move> moves = new ArrayList<>();
            for (int y = 0; y < 8; y++) {
                for (int x = 0; x < 8; x++) {
                    Piece p = pieces[x][y];
                    if (p != null && p.white == white) {
                        for (int yy = 0; yy < 8; yy++) {
                            for (int xx = 0; xx < 8; xx++) {
                                if (isValidMove(x, y, xx, yy)) {
                                    moves.add(new Move(x, y, xx, yy));
                                }
                            }
                        }
                    }
                }
            }
            return moves;
        }

        // Movimentos
        private boolean isValidMove(int x1, int y1, int x2, int y2) {
            if (x1 == x2 && y1 == y2) return false;
            Piece p = pieces[x1][y1];
            if (p == null || p.white != whiteTurn) return false;
            Piece target = pieces[x2][y2];
            if (target != null && target.white == whiteTurn) return false;

            switch (p.symbol) {
                case "♙": // Peão Branco
                    if (y1 - y2 == 1 && x1 == x2 && target == null) return true;
                    if (y1 == 6 && y1 - y2 == 2 && x1 == x2 && target == null && pieces[x1][y1 - 1] == null) return true;
                    if (y1 - y2 == 1 && Math.abs(x1 - x2) == 1 && target != null) return true;
                    return false;
                case "♟": // Peão Preto
                    if (y2 - y1 == 1 && x1 == x2 && target == null) return true;
                    if (y1 == 1 && y2 - y1 == 2 && x1 == x2 && target == null && pieces[x1][y1 + 1] == null) return true;
                    if (y2 - y1 == 1 && Math.abs(x1 - x2) == 1 && target != null) return true;
                    return false;
                case "♖": case "♜": // Torre
                    if (x1 == x2) {
                        int start = Math.min(y1, y2) + 1;
                        int end = Math.max(y1, y2);
                        for (int i = start; i < end; i++) if (pieces[x1][i] != null) return false;
                        return true;
                    }
                    if (y1 == y2) {
                        int start = Math.min(x1, x2) + 1;
                        int end = Math.max(x1, x2);
                        for (int i = start; i < end; i++) if (pieces[i][y1] != null) return false;
                        return true;
                    }
                    return false;
                case "♘": case "♞": // Cavalo
                    int dx = Math.abs(x1 - x2);
                    int dy = Math.abs(y1 - y2);
                    return (dx == 1 && dy == 2) || (dx == 2 && dy == 1);
                case "♗": case "♝": // Bispo
                    if (Math.abs(x1 - x2) == Math.abs(y1 - y2)) {
                        int xDir = (x2 > x1) ? 1 : -1;
                        int yDir = (y2 > y1) ? 1 : -1;
                        for (int i = 1; i < Math.abs(x1 - x2); i++) {
                            if (pieces[x1 + i * xDir][y1 + i * yDir] != null) return false;
                        }
                        return true;
                    }
                    return false;
                case "♕": case "♛": // Dama
                    return isValidMove(x1, y1, x2, y2, "♖") || isValidMove(x1, y1, x2, y2, "♗");
                case "♔": case "♚": // Rei
                    return Math.abs(x1 - x2) <= 1 && Math.abs(y1 - y2) <= 1;
            }
            return false;
        }

        private boolean isValidMove(int x1, int y1, int x2, int y2, String pieceType) {
            switch (pieceType) {
                case "♖":
                    if (x1 == x2) {
                        int start = Math.min(y1, y2) + 1;
                        int end = Math.max(y1, y2);
                        for (int i = start; i < end; i++) if (pieces[x1][i] != null) return false;
                        return true;
                    }
                    if (y1 == y2) {
                        int start = Math.min(x1, x2) + 1;
                        int end = Math.max(x1, x2);
                        for (int i = start; i < end; i++) if (pieces[i][y1] != null) return false;
                        return true;
                    }
                    return false;
                case "♗":
                    if (Math.abs(x1 - x2) == Math.abs(y1 - y2)) {
                        int xDir = (x2 > x1) ? 1 : -1;
                        int yDir = (y2 > y1) ? 1 : -1;
                        for (int i = 1; i < Math.abs(x1 - x2); i++) {
                            if (pieces[x1 + i * xDir][y1 + i * yDir] != null) return false;
                        }
                        return true;
                    }
                    return false;
            }
            return false;
        }

        private String getChessNotation(int x, int y) {
            char file = (char) ('a' + x);
            int rank = 8 - y;
            return "" + file + rank;
        }
    }

    class Piece {
        String symbol;
        boolean white;
        int value;

        public Piece(String s, boolean w, int v) {
            symbol = s;
            white = w;
            value = v;
        }
    }

    class Move {
        int fromX, fromY, toX, toY;

        public Move(int fx, int fy, int tx, int ty) {
            fromX = fx;
            fromY = fy;
            toX = tx;
            toY = ty;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameChess game = new GameChess();
            game.setVisible(true);
        });
    }
}