package com.bank.network;

import com.bank.engine.TransactionProcessor;
import java.io.*;
import java.net.*;
import java.sql.*;
import java.util.concurrent.*;

public class BankSocketServer {
    private static final int PORT = 8585;
    private static final ExecutorService threadPool = Executors.newFixedThreadPool(10);
    public static final BlockingQueue<String> auditQueue = new LinkedBlockingQueue<>();

    public static void main(String[] args) throws Exception {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("Secure Transaction Wire online on port " + PORT);

        new Thread(new AuditLogWorker()).start();

        while (true) {
            Socket clientSocket = serverSocket.accept();
            threadPool.execute(() -> handleClient(clientSocket));
        }
    }

    private static void handleClient(Socket socket) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            String dbUrl = "jdbc:mysql://localhost:3306/secure_bank";
            String dbUser = "root";
            String dbPass = "mac@2025"; // CHANGE THIS to your actual MySQL Workbench Password!

            try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass)) {
                String requestLine = in.readLine();
                if (requestLine != null) {
                    String[] tokens = requestLine.split(",");
                    String uuid = tokens[0];
                    int from = Integer.parseInt(tokens[1]);
                    int to = Integer.parseInt(tokens[2]);
                    double amt = Double.parseDouble(tokens[3]);

                    boolean success = TransactionProcessor.transferFunds(conn, uuid, from, to, amt);
                    
                    if (success) {
                        out.println("STATUS_200_OK");
                        // Push clean comma-separated values to the queue: STATUS,FROM,TO,AMOUNT
                        auditQueue.put("SUCCESS," + from + "," + to + "," + amt);
                    } else {
                        out.println("STATUS_400_FAILED");
                        auditQueue.put("FAILED," + from + "," + to + "," + amt);
                    }
                }
            } catch (SQLException dbEx) {
                System.err.println("❌ Database Transaction Error: " + dbEx.getMessage());
                out.println("STATUS_500_DB_ERROR");
            }
        } catch (Exception e) {
            System.err.println("❌ Network Core Stream Error: " + e.getMessage());
        }
    }
}

class AuditLogWorker implements Runnable {
    private final String dbUrl = "jdbc:mysql://localhost:3306/secure_bank";
    private final String dbUser = "root";
    private final String dbPass = "mac@2025"; // CHANGE THIS to your actual MySQL Workbench Password!

    public void run() {
        System.out.println("⚙️ [LEDGER WORKER] Asynchronous Database logging thread active.");
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            while (true) {
                // Wait for clean CSV log entry: e.g., "FAILED,1001,1002,1000.0"
                String logEntry = BankSocketServer.auditQueue.take();
                System.out.println("[ASYNC QUEUE DETECTED]: " + logEntry);

                String[] parts = logEntry.split(",");
                String status = parts[0]; 
                int fromAcc = Integer.parseInt(parts[1]);
                int toAcc = Integer.parseInt(parts[2]);
                double amount = Double.parseDouble(parts[3]);
                String pseudoUuid = java.util.UUID.randomUUID().toString().substring(0, 8);

                String sql = "INSERT INTO audit_ledger (transaction_id, from_account, to_account, amount, status) VALUES (?, ?, ?, ?, ?)";
                
                try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    
                    ps.setString(1, "TX-" + pseudoUuid);
                    ps.setInt(2, fromAcc);
                    ps.setInt(3, toAcc);
                    ps.setDouble(4, amount);
                    ps.setString(5, status);
                    
                    ps.executeUpdate(); 
                    System.out.println("💾 [LEDGER WORKER] Log successfully persisted to MySQL table.");
                } catch (SQLException e) {
                    System.err.println("❌ [LEDGER WORKER ERROR] Failed to persist log row: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.err.println("❌ [LEDGER WORKER CRITICAL] Worker dropped out: " + e.getMessage());
        }
    }
}