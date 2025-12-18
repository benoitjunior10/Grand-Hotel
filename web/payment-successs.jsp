<%@page import="com.google.gson.JsonObject"%>
<%@page import="moncash.moncash"%> 
<%@page import="db.Database"%>
<%@page import="java.sql.PreparedStatement"%>
<%@page import="java.sql.Connection"%>
<%@page import="java.sql.ResultSet" %>
<%@page import="java.sql.SQLException" %> 
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        </head>
    <body style="display: block; padding: 40px; text-align: center;">

        <%
            String message = "An error occurred with your payment verification.";
            boolean paymentSuccess = false;

            // Récupérer le transactionId de l'URL (envoyé par MonCash)
            String transactionIdFromUrl = request.getParameter("transactionId"); // 

            // Récupérer les infos stockées en session
            String sessionOrderId = (String) session.getAttribute("pending_payment_orderId"); 
            Integer sessionResId = (Integer) session.getAttribute("pending_payment_resId"); 
            Double sessionAmount = (Double) session.getAttribute("pending_payment_amount"); 
            double amountPaid = (sessionAmount != null) ? sessionAmount : 0.0; 

            Connection conn = null;

            if (transactionIdFromUrl != null && sessionOrderId != null && sessionResId != null) {
                
                try {
                    // VÉRIFICATION SERVEUR-À-SERVEUR (Nouvelle étape)
                    moncash moncashApi = new moncash();
                    JsonObject paymentDetails = moncashApi.RetrieveTransactionPayment(transactionIdFromUrl);

                    // Analyser la réponse de MonCash
                    int moncashStatus = paymentDetails.get("status").getAsInt(); 
                    JsonObject paymentInfo = paymentDetails.get("payment").getAsJsonObject();
                    String moncashMessage = paymentInfo.get("message").getAsString();  
                    String moncashOrderId = paymentInfo.get("reference").getAsString(); //  (L'orderId est la "reference")
                    double moncashAmount = paymentInfo.get("cost").getAsDouble(); 

                    // VÉRIFICATION DE SÉCURITÉ
                    // Le paiement est-il réussi ET correspond-il à la bonne session/montant ?
                    if (moncashStatus == 200 && moncashMessage.equals("successful") && moncashOrderId.equals(sessionOrderId) && moncashAmount == amountPaid) {
                        
                        // Le paiement est confirmé. Procéder à la mise à jour de la base de données.
                        conn = Database.getConnection(); 
                        conn.setAutoCommit(false); 

                        // A. Vérifier si le paiement n'a pas déjà été traité
                        String checkSql = "SELECT reservation_id FROM payments WHERE order_id = ?"; 
                        try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                            checkStmt.setString(1, sessionOrderId); // Utiliser notre orderId
                            if (checkStmt.executeQuery().next()) { 
                                message = "This payment has already been processed and confirmed.";
                                paymentSuccess = true; 
                                conn.commit();
                            } else {
                                // B. Insérer le paiement (Utiliser le transactionId de MonCash)
                                String insertPaymentSql = "INSERT INTO payments (reservation_id, order_id, amount, moncash_transaction_id) VALUES (?, ?, ?, ?)";
                                try (PreparedStatement insertStmt = conn.prepareStatement(insertPaymentSql)) {
                                    insertStmt.setInt(1, sessionResId);
                                    insertStmt.setString(2, sessionOrderId); // Notre Order ID
                                    insertStmt.setDouble(3, amountPaid);
                                    insertStmt.setString(4, transactionIdFromUrl); // L'ID de MonCash
                                    insertStmt.executeUpdate();
                                }

                                // C. Mettre à jour le statut de la réservation
                                String updateResSql = "UPDATE reservations SET status = 'Confirmed' WHERE reservation_id = ?"; // [cite: 15]
                                try (PreparedStatement updateStmt = conn.prepareStatement(updateResSql)) {
                                    updateStmt.setInt(1, sessionResId); 
                                    int rowsAffected = updateStmt.executeUpdate(); 

                                    if (rowsAffected > 0) {
                                        message = "Thank you! Your payment of " + String.format("%.2f", amountPaid) + " is confirmed and your reservation is active."; // [cite: 17]
                                        paymentSuccess = true;
                                    } else {
                                        message = "Payment verified, but failed to update reservation status. Please contact support."; // [cite: 18]
                                    }
                                }
                                conn.commit();
                            }
                        }
                    } else {
                        // Échec de la vérification MonCash
                        message = "Payment verification failed. MonCash reported: " + moncashMessage;
                        paymentSuccess = false;
                    }

                } catch (Exception e) {
                    if (conn != null) {
                        try {
                            conn.rollback(); 
                        } catch (SQLException ex) {
                            ex.printStackTrace(); 
                        }
                    }
                    e.printStackTrace();
                    message = "A critical error occurred: " + e.getMessage(); 
                } finally {
                    if (conn != null) {
                        try {
                            conn.close(); 
                        } catch (SQLException ex) {
                            ex.printStackTrace(); 
                        }
                    }
                    // 5. Nettoyer la session
                    session.removeAttribute("pending_payment_orderId"); 
                    session.removeAttribute("pending_payment_resId"); 
                    session.removeAttribute("pending_payment_amount"); 
                }

            } else {
                // Échec de la vérification (transactionId manquant ou session expirée)
                message = "Payment verification failed. Missing transaction data or session expired."; 
            }
        %>

        <div class="reservations-list" style="max-width: 600px; margin: auto; padding: 40px;">
            <% if (paymentSuccess) { %>
                <span class="material-icons" style="font-size: 60px; color: var(--status-confirmed-text);">check_circle</span>
                <h1 style="color: var(--status-confirmed-text);">Payment Successful!</h1>
            <% } else { %>
                <span class="material-icons" style="font-size: 60px; color: var(--status-cancelled-text);">error</span> <h1 style="color: var(--status-cancelled-text);">Payment Error</h1>
            <% } %>
            
            <p style="font-size: 1.1rem; margin-top: 20px;"><%= message %></p>
            
            <a href="CLIENT.jsp" class="btn btn-secondary" style="margin-top: 30px;">Back to Dashboard</a> 
        </div>
    </body>
</html>