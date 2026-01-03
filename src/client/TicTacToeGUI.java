package client;
import javax.swing.*;
import java.awt.*;
import static javax.swing.WindowConstants.EXIT_ON_CLOSE;

public class TicTacToeGUI extends JFrame implements GameView {
    private JButton[] buttons = new JButton[25];
    private JLabel statusLabel = new JLabel("Connecting...");
    private GameClient client;

    public TicTacToeGUI() {
        setTitle("Tic-Tac-Toe 5x5");
        setSize(500, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // initialistaion du client
        this.client = new GameClient(this);

        JPanel grid = new JPanel(new GridLayout(5, 5));
        for (int i = 0; i < 25; i++) {
            int index = i;
            buttons[i] = new JButton("-");
            buttons[i].addActionListener(e -> client.sendMove(index));
            grid.add(buttons[i]);
            buttons[i].setFont(new Font("Arial", Font.BOLD, 25));
        }

        add(grid, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
        setVisible(true);

        // Connecter au serveur
        client.connect("localhost", 12345);
    }

    @Override
    public void updateBoard(String boardData) {
        SwingUtilities.invokeLater(() -> {
            String[] marks = boardData.split(",");
            for (int i = 0; i < 25; i++) {
                String mark = marks[i];
                buttons[i].setText(mark);

                // Assign colors based on the symbol
                switch (mark) {
                    case "X":
                        buttons[i].setBackground(new Color(255, 150, 150));
                        buttons[i].setForeground(Color.RED);
                        break;
                    case "O":
                        buttons[i].setBackground(new Color(150, 150, 255));
                        buttons[i].setForeground(Color.BLUE);
                        break;
                    case "#":
                        buttons[i].setBackground(new Color(150, 255, 150));
                        buttons[i].setForeground(new Color(150, 255, 150));
                        break;
                    default:
                        buttons[i].setForeground(Color.BLACK);
                        break;
                }

                // Only allow clicking on empty spots
                buttons[i].setEnabled(mark.equals("-"));
            }
        });
    }

    @Override
    public void setStatus(String message) {
        statusLabel.setText(message);
    }

    @Override
    public void showWinner(String winner) {
        JOptionPane.showMessageDialog(this, "Le gagnant est: " + winner);
        this.dispose();
    }

    @Override
    public void setPlayerId(int id) {
        setTitle("Tic-Tac-Toe - Vous étes le joueur " + id);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TicTacToeGUI::new);
    }

    @Override
    public void handleQuit(String reason) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this, "Partie interrompue : " + reason);
            for (JButton b : buttons) b.setEnabled(false);
            statusLabel.setText("Déconnecté.");
        });
        this.dispose();
    }
}