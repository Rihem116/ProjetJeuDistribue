package server;

public class GameState {
    // Grille 5x5 = 25 cases
    private String[] board;
    private int currentPlayerIndex;
    // Symboles pour 3 joueurs
    private final String[] playerSymbols = {"X", "O", "#"};
    private String winner;
    private boolean isGameOver;
    private int connectedPlayers = 0;

    public GameState() {
        board = new String[25];
        // Initialisation de la grille à vide "-"
        for (int i = 0; i < 25; i++) {
            board[i] = "-";
        }
        currentPlayerIndex = 0; // Le joueur 0 (X) commence
        winner = null;
        isGameOver = false;
    }

    /**
     * SECTION CRITIQUE : Cette méthode est SYNCHRONIZED.
     * Un seul thread (joueur) peut l'exécuter à la fois.
     */
    public synchronized boolean makeMove(int boxIndex, int playerId) {
        // Vérifications de base
        if (isGameOver) return false;
        if (playerId != currentPlayerIndex) return false; // Pas ton tour
        if (boxIndex < 0 || boxIndex >= 25) return false; // Hors limites
        if (!board[boxIndex].equals("-")) return false;   // Case déjà prise

        // Appliquer le coup
        board[boxIndex] = playerSymbols[playerId];
        System.out.println("Joueur " + playerId + " a joué en " + boxIndex);

        // Vérifier la victoire
        checkWinner();

        // Passer au joueur suivant si le jeu continue
        if (!isGameOver) {
            currentPlayerIndex = (currentPlayerIndex + 1) % 3; // Tourne entre 0, 1, 2
        }

        return true;
    }

    // Récupérer l'état actuel de la grille pour l'envoyer au réseau
    public synchronized String getBoardString() {
        return String.join(",", board);
    }

    public synchronized int getCurrentPlayer() {
        return currentPlayerIndex;
    }

    public synchronized String getWinner() {
        return winner;
    }

    public synchronized boolean isGameOver() {
        return isGameOver;
    }

    // Logique de victoire pour une grille 5x5 (Aligner 4 symboles pour gagner)
    private void checkWinner() {
        // Vérification Lignes (Horizontal)
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 2; col++) { // On vérifie les séquences de 4
                int start = row * 5 + col;
                if (checkSequence(start, 1)) return;
            }
        }
        // Vérification Colonnes (Vertical)
        for (int col = 0; col < 5; col++) {
            for (int row = 0; row < 2; row++) {
                int start = row * 5 + col;
                if (checkSequence(start, 5)) return;
            }
        }
        // Diagonales (Simplifié : vérifie juste les grandes diagonales)
        if (checkSequence(0, 6)) return; // Diag Descendante
        if (checkSequence(4, 4)) return; // Diag Montante

        // Match Nul ?
        boolean full = true;
        for(String s : board) if(s.equals("-")) full = false;
        if(full) {
            winner = "DRAW";
            isGameOver = true;
        }
    }

    // Vérifie si 4 cases consécutives contiennent le même symbole (non vide)
    private boolean checkSequence(int start, int step) {
        String s = board[start];
        if (s.equals("-")) return false;

        if (board[start + step].equals(s) &&
                board[start + step * 2].equals(s) &&
                board[start + step * 3].equals(s)) {
            winner = s;
            isGameOver = true;
            return true;
        }
        return false;
    }
}