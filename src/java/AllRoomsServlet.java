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

@WebServlet("/rooms")
public class AllRoomsServlet extends HttpServlet {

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
        // Obtenir le paramètre de recherche
        String searchTerm = request.getParameter("search");

        // Requête SQL de base avec jointure
        StringBuilder sql = new StringBuilder(
            "SELECT r.room_id, r.room_number, r.status, rt.type_name, rt.price_per_night " +
            "FROM rooms r " +
            "JOIN room_types rt ON r.room_type_id = rt.room_type_id"
        );

        List<Object> params = new ArrayList<>();

        // Si un terme de recherche est fourni, ajouter les conditions
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            sql.append(" WHERE (r.room_number LIKE ? OR rt.type_name LIKE ?)");
            String searchPattern = "%" + searchTerm + "%";
            params.add(searchPattern);
            params.add(searchPattern);
        }

        sql.append(" ORDER BY r.room_number");

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        try (Connection conn = Database.getConnection(); // Assure-toi que ta classe Database.getConnection() existe
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            // Définir les paramètres pour le PreparedStatement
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
                json.append("\"id\":").append(rs.getInt("room_id")).append(",");
                json.append("\"number\":\"").append(jsonEscape(rs.getString("room_number"))).append("\",");
                json.append("\"type\":\"").append(jsonEscape(rs.getString("type_name"))).append("\",");
                json.append("\"price\":").append(rs.getDouble("price_per_night")).append(",");
                json.append("\"status\":\"").append(jsonEscape(rs.getString("status"))).append("\"");
                json.append("}");
            }
            json.append("]");
            
            out.print(json.toString());

        } catch (SQLException e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().print("{\"error\":\"Database error: " + e.getMessage() + "\"}");
        }
    }
    
    // Fonction utilitaire pour échapper les caractères JSON
    private String jsonEscape(String str) {
        if (str == null) return "";
        return str.replace("\"", "\\\"");
    }
}