/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author AQUARIAN
 */
import db.Database;
import com.google.gson.JsonObject;
import java.io.IOException;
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
import moncash.moncash;


@WebServlet("/initiate-payment")
public class PaymentInitiateServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "User not authenticated.");
            return;
        }
        
        String reservationIdStr = request.getParameter("reservation_id");
        if (reservationIdStr == null || reservationIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing reservation ID.");
            return;
        }
        
        try {
            int userId = (Integer) session.getAttribute("userId");
            int reservationId = Integer.parseInt(reservationIdStr);
            double totalPrice = 0;

            // Récupérer le montant total de la BDD
            String sql = "SELECT rt.price_per_night, DATEDIFF(res.check_out_date, res.check_in_date) AS num_nights " +
                         "FROM reservations res " +
                         "JOIN rooms r ON res.room_id = r.room_id " +
                         "JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
                         "WHERE res.reservation_id = ? AND res.user_id = ? AND res.status = 'Pending'";

            try (Connection conn = Database.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setInt(1, reservationId);
                stmt.setInt(2, userId);
                
                ResultSet rs = stmt.executeQuery();
                
                if (rs.next()) {
                    totalPrice = rs.getDouble("price_per_night") * rs.getInt("num_nights");
                } else {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Pending reservation not found for this user.");
                    return;
                }
            } catch (SQLException e) {
                e.printStackTrace();
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error.");
                return;
            }

            // Appeler l'API MonCash
            moncash api = new moncash();
            String orderId = api.IdOrderGen();
            
            // Stocker les données nécessaires pour la vérification au retour
            session.setAttribute("pending_payment_orderId", orderId);
            session.setAttribute("pending_payment_resId", reservationId);
            session.setAttribute("pending_payment_amount", totalPrice); // Stocker le montant
            
            JsonObject paymentResponse = api.CreatePayment(orderId, totalPrice);

            // Rediriger l'utilisateur
            if (paymentResponse.has("payment_token")) {
                // Utiliser la classe JsonObject du même nom de package (ici aucun) que moncash
                JsonObject paymentTokenObj = paymentResponse.getAsJsonObject("payment_token");
                
                if (paymentTokenObj.has("token")) {
                    String paymentToken = paymentTokenObj.get("token").getAsString();
                    String redirectUrl = moncash.GATEWAY_BASE + "/Payment/Redirect?token=" + paymentToken;
                    
                    response.sendRedirect(redirectUrl);
                } else {
                    response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "MonCash token missing in response.");
                }
            } else {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "MonCash payment creation failed.");
            }

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid reservation ID format.");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Payment initiation failed: " + e.getMessage());
        }
    }
}