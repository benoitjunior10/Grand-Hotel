/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author AQUARIAN
 */
import db.Database;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.time.temporal.ChronoUnit;
import java.util.Random;

/*
 * Gère les requêtes pour UNE SEULE réservation.
 * GET /reservation?id=... -> Récupère les détails pour le formulaire d'édition
 * POST /reservation -> Met à jour une réservation (depuis le formulaire)
 * PUT /reservation -> Met à jour le statut (pour l'annulation rapide)
 */
@WebServlet("/reservation")
public class ReservationAServlet extends HttpServlet {

    /*
     * GET: Récupère les détails d'une réservation pour le formulaire d'édition.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        HttpSession session = request.getSession(false);
        
        if (session == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"User not authenticated.\"}");
            return;
        }
        String userType = (String) session.getAttribute("userType");
        String role = (String) session.getAttribute("role");
        if (!"Admin".equals(userType) && !"Receptionist".equals(role)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"User not authorized for this resource.\"}");
            return;
        }
        
        String idStr = request.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Missing reservation ID.");
            return;
        }

        int reservationId;
        try {
            reservationId = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid reservation ID format.");
            return;
        }

        // Requête pour obtenir les détails de la réservation, y compris le nom du client
        String sql = "SELECT r.reservation_id, r.check_in_date, r.check_out_date, r.room_id, r.status, " +
                     "CONCAT(u.first_name, ' ', u.last_name) AS guest_name " +
                     "FROM reservations r " +
                     "JOIN users u ON r.user_id = u.user_id " +
                     "WHERE r.reservation_id = ?";


        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, reservationId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                StringBuilder json = new StringBuilder("{");
                json.append("\"id\":").append(rs.getInt("reservation_id")).append(",");
                json.append("\"guest_name\":\"").append(jsonEscape(rs.getString("guest_name"))).append("\",");
                json.append("\"check_in_date\":\"").append(rs.getDate("check_in_date").toString()).append("\",");
                json.append("\"check_out_date\":\"").append(rs.getDate("check_out_date").toString()).append("\",");
                json.append("\"room_id\":").append(rs.getInt("room_id")).append(",");
                json.append("\"status\":\"").append(jsonEscape(rs.getString("status"))).append("\"");
                json.append("}");
                out.print(json.toString());
            } else {
                sendError(response, HttpServletResponse.SC_NOT_FOUND, "Reservation not found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error: " + e.getMessage());
        }
    }

    /**
     * POST: Met à jour une réservation complète depuis le formulaire d'édition.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        HttpSession session = request.getSession(false);
        
        if (session == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"User not authenticated.\"}");
            return;
        }
        
        String userType = (String) session.getAttribute("userType");
        
        if (!"Admin".equals(userType)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"User not authorized for this resource.\"}");
            return;
        }
        
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            int roomId = Integer.parseInt(request.getParameter("room_id"));
            String checkIn = request.getParameter("check_in_date");
            String checkOut = request.getParameter("check_out_date");
            String status = request.getParameter("status");

            // TODO: Ajouter une validation (ex: date de check-out après check-in, etc.)
            
            String sql = "UPDATE reservations SET room_id = ?, check_in_date = ?, check_out_date = ?, status = ? " +
                         "WHERE reservation_id = ?";

            try (Connection conn = Database.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setInt(1, roomId);
                stmt.setDate(2, java.sql.Date.valueOf(checkIn));
                stmt.setDate(3, java.sql.Date.valueOf(checkOut));
                stmt.setString(4, status);
                stmt.setInt(5, id);
                
                int rowsAffected = stmt.executeUpdate();
                
                if (rowsAffected > 0) {
                    response.setStatus(HttpServletResponse.SC_OK);
                    response.getWriter().print("{\"message\":\"Reservation updated successfully\"}");
                } else {
                    sendError(response, HttpServletResponse.SC_NOT_FOUND, "Reservation not found, no update performed.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error: " + e.getMessage());
        } catch (NumberFormatException e) {
            e.printStackTrace();
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid or missing form data.");
        } catch (NullPointerException e) {
            e.printStackTrace();
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid or missing form data.");
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid or missing form data.");
        }
    }

    /*
     * PUT: Met à jour uniquement le statut (utilisé pour l'annulation rapide).
     */
    @Override  
    protected void doPut(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        HttpSession session = request.getSession(false);
        
        if (session == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"User not authenticated.\"}");
            return;
        }
        
