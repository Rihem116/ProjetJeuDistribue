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

    // Partagé entre le main et les méthodes de nettoyage
    private static int playersCount = 0;

    public static void main(String[] args) {
        System.out.println("  SERVEUR TIC-TAC-TOE 5x5 (3 Joueurs)    ");

        GameState game = new GameState();

        try (ServerSocket serverSocket = new ServerSocket(Protocol.PORT)) {
            System.out.println("Serveur en écoute sur le port " + Protocol.PORT);

            while (true) {
                // On accepte la connexion d'abord pour éviter le freeze et le CPU spike
                Socket socket = serverSocket.accept();

                if (playersCount < 3) {
                    System.out.println("En attente de joueurs...");
                    System.out.println("Nouvelle connexion : " + socket.getInetAddress());

                    // Création du Thread pour ce joueur
                    ClientHandler handler = new ClientHandler(socket, playersCount, game);
                    clients.add(handler);
                    new Thread(handler).start();

                    playersCount++;
                    System.out.println("Joueur " + (playersCount-1) + " ajouté. Total: " + playersCount + "/3");

                    // Si on vient d'atteindre 3 joueurs, on lance la partie
                    if (playersCount == 3) {
                        System.out.println("Partie complète ! Envoi du signal de départ...");
                        broadcast(Protocol.MSG_START);
                        broadcast(Protocol.MSG_TURN + " 0");
                    }
                } else {
                    // Serveur plein : On rejette proprement la connexion
                    try {
                        java.io.PrintWriter out = new java.io.PrintWriter(socket.getOutputStream(), true);
                        out.println(Protocol.MSG_ERROR + " Serveur plein !");
                        socket.close();
                        System.out.println("Connexion refusée : Serveur plein.");
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Utilisé par ClientHandler pour savoir si on peut commencer à jouer
    public static synchronized int getPlayersCount() {
        return playersCount;
    }

    public static synchronized void handleDisconnect(ClientHandler handler) {
        clients.remove(handler);
        playersCount--; // Libère une place

        // On informe les joueurs restants que la partie est interrompue
        broadcast(Protocol.MSG_QUIT + " Le joueur " + handler.getPlayerId() + " a quitté la partie.");
        System.out.println("Nettoyage effectué pour le joueur " + handler.getPlayerId());
    }

    // Envoie un message à TOUS les joueurs connectés
    public static synchronized void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }
}