package com.bank.network;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BankStressTestClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 8585;
    private static final int TOTAL_REQUESTS = 5;

    public static void main(String[] args) {
        System.out.println("🚀 Initializing High-Concurrency Stress Test...");
        ExecutorService atmNetwork = Executors.newFixedThreadPool(TOTAL_REQUESTS);

        for (int i = 0; i < TOTAL_REQUESTS; i++) {
            atmNetwork.execute(() -> {
                String uniqueTxId = UUID.randomUUID().toString();
                sendTransaction(uniqueTxId, 1001, 1002, 1000.00);
            });
        }

        atmNetwork.execute(() -> {
            String duplicateId = "STATIC-TX-TOKEN-9999";
            System.out.println("⚠️ Sending original transaction [ID: STATIC-TX-TOKEN-9999]");
            sendTransaction(duplicateId, 1001, 1002, 50.00);
            
            System.out.println("🔄 Simulating network retry with same ID [ID: STATIC-TX-TOKEN-9999]");
            sendTransaction(duplicateId, 1001, 1002, 50.00);
        });

        atmNetwork.shutdown();
    }

    private static void sendTransaction(String txId, int from, int to, double amount) {
        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            String payload = String.format("%s,%d,%d,%.2f", txId, from, to, amount);
            long startTime = System.currentTimeMillis();
            out.println(payload);
            
            String response = in.readLine();
            long latency = System.currentTimeMillis() - startTime;

            System.out.println(String.format("📡 [ATM Thread] Server Response: %s | Round-trip Latency: %dms", response, latency));

        } catch (Exception e) {
            System.err.println("❌ Network connection failed to gateway: " + e.getMessage());
        }
    }
}