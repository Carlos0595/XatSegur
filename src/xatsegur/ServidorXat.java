package xatsegur;

import java.io.*;
import java.net.*;
import java.security.*;
import java.security.spec.*;
import java.util.*;
import java.util.concurrent.*;

public class ServidorXat {
    private static final int PORT = 8888;
    private ServerSocket serverSocket;
    private ExecutorService threadPool;
    private Map<String, ClientHandler> clients;
    private KeyPair serverKeyPair;
    private Map<String, PublicKey> clientPublicKeys;

    public ServidorXat() {
        this.threadPool = Executors.newCachedThreadPool();
        this.clients = new ConcurrentHashMap<>();
        this.clientPublicKeys = new ConcurrentHashMap<>();
        // Generar parell de claus del servidor (2048 bits)
        this.serverKeyPair = CryptoUtils.randomGenerate(2048);
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(PORT);
            System.out.println("===========================================");
            System.out.println("  SERVIDOR DE XAT SEGUR INICIAT");
            System.out.println("  Port: " + PORT);
            System.out.println("  Esperant clients...");
            System.out.println("===========================================");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler clientHandler = new ClientHandler(clientSocket);
                threadPool.execute(clientHandler);
            }
        } catch (IOException e) {
            System.err.println("Error al servidor: " + e.getMessage());
        }
    }

    private class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String clientId;
        private PublicKey clientPublicKey;

        public ClientHandler(Socket socket) {
            this.socket = socket;
            this.clientId = "Client-" + UUID.randomUUID().toString().substring(0, 6);
        }

        @Override
        public void run() {
            try {
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                // PAS 1: Enviar clau pública del servidor al client
                String serverPublicKeyBase64 = CryptoUtils.bytesToBase64(
                        serverKeyPair.getPublic().getEncoded());
                out.println("SERVER_PUBLIC_KEY:" + serverPublicKeyBase64);
                System.out.println("[INFO] Clau pública enviada a " + clientId);

                // PAS 2: Rebre clau pública del client
                String clientKeyMessage = in.readLine();
                if (clientKeyMessage != null && clientKeyMessage.startsWith("CLIENT_PUBLIC_KEY:")) {
                    String clientKeyBase64 = clientKeyMessage.substring("CLIENT_PUBLIC_KEY:".length());
                    byte[] clientKeyBytes = CryptoUtils.base64ToBytes(clientKeyBase64);
                    clientPublicKey = KeyFactory.getInstance("RSA")
                            .generatePublic(new X509EncodedKeySpec(clientKeyBytes));

                    clients.put(clientId, this);
                    clientPublicKeys.put(clientId, clientPublicKey);

                    System.out.println("[CONNECTAT] " + clientId);
                    broadcast("[SISTEMA] " + clientId + " s'ha connectat", null);
                }

                // PAS 3: Bucle principal - rebre missatges del client
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    // Desxifrar missatge del client amb clau privada del servidor
                    byte[] encryptedBytes = CryptoUtils.base64ToBytes(inputLine);
                    byte[] decryptedBytes = CryptoUtils.decryptData(encryptedBytes,
                            serverKeyPair.getPrivate());
                    String message = new String(decryptedBytes, "UTF-8");

                    System.out.println("[" + clientId + "] " + message);

                    // Reenviar a tots els altres clients
                    broadcast("[" + clientId + "] " + message, clientId);
                }

            } catch (Exception e) {
                System.err.println("[ERROR] Amb " + clientId + ": " + e.getMessage());
            } finally {
                disconnect();
            }
        }

        private void broadcast(String message, String senderId) {
            for (Map.Entry<String, ClientHandler> entry : clients.entrySet()) {
                if (!entry.getKey().equals(senderId)) {
                    try {
                        // Xifrar missatge per cada destinatari amb la seva clau pública
                        PublicKey recipientKey = clientPublicKeys.get(entry.getKey());
                        byte[] encryptedMessage = CryptoUtils.encryptData(
                                message.getBytes("UTF-8"), recipientKey);
                        String encryptedBase64 = CryptoUtils.bytesToBase64(encryptedMessage);
                        entry.getValue().out.println(encryptedBase64);
                    } catch (Exception e) {
                        System.err.println("[ERROR] Enviant a " + entry.getKey());
                    }
                }
            }
        }

        private void disconnect() {
            try {
                clients.remove(clientId);
                clientPublicKeys.remove(clientId);
                if (socket != null) socket.close();
                System.out.println("[DESCONNECTAT] " + clientId);
                broadcast("[SISTEMA] " + clientId + " s'ha desconnectat", null);
            } catch (IOException e) {
                System.err.println("[ERROR] Al desconnectar " + clientId);
            }
        }
    }

    public static void main(String[] args) {
        ServidorXat servidor = new ServidorXat();
        servidor.start();
    }
}