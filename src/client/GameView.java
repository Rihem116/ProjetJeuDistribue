package client;

public interface GameView {
    // Met à jour les textes des boutons (X, O, #)
    void updateBoard(String boardData);

    // Met à jour le message d'état en bas de la fenêtre
    void setStatus(String message);

    // Affiche une boîte de dialogue pour le gagnant
    void showWinner(String winner);

    // Enregistre quel joueur nous sommes (0, 1 ou 2)
    void setPlayerId(int id);

    // Gère le départ d'un joueur ou l'arrêt forcé de la partie
    void handleQuit(String reason);
}
