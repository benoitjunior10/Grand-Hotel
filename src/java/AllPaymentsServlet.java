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
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/all-payments")
public class AllPaymentsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        // Vérification de la session Admin
        HttpSession session = request.getSession(false);
//        if (session == null || !"Admin".equals(session.getAttribute("userType"))) {
//            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//            out.print("{\"error\":\"User not authenticated or not an admin.\"}");
//            return;
//        }
            if (session == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"User not authenticated.\"}");
            return;
        }
        
        String userType = (String) session.getAttribute("userType");
        String role = (String) session.getAttribute("role");

        // Si l'utilisateur n'est NI Admin, NI Réceptionniste, alors bloquer.
        if (!"Admin".equals(userType) && !"Receptionist".equals(role)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"User not authorized for this resource.\"}");
            return;
        }

        String searchTerm = request.getParameter("search");

        // Requête SQL pour joindre payments, reservations, et users
        StringBuilder sql = new StringBuilder(
            "SELECT p.order_id, p.amount, p.status, p.payment_date, " +
            "CONCAT(u.first_name, ' ', u.last_name) AS guest_name " +
            "FROM payments p " +
            "JOIN reservations res ON p.reservation_id = res.reservation_id " +
            "JOIN users u ON res.user_id = u.user_id"
        );

        List<Object> params = new ArrayList<>();

        // Ajout de la logique de recherche
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            sql.append(" WHERE (p.order_id LIKE ? OR p.status LIKE ? OR CONCAT(u.first_name, ' ', u.last_name) LIKE ?)");
            String searchPattern = "%" + searchTerm + "%";
            params.add(searchPattern);
            params.add(searchPattern);
            params.add(searchPattern);
        }

        sql.append(" ORDER BY p.payment_date DESC");

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            
            ResultSet rs = stmt.executeQuery();
            
            StringBuilder json = new StringBuilder("[");
            boolean first = true;
            
            while (rs.next()) {
                if (!first) {
                    json.append(",");
                }
                first = false;
                
                json.append("{");
                json.append("\"order_id\":\"").append(jsonEscape(rs.getString("order_id"))).append("\",");
                json.append("\"guest_name\":\"").append(jsonEscape(rs.getString("guest_name"))).append("\",");
                json.append("\"payment_date\":\"").append(rs.getTimestamp("payment_date").toString()).append("\",");
                json.append("\"amount\":").append(rs.getDouble("amount")).append(",");
                json.append("\"status\":\"").append(jsonEscape(rs.getString("status"))).append("\"");
                json.append("}");
            }
            json.append("]");
            
            out.print(json.toString());

        } catch (SQLException e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"Database error: " + e.getMessage() + "\"}");
        }
    }
    
    private String jsonEscape(String str) {
        if (str == null) return "";
        return str.replace("\"", "\\\"");
    }
}
