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

@WebServlet("/reception-dashboard")
public class ReceptionDashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

	HttpSession session = request.getSession(false);
        // On vérifie si la session existe ET si le rôle est 'Receptionist'
        if (session == null || session.getAttribute("role") == null || !"Receptionist".equalsIgnoreCase((String) session.getAttribute("role"))) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"Unauthorized access. Receptionist login required.\"}");
            return;
        }
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        String statsJson = "{}";
        String occupancyJson = "{}";
        String arrivalsJson = "[]";
        String departuresJson = "[]"; // New data point

        try (Connection conn = Database.getConnection()) {
            
            // Stats Query (Tailored for Reception) ---
            String statsSql = "SELECT " +
                "(SELECT COUNT(*) FROM reservations WHERE check_in_date = CURDATE() AND status != 'Cancelled') AS todayCheckIns, " +
                "(SELECT COUNT(*) FROM reservations WHERE check_out_date = CURDATE() AND status != 'Cancelled') AS todayCheckOuts, " +
                "(SELECT COUNT(*) FROM rooms WHERE status = 'Available') AS roomsAvailable, " + // Different from Admin
                "(SELECT COUNT(*) FROM rooms WHERE status = 'maintenance') AS roomsToClean";
            
            try (PreparedStatement stmt = conn.prepareStatement(statsSql); ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    statsJson = String.format("{\"todayCheckIns\":%d, \"todayCheckOuts\":%d, \"roomsAvailable\":%d, \"roomsToClean\":%d}",
                        rs.getInt("todayCheckIns"),
                        rs.getInt("todayCheckOuts"),
                        rs.getInt("roomsAvailable"),
                        rs.getInt("roomsToClean")
                    );
                }
            }

            // Occupancy Query (Same as Admin) ---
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

            // Today's Arrivals Query ---
            String arrivalsSql = "SELECT CONCAT(u.first_name, ' ', u.last_name) AS guest_name, " +
                                 "r.check_in_date, rt.type_name, r.status " +
                                 "FROM reservations r " +
                                 "JOIN users u ON r.user_id = u.user_id " +
                                 "JOIN rooms rm ON r.room_id = rm.room_id " +
                                 "JOIN room_types rt ON rm.room_type_id = rt.room_type_id " +
                                 "WHERE r.check_in_date = CURDATE() AND r.status != 'Cancelled' " +
                                 "ORDER BY r.status, u.first_name";
            
            arrivalsJson = getReservationData(conn, arrivalsSql, sdf);

            // Today's Departures Query ---
            String departuresSql = "SELECT CONCAT(u.first_name, ' ', u.last_name) AS guest_name, " +
                                   "r.check_out_date, rt.type_name, r.status " +
                                   "FROM reservations r " +
                                   "JOIN users u ON r.user_id = u.user_id " +
                                   "JOIN rooms rm ON r.room_id = rm.room_id " +
                                   "JOIN room_types rt ON rm.room_type_id = rt.room_type_id " +
                                   "WHERE r.check_out_date = CURDATE() AND r.status != 'Cancelled' " +
                                   "ORDER BY r.status, u.first_name";
            
            departuresJson = getReservationData(conn, departuresSql, sdf);
            
            // Combine all JSON parts ---
            out.print("{");
            out.print("\"stats\":" + statsJson + ",");
            out.print("\"occupancy\":" + occupancyJson + ",");
            out.print("\"arrivals\":" + arrivalsJson + ",");
            out.print("\"departures\":" + departuresJson);
            out.print("}");

        } catch (SQLException e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"Database error: " + e.getMessage() + "\"}");
        }
    }

    /**
     * Reusable method to execute reservation queries and return a JSON array string.
     */
    private String getReservationData(Connection conn, String sql, SimpleDateFormat sdf) throws SQLException {
        StringBuilder json = new StringBuilder("[");
        try (PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            boolean first = true;
            while (rs.next()) {
                if (!first) json.append(",");
                first = false;
                
                json.append("{");
                json.append("\"guestName\":\"").append(jsonEscape(rs.getString("guest_name"))).append("\",");
                // Check if check_in_date exists before trying to format
                if (columnExists(rs, "check_in_date")) {
                    json.append("\"checkin\":\"").append(sdf.format(rs.getDate("check_in_date"))).append("\",");
                }
                // Check if check_out_date exists before trying to format
                if (columnExists(rs, "check_out_date")) {
                     json.append("\"checkout\":\"").append(sdf.format(rs.getDate("check_out_date"))).append("\",");
                }
                json.append("\"room\":\"").append(jsonEscape(rs.getString("type_name"))).append("\",");
                json.append("\"status\":\"").append(jsonEscape(rs.getString("status"))).append("\"");
                json.append("}");
            }
        }
        json.append("]");
        return json.toString();
    }
    
    // Helper function to check if a column exists in the ResultSet
    private boolean columnExists(ResultSet rs, String columnName) throws SQLException {
        try {
            rs.findColumn(columnName);
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private String jsonEscape(String str) {
        if (str == null) return "";
        return str.replace("\"", "\\\"");
    }
}
