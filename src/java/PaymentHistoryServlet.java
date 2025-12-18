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

@WebServlet("/payment-history")
public class PaymentHistoryServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        // Vérifier l'authentification
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"User not authenticated.\"}");
            return;
        }

        try {
            int userId = (Integer) session.getAttribute("userId");

            // Requête SQL pour joindre payments, reservations, rooms, et room_types
            String sql = "SELECT " +
                         "p.amount, " +
                         "p.payment_date, " +
                         "rt.type_name, " +
                         "rm.room_number, " +
                         "res.check_in_date, " +
                         "res.check_out_date " +
                         "FROM payments p " +
                         "JOIN reservations res ON p.reservation_id = res.reservation_id " +
                         "JOIN rooms rm ON res.room_id = rm.room_id " +
                         "JOIN room_types rt ON rm.room_type_id = rt.room_type_id " +
                         "WHERE res.user_id = ? AND p.status = 'Confirmed' " +
                         "ORDER BY p.payment_date DESC";

            try (Connection conn = Database.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setInt(1, userId);
                ResultSet rs = stmt.executeQuery();
                
                StringBuilder json = new StringBuilder("[");
                boolean first = true;
                
                while (rs.next()) {
                    if (!first) {
                        json.append(",");
                    }
                    first = false;
                    
                    json.append("{");
                    json.append("\"amount\":").append(rs.getDouble("amount")).append(",");
                    json.append("\"paymentDate\":\"").append(rs.getTimestamp("payment_date").toString()).append("\",");
                    json.append("\"roomType\":\"").append(jsonEscape(rs.getString("type_name"))).append("\",");
                    json.append("\"roomNumber\":\"").append(jsonEscape(rs.getString("room_number"))).append("\",");
                    json.append("\"checkIn\":\"").append(rs.getDate("check_in_date").toString()).append("\",");
                    json.append("\"checkOut\":\"").append(rs.getDate("check_out_date").toString()).append("\"");
                    json.append("}");
                }
                json.append("]");
                
                out.print(json.toString());
            }

        } catch (SQLException e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"Database error: " + e.getMessage() + "\"}");
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"An unexpected error occurred.\"}");
        }
    }

    private String jsonEscape(String str) {
        if (str == null) return "";
        return str.replace("\"", "\\\"");
    }
}
