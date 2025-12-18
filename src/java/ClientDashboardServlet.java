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
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/client-dashboard")
public class ClientDashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        HttpSession session = request.getSession(false);
        
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"User not authenticated.\"}");
            return;
        }
        
        int userId = (Integer) session.getAttribute("userId");
        
        // Formatteur de date
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        
        // Chaînes pour les deux listes JSON
        String upcomingJson = "[]";
        String pastJson = "[]";

        String baseQuery = "SELECT res.reservation_id, res.status, res.check_in_date, res.check_out_date, " +
                           "r.room_number, rt.type_name " +
                           "FROM reservations res " +
                           "JOIN rooms r ON res.room_id = r.room_id " +
                           "JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
                           "WHERE res.user_id = ? ";

        try (Connection conn = Database.getConnection()) {
            
            // Requête pour les réservations À VENIR (LIMIT 2)
            // Celles qui n'ont pas encore eu lieu et qui ne sont pas annulées
            String upcomingSql = baseQuery + 
                                 "AND res.check_in_date >= CURDATE() " +
                                 "AND res.status != 'Cancelled' " +
                                 "ORDER BY res.check_in_date ASC LIMIT 2";
            
            try (PreparedStatement stmt = conn.prepareStatement(upcomingSql)) {
                stmt.setInt(1, userId);
                ResultSet rs = stmt.executeQuery();
                upcomingJson = buildJsonArray(rs, sdf);
            }

            // Requête pour les réservations PASSÉES (LIMIT 3)
            // Celles qui sont terminées, annulées, ou dont la date de départ est passée
            String pastSql = baseQuery + 
                             "AND (res.check_in_date < CURDATE() OR res.status IN ('Completed', 'Cancelled')) " +
                             "ORDER BY res.check_in_date DESC LIMIT 3";
            
            try (PreparedStatement stmt = conn.prepareStatement(pastSql)) {
                stmt.setInt(1, userId);
                ResultSet rs = stmt.executeQuery();
                pastJson = buildJsonArray(rs, sdf);
            }
            
            // Combiner les résultats ---
            out.print("{");
            out.print("\"upcoming\":" + upcomingJson + ",");
            out.print("\"past\":" + pastJson);
            out.print("}");

        } catch (SQLException e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"Database error: " + e.getMessage() + "\"}");
        }
    }
    
    // Fonction utilitaire pour construire un tableau JSON à partir d'un ResultSet
    private String buildJsonArray(ResultSet rs, SimpleDateFormat sdf) throws SQLException {
        StringBuilder json = new StringBuilder("[");
        boolean first = true;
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
        return json.toString();
    }

    private String jsonEscape(String str) {
        if (str == null) return "";
        return str.replace("\"", "\\\"");
    }
}
