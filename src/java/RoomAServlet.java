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

// Ce servlet gère les opérations sur UNE SEULE chambre
@WebServlet("/room")
public class RoomAServlet extends HttpServlet {

    /*
     * GET : Récupère les informations d'une seule chambre pour le formulaire d'édition.
     */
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

        // Si l'utilisateur n'est NI Admin, NI RH, on bloque l'accès.
        if (!"Admin".equals(userType) && !"Receptionist".equals(role)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"User not authorized for this resource.\"}");
            return;
        }
        
        String id = request.getParameter("id");
        if (id == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().print("{\"error\":\"Missing room ID\"}");
            return;
        }

        String sql = "SELECT room_id, room_number, room_type_id, status " +
                     "FROM rooms WHERE room_id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, Integer.parseInt(id));
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                StringBuilder json = new StringBuilder("{");
                json.append("\"room_id\":").append(rs.getInt("room_id")).append(",");
                json.append("\"room_number\":\"").append(jsonEscape(rs.getString("room_number"))).append("\",");
                json.append("\"room_type_id\":").append(rs.getInt("room_type_id")).append(",");
                json.append("\"status\":\"").append(jsonEscape(rs.getString("status"))).append("\"");
                json.append("}");
                out.print(json.toString());
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().print("{\"error\":\"Room not found\"}");
            }

        } catch (SQLException e) {
            handleSQLException(response, e);
        }
    }

    /*
     * POST : Met à jour les informations d'une chambre (soumission du formulaire d'édition).
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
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

        // Si l'utilisateur n'est pas Admin on bloque l'accès.
        if (!"Admin".equals(userType)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"User not authorized for this resource.\"}");
            return;
        }
        
        // Récupération des données du formulaire
        int id = Integer.parseInt(request.getParameter("id"));
        String roomNumber = request.getParameter("room_number");
        int roomTypeId = Integer.parseInt(request.getParameter("room_type_id"));
        String status = request.getParameter("status");

        String sql = "UPDATE rooms SET room_number = ?, room_type_id = ?, status = ? " +
                     "WHERE room_id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, roomNumber);
            stmt.setInt(2, roomTypeId);
            stmt.setString(3, status);
            stmt.setInt(4, id);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                response.getWriter().print("{\"message\":\"Room updated successfully\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().print("{\"error\":\"Room not found or no changes made\"}");
            }

        } catch (SQLException e) {
            handleSQLException(response, e);
        }
    }

    /**
     * PUT : Gère la mise à jour rapide du statut depuis la page de liste.
     */
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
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

        // Si l'utilisateur n'est NI Admin, NI RH, on bloque l'accès.
        if (!"Admin".equals(userType) && !"Receptionist".equals(role)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"User not authorized for this resource.\"}");
            return;
        }
        
        int id = Integer.parseInt(request.getParameter("id"));
        String status = request.getParameter("status");

        if (status == null || status.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().print("{\"error\":\"Missing status\"}");
            return;
        }

        String sql = "UPDATE rooms SET status = ? WHERE room_id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, id);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                response.getWriter().print("{\"message\":\"Status updated successfully\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().print("{\"error\":\"Room not found\"}");
            }
        } catch (SQLException e) {
            handleSQLException(response, e);
        }
    }

    /**
     * DELETE : Supprime une chambre.
     */
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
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

        // Si l'utilisateur n'est pas Admin on bloque l'accès.
        if (!"Admin".equals(userType)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"User not authorized for this resource.\"}");
            return;
        }
        
        int id = Integer.parseInt(request.getParameter("id"));
        
        String checkStatusSql = "SELECT status FROM rooms WHERE room_id = ?";
        String deleteSql = "DELETE FROM rooms WHERE room_id = ?";

        try (Connection conn = Database.getConnection()) {
            // Étape 1 : Vérifier le statut
            String status = "";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkStatusSql)) {
                checkStmt.setInt(1, id);
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next()) {
                    status = rs.getString("status");
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    response.getWriter().print("{\"message\":\"Room not found\"}");
                    return;
                }
            }

            // Étape 2 : Appliquer la logique de suppression (ne pas supprimer si "Occupied")
            if ("occupied".equalsIgnoreCase(status)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN); // 403 Forbidden
                response.getWriter().print("{\"message\":\"Cannot delete an occupied room\"}");
            } else {
                try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                    deleteStmt.setInt(1, id);
                    deleteStmt.executeUpdate();
                    response.getWriter().print("{\"message\":\"Room deleted successfully\"}");
                }
            }

        } catch (SQLException e) {
            handleSQLException(response, e);
        }
    }
    
    // --- Méthodes utilitaires ---
    
    private void handleSQLException(HttpServletResponse response, SQLException e) throws IOException {
        e.printStackTrace();
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        response.getWriter().print("{\"error\":\"Database error: " + e.getMessage() + "\"}");
    }

    private String jsonEscape(String str) {
        if (str == null) return "";
        return str.replace("\"", "\\\"");
    }
}
