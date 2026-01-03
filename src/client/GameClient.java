package client;

import common.Protocol;
import java.io.*;
import java.net.Socket;

public class GameClient {
    private PrintWriter out;
    private BufferedReader in;
    private GameView view;

    public GameClient(GameView view) {
        this.view = view;
    }

    public void connect(String host, int port) {
        try {
            Socket socket = new Socket(host, port);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // On lance l'écoute dans un thread séparé pour ne pas bloquer le GUI
            new Thread(this::listen).start();
        } catch (IOException e) {
            view.setStatus("Connexion échouée : Le serveur est peut-être hors ligne.");
        }
    }

    public void sendMove(int index) {
        if (out != null) {
            out.println(Protocol.MSG_PLAY + " " + index);
        }
    }

    private void listen() {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.startsWith(Protocol.MSG_WELCOME)) {
                    view.setPlayerId(Integer.parseInt(line.split(" ")[1]));
                    view.setStatus("Connecté. En attente d'autres joueurs...");

                } else if (line.startsWith(Protocol.MSG_START)) {
                    // Signal que les 3 joueurs sont là !
                    view.setStatus("La partie commence !");
                    // Ici, vous pourriez appeler une méthode view.enableBoard() si vous l'avez créée

                } else if (line.startsWith(Protocol.MSG_BOARD)) {
                    // Mise à jour visuelle des boutons
                    view.updateBoard(line.split(" ")[1]);

                } else if (line.startsWith(Protocol.MSG_TURN)) {
                    view.setStatus("Tour du Joueur " + line.split(" ")[1]);

                } else if (line.startsWith(Protocol.MSG_WIN)) {
                    view.showWinner(line.split(" ")[1]);

                } else if (line.startsWith(Protocol.MSG_ERROR)) {
                    // Affiche les erreurs (ex: "Serveur plein" ou "Pas votre tour")
                    view.setStatus(line.substring(Protocol.MSG_ERROR.length()));

                } else if (line.startsWith(Protocol.MSG_QUIT)) {
                    // Quelqu'un est parti, on informe l'utilisateur
                    String reason = line.substring(Protocol.MSG_QUIT.length());
                    view.handleQuit(reason);
                }
            }
        } catch (IOException e) {
            view.setStatus("Déconnecté du serveur.");
        }
    }
}