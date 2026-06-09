package com.bank.web;

import com.bank.engine.LedgerLog;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "LedgerDashboardServlet", urlPatterns = {"/dashboard"})
public class LedgerDashboardServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        List<LedgerLog> logs = new ArrayList<>();
        
        String dbUrl = "jdbc:mysql://localhost:3306/secure_bank";
        String dbUser = "root";
        String dbPass = "mac@2025"; // CHANGE THIS to your actual MySQL Workbench Password!

        String query = "SELECT * FROM audit_ledger ORDER BY timestamp DESC";

        try {
            // Explicit driver initialization for web environment safety
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
                 PreparedStatement ps = conn.prepareStatement(query);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    logs.add(new LedgerLog(
                        rs.getInt("log_id"),
                        rs.getString("transaction_id"),
                        rs.getInt("from_account"),
                        rs.getInt("to_account"),
                        rs.getDouble("amount"),
                        rs.getString("status"),
                        rs.getTimestamp("timestamp").toString()
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Bind the ledger records data array into the HTTP Request Context scope
        request.setAttribute("ledgerLogs", logs);
        
        // Forward execution to our layout JSP presentation layout file
        request.getRequestDispatcher("/dashboard.jsp").forward(request, response);
    }
}