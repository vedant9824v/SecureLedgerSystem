<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.bank.engine.LedgerLog" %>
<!DOCTYPE html>
<html>
<head>
    <title>Core Bank System Audit Ledger</title>
    <style>
        body { font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif; background: #f4f6f9; margin: 40px; color: #333; }
        h2 { color: #1e3a8a; border-bottom: 2px solid #e2e8f0; padding-bottom: 10px; }
        table { width: 100%; border-collapse: collapse; margin-top: 20px; background: white; border-radius: 8px; overflow: hidden; box-shadow: 0 4px 6px -1px rgba(0,0,0,0.1); }
        th, td { padding: 12px 15px; text-align: left; border-bottom: 1px solid #e2e8f0; }
        th { background-color: #1e3a8a; color: white; text-transform: uppercase; font-size: 13px; letter-spacing: 0.5px; }
        tr:hover { background-color: #f8fafc; }
        .status-success { color: #15803d; background: #dcfce7; padding: 4px 8px; border-radius: 4px; font-weight: bold; font-size: 12px; }
        .status-failed { color: #b91c1c; background: #fee2e2; padding: 4px 8px; border-radius: 4px; font-weight: bold; font-size: 12px; }
    </style>
</head>
<body>

    <h2>🏛️ Live Core Banking Audit Ledger Console</h2>
    <p>System metrics tracking current high-concurrency database isolation states:</p>

    <table>
        <thead>
            <tr>
                <th>Log ID</th>
                <th>Transaction UUID</th>
                <th>Debit Acc</th>
                <th>Credit Acc</th>
                <th>Amount</th>
                <th>Status Validation</th>
                <th>Execution Timestamp</th>
            </tr>
        </thead>
        <tbody>
            <%
                // Scriptlet component processing logic to pull context attributes
                List<LedgerLog> logs = (List<LedgerLog>) request.getAttribute("ledgerLogs");
                if (logs != null && !logs.isEmpty()) {
                    for (LedgerLog log : logs) {
            %>
            <tr>
                <td><%= log.getLogId() %></td>
                <td style="font-family: monospace; font-size: 12px; color: #64748b;"><%= log.getTransactionId() %></td>
                <td><strong><%= log.getFromAccount() %></strong></td>
                <td><strong><%= log.getToAccount() %></strong></td>
                <td>$<%= String.format("%.2f", log.getAmount()) %></td>
                <td>
                    <span class="<%= "SUCCESS".equals(log.getStatus()) ? "status-success" : "status-failed" %>">
                        <%= log.getStatus() %>
                    </span>
                </td>
                <td style="font-size: 13px; color: #475569;"><%= log.getTimestamp() %></td>
            </tr>
            <% 
                    }
                } else {
            %>
            <tr>
                <td colspan="7" style="text-align: center; color: #94a3b8;">No systemic ledger transaction log records found. Run the Stress Test Client to generate metrics data entries.</td>
            </tr>
            <% } %>
        </tbody>
    </table>

</body>
</html>