        String userType = (String) session.getAttribute("userType");
        String role = (String) session.getAttribute("role");
        
        if (!"Admin".equals(userType) && !"Receptionist".equals(role)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"User not authorized for this resource.\"}");
            return;
        }
        
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            int id = Integer.parseInt(request.getParameter("id"));
            String status = request.getParameter("status"); // "Confirmed", "Cancelled", etc.

            if (status == null || status.trim().isEmpty()) {
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Missing status parameter.");
                return;
            }

            conn = Database.getConnection();
            conn.setAutoCommit(false); // Démarrer une transaction

            // --- PAIEMENT CASH ---
            if ("Confirmed".equalsIgnoreCase(status)) {
                
                String checkPaymentSql = "SELECT payment_id FROM payments WHERE reservation_id = ?";
                try (PreparedStatement checkStmt = conn.prepareStatement(checkPaymentSql)) {
                    checkStmt.setInt(1, id);
                    ResultSet rsPayment = checkStmt.executeQuery();
                    
                    if (!rsPayment.next()) { 
                        // Récupérer infos pour le calcul (Dates et Prix)
                        String calcSql = "SELECT r.check_in_date, r.check_out_date, rt.price_per_night " +
                                         "FROM reservations r " +
                                         "JOIN rooms rm ON r.room_id = rm.room_id " +
                                         "JOIN room_types rt ON rm.room_type_id = rt.room_type_id " +
                                         "WHERE r.reservation_id = ?";
                        
                        try (PreparedStatement calcStmt = conn.prepareStatement(calcSql)) {
                            calcStmt.setInt(1, id);
                            ResultSet rsCalc = calcStmt.executeQuery();
                            
                            if (rsCalc.next()) {
                                java.sql.Date checkIn = rsCalc.getDate("check_in_date");
                                java.sql.Date checkOut = rsCalc.getDate("check_out_date");
                                double price = rsCalc.getDouble("price_per_night");
                                
                                // Calcul nombre de jours
                                long days = ChronoUnit.DAYS.between(checkIn.toLocalDate(), checkOut.toLocalDate());
                                if (days < 1) days = 1; 
                                
                                double totalAmount = days * price;
                                
                                // Générer des IDs
                                Random rand = new Random();
                                String cashOrderId = "CASH" + System.currentTimeMillis(); 
                                String TransactionId = "MANUAL-" + (rand.nextInt(9000) + 1000);

                                // Insérer le paiement
                                String insertSql = "INSERT INTO payments (reservation_id, order_id, amount, status, moncash_transaction_id, payment_date) " +
                                                   "VALUES (?, ?, ?, 'Confirmed', ?, NOW())";
                                
                                try (PreparedStatement payStmt = conn.prepareStatement(insertSql)) {
                                    payStmt.setInt(1, id);
                                    payStmt.setString(2, cashOrderId);
                                    payStmt.setDouble(3, totalAmount);
                                    payStmt.setString(4, TransactionId);
                                    
                                    payStmt.executeUpdate();
                                }
                            }
                        }
                    }
                }
            }

            // Mettre a jour le statut de la réservation
            String sql = "UPDATE reservations SET status = ? WHERE reservation_id = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, status);
            stmt.setInt(2, id);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                conn.commit(); // Valider la transaction
                response.setStatus(HttpServletResponse.SC_OK);
                response.getWriter().print("{\"message\":\"Status updated and payment recorded (if applicable)\"}");
            } else {
                conn.rollback();
                sendError(response, HttpServletResponse.SC_NOT_FOUND, "Reservation not found.");
            }

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback doit aussi être catché
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error: " + e.getMessage());
        } catch (NumberFormatException | NullPointerException e) {
            e.printStackTrace();
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid or missing parameters.");
        } finally {
            // On met des try-catch individuels pour chaque fermeture
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // Remettre par défaut
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    
    // --- Outils utilitaires ---
    
    private void sendError(HttpServletResponse response, int statusCode, String message) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(statusCode);
        response.getWriter().print("{\"message\":\"" + jsonEscape(message) + "\"}");
    }
    
    private String jsonEscape(String str) {
        if (str == null) return "null";
        return str.replace("\"", "\\\"");
    }
}