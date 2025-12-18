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

@WebServlet("/client-payments")
public class ClientPaymentsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        // Get session and user ID
        HttpSession session = request.getSession(false);
        
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"User not authenticated.\"}");
            return;
        }
        
        int userId = (Integer) session.getAttribute("userId");

        // SQL query for pending, upcoming reservations
        // We also get price_per_night and calculate the number of nights
        String sql = 
            "SELECT res.reservation_id, res.status, res.check_in_date, res.check_out_date, " +
            "r.room_number, rt.type_name, rt.price_per_night, " +
            "DATEDIFF(res.check_out_date, res.check_in_date) AS num_nights " +
            "FROM reservations res " +
            "JOIN rooms r ON res.room_id = r.room_id " +
            "JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
            "WHERE res.user_id = ? " +
            "AND res.status = 'Pending' " +
            "AND res.check_in_date >= CURDATE() " + // Not yet passed
            "ORDER BY res.check_in_date ASC"; // Show soonest first

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            
            ResultSet rs = stmt.executeQuery();
            StringBuilder json = new StringBuilder("[");
            boolean first = true;
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

            while (rs.next()) {
                if (!first) json.append(",");
                first = false;
                
                // Calculate total price
                double pricePerNight = rs.getDouble("price_per_night");
                int numNights = rs.getInt("num_nights");
                double totalPrice = pricePerNight * numNights;
                
                json.append("{");
                json.append("\"id\":").append(rs.getInt("reservation_id")).append(",");
                json.append("\"roomName\":\"").append(jsonEscape(rs.getString("type_name"))).append("\",");
                json.append("\"roomNumber\":\"").append(jsonEscape(rs.getString("room_number"))).append("\",");
                json.append("\"checkIn\":\"").append(sdf.format(rs.getDate("check_in_date"))).append("\",");
                json.append("\"checkOut\":\"").append(sdf.format(rs.getDate("check_out_date"))).append("\",");
                json.append("\"status\":\"").append(jsonEscape(rs.getString("status"))).append("\",");
                json.append("\"totalPrice\":").append(totalPrice);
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
