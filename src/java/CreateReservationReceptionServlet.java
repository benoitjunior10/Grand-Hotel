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

@WebServlet("/create-reservation-reception")
public class CreateReservationReceptionServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("employeeId") == null || !"Receptionist".equals(session.getAttribute("role"))) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"Receptionist not authenticated.\"}");
            return;
        }
        
        try {
            int userId = Integer.parseInt(request.getParameter("clientId"));
            int roomId = Integer.parseInt(request.getParameter("roomId"));
            String checkIn = request.getParameter("checkIn");
            String checkOut = request.getParameter("checkOut");

            if (checkIn == null || checkOut == null || checkIn.isEmpty() || checkOut.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"error\":\"Invalid dates provided.\"}");
                return;
            }

            String conflictSql = "SELECT COUNT(*) FROM reservations " +
                                 "WHERE room_id = ? AND status IN ('confirmed', 'pending') " +
                                 "AND (? < check_out_date AND ? > check_in_date)";
            
            String insertSql = "INSERT INTO reservations (user_id, room_id, check_in_date, check_out_date, status, created_at) " +
                               "VALUES (?, ?, ?, ?, 'pending', NOW())";

            try (Connection conn = Database.getConnection()) {
                conn.setAutoCommit(false); 
                
                boolean isConflict = false;
                try (PreparedStatement conflictStmt = conn.prepareStatement(conflictSql)) {
                    conflictStmt.setInt(1, roomId);
                    conflictStmt.setString(2, checkIn);
                    conflictStmt.setString(3, checkOut);
                    
                    ResultSet rs = conflictStmt.executeQuery();
                    if (rs.next() && rs.getInt(1) > 0) {
                        isConflict = true;
                    }
                }

                if (isConflict) {
                    conn.rollback();
                    response.setStatus(HttpServletResponse.SC_CONFLICT); // 409 Conflict
                    out.print("{\"error\":\"Sorry, this room was just booked by someone else. Please try again.\"}");
                    return;
                }
                
                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setInt(1, userId); // Utilise l'ID client fourni
                    insertStmt.setInt(2, roomId);
                    insertStmt.setString(3, checkIn);
                    insertStmt.setString(4, checkOut);
                    
                    int rowsAffected = insertStmt.executeUpdate();
                    
                    if (rowsAffected > 0) {
                        conn.commit();
                        response.setStatus(HttpServletResponse.SC_CREATED); // 201
                        out.print("{\"success\":true, \"message\":\"Reservation created and is pending confirmation.\"}");
                    } else {
                        conn.rollback();
                        throw new SQLException("Insert failed, no rows affected.");
                    }
                }
                
            } catch (SQLException e) {
                e.printStackTrace();
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print("{\"error\":\"Database error: " + e.getMessage() + "\"}");
            }

        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"Invalid room ID or client ID format.\"}");
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"An unexpected error occurred: " + e.getMessage() + "\"}");
        }
    }
}
