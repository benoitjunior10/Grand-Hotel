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

@WebServlet("/admin-dashboard")
public class AdminDashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

	HttpSession session = request.getSession(false);
        // On vérifie si la session existe ET si le type d'utilisateur est 'Admin'
        if (session == null || session.getAttribute("userType") == null || !"Admin".equalsIgnoreCase((String) session.getAttribute("userType"))) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // Code 401
            out.print("{\"error\":\"Unauthorized access. Admin login required.\"}");
            return;
        }
        
        // Formatteur de date
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        // Chaînes pour les différentes parties du JSON
        String statsJson = "{}";
        String occupancyJson = "{}";
        String upcomingJson = "[]";

        try (Connection conn = Database.getConnection()) {
            
            // Requête pour les Statistiques (Stats) ---
            String statsSql = "SELECT " +
                "(SELECT COUNT(*) FROM reservations WHERE check_in_date = CURDATE() AND status != 'Cancelled') AS todayCheckIns, " +
                "(SELECT COUNT(*) FROM reservations WHERE check_out_date = CURDATE() AND status != 'Cancelled') AS todayCheckOuts, " +
                "(SELECT COUNT(*) FROM reservations WHERE DATE(created_at) = CURDATE()) AS newBookings, " +
                "(SELECT COUNT(*) FROM rooms WHERE status = 'maintenance') AS roomsToClean"; // 'maintenance' utilisé pour 'Rooms to Clean'
            
            try (PreparedStatement stmt = conn.prepareStatement(statsSql); ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    statsJson = String.format("{\"todayCheckIns\":%d, \"todayCheckOuts\":%d, \"newBookings\":%d, \"roomsToClean\":%d}",
                        rs.getInt("todayCheckIns"),
                        rs.getInt("todayCheckOuts"),
                        rs.getInt("newBookings"),
                        rs.getInt("roomsToClean")
                    );
                }
            }

            // Requête pour l'Occupation (Occupancy) ---
            String occupancySql = "SELECT COUNT(*) AS totalRooms, " +
                                  "SUM(CASE WHEN status = 'occupied' THEN 1 ELSE 0 END) AS occupiedRooms " +
                                  "FROM rooms";
            
            try (PreparedStatement stmt = conn.prepareStatement(occupancySql); ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int totalRooms = rs.getInt("totalRooms");
                    int occupiedRooms = rs.getInt("occupiedRooms");
                    int percentage = (totalRooms > 0) ? (int) Math.round(((double) occupiedRooms / totalRooms) * 100) : 0;
                    
                    occupancyJson = String.format("{\"percentage\":%d, \"occupied\":%d, \"total\":%d}",
                        percentage,
                        occupiedRooms,
                        totalRooms
                    );
                }
            }

            // Requête pour les Réservations à Venir (Upcoming) ---
            // Similaire à AllReservationServlet, mais filtré pour l'avenir
            String upcomingSql = "SELECT CONCAT(u.first_name, ' ', u.last_name) AS guest_name, " +
                                 "r.check_in_date, r.check_out_date, rt.type_name, r.status " +
                                 "FROM reservations r " +
                                 "JOIN users u ON r.user_id = u.user_id " +
                                 "JOIN rooms rm ON r.room_id = rm.room_id " +
                                 "JOIN room_types rt ON rm.room_type_id = rt.room_type_id " +
                                 "WHERE r.check_in_date >= CURDATE() AND r.status != 'Cancelled' " +
                                 "ORDER BY r.check_in_date ASC";
            
            try (PreparedStatement stmt = conn.prepareStatement(upcomingSql); ResultSet rs = stmt.executeQuery()) {
                StringBuilder json = new StringBuilder("[");
                boolean first = true;
                while (rs.next()) {
                    if (!first) json.append(",");
                    first = false;
                    
                    json.append("{");
                    json.append("\"guestName\":\"").append(jsonEscape(rs.getString("guest_name"))).append("\",");
                    json.append("\"checkin\":\"").append(sdf.format(rs.getDate("check_in_date"))).append("\",");
                    json.append("\"checkout\":\"").append(sdf.format(rs.getDate("check_out_date"))).append("\",");
                    json.append("\"room\":\"").append(jsonEscape(rs.getString("type_name"))).append("\",");
                    json.append("\"status\":\"").append(jsonEscape(rs.getString("status"))).append("\"");
                    json.append("}");
                }
                json.append("]");
                upcomingJson = json.toString();
            }
            
            // Combiner tous les résultats ---
            out.print("{");
            out.print("\"stats\":" + statsJson + ",");
            out.print("\"occupancy\":" + occupancyJson + ",");
            out.print("\"upcoming\":" + upcomingJson);
            out.print("}");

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
