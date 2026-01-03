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

            // --- MODIFICATION : On n'envoie l'état initial que si la partie est prête ---
            // Si nous sommes 3, on lance la partie pour tout le monde
            if (GameServer.getPlayersCount() == 3) {
                GameServer.broadcast(Protocol.MSG_START); // Signal de début
                GameServer.broadcast(Protocol.MSG_BOARD + " " + game.getBoardString());
                GameServer.broadcast(Protocol.MSG_TURN + " " + game.getCurrentPlayer());
            } else {
                // Optionnel : Informer le joueur qu'on attend d'autres personnes
                sendMessage(Protocol.MSG_ERROR + " En attente d'autres joueurs...");
            }

            // 3. Boucle d'écoute des messages du client
            String request;
            while ((request = in.readLine()) != null) {
                System.out.println("[Joueur " + playerId + "] a envoyé : " + request);

                if (request.startsWith(Protocol.MSG_PLAY)) {
                    // On ne permet de jouer que si les 3 joueurs sont là
                    if (GameServer.getPlayersCount() < 3) {
                        sendMessage(Protocol.MSG_ERROR + " La partie n'a pas encore commencé !");
                        continue;
                    }

                    try {
                        // Le message est "MOVE 12" -> On extrait 12
                        String[] parts = request.split(" ");
                        int cellIndex = Integer.parseInt(parts[1]);

                        // Tentative de jouer
                        boolean moved = game.makeMove(cellIndex, playerId);

                        if (moved) {
                            GameServer.broadcast(Protocol.MSG_BOARD + " " + game.getBoardString());

                            if (game.isGameOver()) {
                                GameServer.broadcast(Protocol.MSG_WIN + " " + game.getWinner());
                            } else {
                                GameServer.broadcast(Protocol.MSG_TURN + " " + game.getCurrentPlayer());
                            }
                        } else {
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
            // --- MODIFICATION : Gérer le départ du joueur ---
            // On informe les autres et on nettoie la liste des clients
            GameServer.handleDisconnect(this);

            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public int getPlayerId() {return this.playerId;}

    // Méthode helper pour envoyer un message à ce client spécifique
    public void sendMessage(String msg) {
        out.println(msg);
    }
}