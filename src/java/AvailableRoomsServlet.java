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

@WebServlet("/available-rooms")
public class AvailableRoomsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        String checkInDate = request.getParameter("check_in");
        String checkOutDate = request.getParameter("check_out");

        // Validation simple
        if (checkInDate == null || checkOutDate == null || checkInDate.isEmpty() || checkOutDate.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"Check-in and check-out dates are required.\"}");
            return;
        }

        // Requête SQL complexe pour trouver les chambres disponibles
        // 1. Sélectionne les chambres + types
        // 2. Filtre par statut 'available'
        // 3. Exclut les chambres (NOT IN) qui ont une réservation (pending ou confirmed)
        //    dont les dates se chevauchent avec la plage demandée.
        String sql = 
            "SELECT r.room_id, r.room_number, rt.type_name, rt.price_per_night, rt.capacity " +
            "FROM rooms r " +
            "JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
            "WHERE r.status = 'available' " +
            "AND r.room_id NOT IN (" +
            "    SELECT res.room_id " +
            "    FROM reservations res " +
            "    WHERE res.status IN ('confirmed', 'pending') " +
            "    AND (? < res.check_out_date AND ? > res.check_in_date)" +
            ")";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, checkInDate);
            stmt.setString(2, checkOutDate);
            
            ResultSet rs = stmt.executeQuery();
            StringBuilder json = new StringBuilder("[");
            boolean first = true;
            
            while (rs.next()) {
                if (!first) json.append(",");
                first = false;
                
                json.append("{");
                json.append("\"id\":").append(rs.getInt("room_id")).append(",");
                json.append("\"number\":\"").append(jsonEscape(rs.getString("room_number"))).append("\",");
                json.append("\"type\":\"").append(jsonEscape(rs.getString("type_name"))).append("\",");
                json.append("\"price\":").append(rs.getDouble("price_per_night")).append(",");
                json.append("\"capacity\":").append(rs.getInt("capacity"));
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
