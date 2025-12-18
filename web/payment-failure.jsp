<%-- 
    Document   : payment-failure
    Created on : Oct 31, 2025, 11:47:42 AM
    Author     : AQUARIAN
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Payment Failed</title>
        <link rel="stylesheet" href="client.css">
    </head>
    <body style="display: block; padding: 40px; text-align: center;">

        <%
            // Nettoyer la session en cas d'échec
            session.removeAttribute("pending_payment_orderId");
            session.removeAttribute("pending_payment_resId");
            session.removeAttribute("pending_payment_amount");
        %>

        <div class="reservations-list" style="max-width: 600px; margin: auto; padding: 40px;">
            <span class="material-icons" style="font-size: 60px; color: var(--status-cancelled-text);">cancel</span>
            <h1 style="color: var(--status-cancelled-text);">Payment Failed or Cancelled</h1>
            <p style="font-size: 1.1rem; margin-top: 20px;">Your payment could not be processed or was cancelled. Your reservation is still pending.</p>
            <a href="Payments-client.jsp" class="btn btn-secondary" style="margin-top: 30px;">Try Again</a>
            <a href="CLIENT.jsp" class="btn" style="margin-top: 10px; background: #eee;">Back to Dashboard</a>
        </div>

    </body>
</html>
