package xatsegur;

import java.io.*;
import java.net.*;
import java.security.*;
import java.security.spec.*;

public class ClientXat {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private KeyPair clientKeyPair;
    private PublicKey serverPublicKey;

    public ClientXat() {
        // Generar parell de claus del client (2048 bits)
        clientKeyPair = CryptoUtils.randomGenerate(2048);
    }

    public void connectar() {
        try {
            System.out.println("[INFO] Connectant al servidor...");
            socket = new Socket("localhost", 8888);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // PAS 1: Rebre clau pública del servidor
            String serverKeyMessage = in.readLine();
            if (serverKeyMessage != null && serverKeyMessage.startsWith("SERVER_PUBLIC_KEY:")) {
                String serverKeyBase64 = serverKeyMessage.substring("SERVER_PUBLIC_KEY:".length());
                byte[] serverKeyBytes = CryptoUtils.base64ToBytes(serverKeyBase64);
                serverPublicKey = KeyFactory.getInstance("RSA")
                        .generatePublic(new X509EncodedKeySpec(serverKeyBytes));
                System.out.println("[INFO] Clau pública del servidor rebuda correctament");
            }

            // PAS 2: Enviar clau pública del client al servidor
            String clientPublicKeyBase64 = CryptoUtils.bytesToBase64(
                    clientKeyPair.getPublic().getEncoded());
            out.println("CLIENT_PUBLIC_KEY:" + clientPublicKeyBase64);
            System.out.println("[INFO] Clau pública enviada al servidor");

            System.out.println("===========================================");
            System.out.println("  CONNECTAT AL XAT SEGUR!");
            System.out.println("  Escriu missatges i prem Enter per enviar");
            System.out.println("  Escriu 'sortir' per desconnectar-te");
            System.out.println("===========================================");

            // Thread per rebre missatges
            Thread receptor = new Thread(() -> rebreMissatges());
            receptor.setDaemon(true);
            receptor.start();

            // Bucle per enviar missatges (llegir del teclat)
            BufferedReader teclat = new BufferedReader(new InputStreamReader(System.in));
            String missatge;
            while ((missatge = teclat.readLine()) != null) {
                if (missatge.equalsIgnoreCase("sortir")) {
                    System.out.println("[INFO] Desconnectant...");
                    break;
                }
                enviarMissatge(missatge);
            }

        } catch (Exception e) {
            System.err.println("[ERROR] Connexió: " + e.getMessage());
            System.err.println("Assegura't que el servidor està iniciat primer!");
        } finally {
            tancar();
        }
    }

    private void enviarMissatge(String missatge) {
        try {
            // Xifrar missatge amb clau pública del servidor
            byte[] encryptedMessage = CryptoUtils.encryptData(
                    missatge.getBytes("UTF-8"), serverPublicKey);
            String encryptedBase64 = CryptoUtils.bytesToBase64(encryptedMessage);
            out.println(encryptedBase64);
        } catch (Exception e) {
            System.err.println("[ERROR] Enviant missatge: " + e.getMessage());
        }
    }

    private void rebreMissatges() {
        try {
            String encryptedMessage;
            while ((encryptedMessage = in.readLine()) != null) {
                // Desxifrar missatge amb clau privada del client
                byte[] encryptedBytes = CryptoUtils.base64ToBytes(encryptedMessage);
                byte[] decryptedBytes = CryptoUtils.decryptData(encryptedBytes,
                        clientKeyPair.getPrivate());
                String message = new String(decryptedBytes, "UTF-8");
                System.out.println(message);
            }
        } catch (IOException e) {
            System.out.println("[INFO] Desconnectat del servidor");
        }
    }

    private void tancar() {
        try {
            if (socket != null) socket.close();
        } catch (IOException e) {
            System.err.println("[ERROR] Al tancar: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        ClientXat client = new ClientXat();
        client.connectar();
    }
}