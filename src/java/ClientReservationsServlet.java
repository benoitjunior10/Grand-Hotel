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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/client-reservations")
public class ClientReservationsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        // Obtenir la session et l'ID de l'utilisateur
        HttpSession session = request.getSession(false);
        
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"User not authenticated.\"}");
            return;
        }
        
        int userId = (Integer) session.getAttribute("userId");
        String searchTerm = request.getParameter("search");

        // Requête SQL pour joindre les réservations, les chambres et les types de chambres
        StringBuilder sql = new StringBuilder(
            "SELECT res.reservation_id, res.status, res.check_in_date, res.check_out_date, " +
            "r.room_number, rt.type_name " +
            "FROM reservations res " +
            "JOIN rooms r ON res.room_id = r.room_id " +
            "JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
            "WHERE res.user_id = ?" // Filtre crucial pour le client connecté
        );

        List<Object> params = new ArrayList<>();
        params.add(userId);

        // Ajouter le filtre de recherche
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            sql.append(" AND (rt.type_name LIKE ? OR r.room_number LIKE ?)");
            String searchPattern = "%" + searchTerm + "%";
            params.add(searchPattern);
            params.add(searchPattern);
        }

        sql.append(" ORDER BY res.check_in_date DESC"); // Afficher les plus récentes en premier

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            
            ResultSet rs = stmt.executeQuery();
            StringBuilder json = new StringBuilder("[");
            boolean first = true;
            
            // Formatteur de date pour correspondre au format JS
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

            while (rs.next()) {
                if (!first) json.append(",");
                first = false;
                
                json.append("{");
                json.append("\"id\":").append(rs.getInt("reservation_id")).append(",");
                json.append("\"roomName\":\"").append(jsonEscape(rs.getString("type_name"))).append("\",");
                json.append("\"roomNumber\":\"").append(jsonEscape(rs.getString("room_number"))).append("\",");
                json.append("\"checkIn\":\"").append(sdf.format(rs.getDate("check_in_date"))).append("\",");
                json.append("\"checkOut\":\"").append(sdf.format(rs.getDate("check_out_date"))).append("\",");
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