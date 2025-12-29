package server;

import common.Protocol;
import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private Socket socket;
    private int playerId;
    private GameState game;
    private PrintWriter out;
    private BufferedReader in;

    public ClientHandler(Socket socket, int playerId, GameState game) {
        this.socket = socket;
        this.playerId = playerId;
        this.game = game;
    }

    @Override
    public void run() {
        try {
            // Configuration des flux
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // 1. Envoyer le message de bienvenue (Protocole)
            sendMessage(Protocol.MSG_WELCOME + " " + playerId);

            // 2. Envoyer l'état initial
            GameServer.broadcast(Protocol.MSG_BOARD + " " + game.getBoardString());
            GameServer.broadcast(Protocol.MSG_TURN + " " + game.getCurrentPlayer());

            // 3. Boucle d'écoute des messages du client
            String request;
            while ((request = in.readLine()) != null) {
                System.out.println("[Joueur " + playerId + "] a envoyé : " + request);

                if (request.startsWith(Protocol.MSG_PLAY)) {
                    try {
                        // Le message est "MOVE 12" -> On extrait 12
                        String[] parts = request.split(" ");
                        int cellIndex = Integer.parseInt(parts[1]);

                        // Tentative de jouer (Thread-Safe grâce au synchronized dans GameState)
                        boolean moved = game.makeMove(cellIndex, playerId);

                        if (moved) {
                            // Si le coup est valide, on informe TOUT LE MONDE
                            GameServer.broadcast(Protocol.MSG_BOARD + " " + game.getBoardString());

                            if (game.isGameOver()) {
                                GameServer.broadcast(Protocol.MSG_WIN + " " + game.getWinner());
                            } else {
                                GameServer.broadcast(Protocol.MSG_TURN + " " + game.getCurrentPlayer());
                            }
                        } else {
                            // Si le coup est invalide
                            sendMessage(Protocol.MSG_ERROR + " Coup invalide ou pas votre tour !");
                        }
                    } catch (NumberFormatException e) {
                        sendMessage(Protocol.MSG_ERROR + " Format incorrect");
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Joueur " + playerId + " déconnecté abruptement.");
        } finally {
            try { socket.close(); } catch (IOException e) {}
        }
    }

    // Méthode helper pour envoyer un message à ce client spécifique
    public void sendMessage(String msg) {
        out.println(msg);
    }
}