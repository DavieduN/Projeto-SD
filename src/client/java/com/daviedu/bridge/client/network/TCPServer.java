package com.daviedu.bridge.client.network;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CopyOnWriteArrayList;

public class TCPServer extends Thread {
    private final int port;
    private ServerSocket serverSocket;
    private boolean running;

    private final CopyOnWriteArrayList<PrintWriter> clients = new CopyOnWriteArrayList<>();

    public TCPServer(int port) {
        this.port = port;
    }

    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(port);
            running = true;
            System.out.println("[Bridge-TCP] Servidor TCP iniciado na porta: " + port);

            while (running) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("[Bridge-TCP] Novo cliente conectado: " + clientSocket.getInetAddress());

                UDPSender.setTarget(clientSocket.getInetAddress(), 8081);

                PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
                clients.add(out);

                new Thread(() -> handleClient(clientSocket, out)).start();
            }
        } catch (Exception e) {
            if (running) System.err.println("[Bridge-TCP] Erro: " + e.getMessage());
        }
    }

    private void handleClient(Socket socket, PrintWriter out) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String line;
            while ((line = in.readLine()) != null) {
                CommandRouter.handle(line);
            }
        } catch (Exception e) {
            System.out.println("[Bridge-TCP] Cliente desconectado.");
        } finally {
            clients.remove(out);
        }
    }

    public void broadcast(String message) {
        for (PrintWriter client : clients) {
            client.println(message);
        }
    }

    public void stopServer() {
        running = false;
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (Exception ignored) {}
    }
}