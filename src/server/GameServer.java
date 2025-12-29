package server;

import common.Protocol;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class GameServer {
    // Liste statique pour pouvoir contacter tous les clients (Broadcast)
    private static List<ClientHandler> clients = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("  SERVEUR TIC-TAC-TOE 5x5 (3 Joueurs)    ");

        GameState game = new GameState();
        int playersCount = 0;

        try (ServerSocket serverSocket = new ServerSocket(Protocol.PORT)) {
            System.out.println("Serveur en écoute sur le port " + Protocol.PORT);

            // Boucle infinie pour accepter les connexions
            while (true) {
                if (playersCount < 3) {
                    System.out.println("En attente de joueurs...");
                    Socket socket = serverSocket.accept(); // Bloquant jusqu'à connexion

                    System.out.println("Nouvelle connexion : " + socket.getInetAddress());

                    // Création du Thread pour ce joueur
                    ClientHandler handler = new ClientHandler(socket, playersCount, game);
                    clients.add(handler);

                    // Lancement du Thread
                    new Thread(handler).start();

                    playersCount++;
                    System.out.println("Joueur " + (playersCount-1) + " ajouté. Total: " + playersCount + "/3");
                } else {
                    // Optionnel : Refuser les connexions supplémentaires
                    // Pour l'instant on laisse tourner
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Envoie un message à TOUS les joueurs connectés
    public static synchronized void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }
}
