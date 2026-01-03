package common;

public interface Protocol {
    // Configuration réseau
    int PORT = 12345;

    // Messages du Serveur vers le Client
    String MSG_WELCOME = "WELCOME";// Suivi de l'ID du joueur (0, 1 ou 2)
    String MSG_START = "START";   // Informe tout le monde que la salle est pleine et que le jeu commence.
    String MSG_QUIT = "QUIT";   // Informe les joueurs que quelqu'un a quitté la partie et que celle-ci a été interrompue.
    String MSG_BOARD = "BOARD";     // Suivi de la grille (ex: "X,-,-,O...")
    String MSG_TURN = "TURN";       // Suivi de l'ID du joueur dont c'est le tour
    String MSG_WIN = "WINNER";      // Suivi du symbole du gagnant
    String MSG_ERROR = "ERROR";     // Suivi d'un message d'erreur

    // Messages du Client vers le Serveur
    String MSG_PLAY = "MOVE";       // Suivi de l'index de la case (0-24)
}