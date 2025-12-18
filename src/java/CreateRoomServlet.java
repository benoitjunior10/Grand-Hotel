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
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/create-room")
public class CreateRoomServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String roomNumber = request.getParameter("room_number");
        int roomTypeId = Integer.parseInt(request.getParameter("room_type_id")); 
        String status = request.getParameter("status");

        String sql = "INSERT INTO rooms (room_number, room_type_id, status) VALUES (?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, roomNumber);
            stmt.setInt(2, roomTypeId);
            stmt.setString(3, status);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Succès : Rediriger vers la liste des chambres
                response.sendRedirect("Rooms-admin.jsp");
            } else {
                // Echec
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to create room.");
            }

        } catch (SQLException e) {
            // Gérer les erreurs SQL (par ex. numéro de chambre dupliqué)
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error: " + e.getMessage());
        }
    }
}