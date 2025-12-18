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

// Ce servlet gère les opérations sur UN SEUL employé
@WebServlet("/employee")
public class EmployeeAServlet extends HttpServlet {

    /**
     * GET : Récupère les informations d'un seul employé pour le formulaire d'édition.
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
        if (!"Admin".equals(userType) && !"RH".equals(role)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"User not authorized for this resource.\"}");
            return;
        }
        
        String id = request.getParameter("id");
        if (id == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().print("{\"error\":\"Missing employee ID\"}");
            return;
        }

        String sql = "SELECT employee_id, username, role, last_name, first_name, email, phone, status " +
                     "FROM employees WHERE employee_id = ?";
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, Integer.parseInt(id));
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
//                PrintWriter out = response.getWriter();
                StringBuilder json = new StringBuilder("{");
                json.append("\"employee_id\":").append(rs.getInt("employee_id")).append(",");
                json.append("\"username\":\"").append(jsonEscape(rs.getString("username"))).append("\",");
                json.append("\"role\":\"").append(jsonEscape(rs.getString("role"))).append("\",");
                json.append("\"last_name\":\"").append(jsonEscape(rs.getString("last_name"))).append("\",");
                json.append("\"first_name\":\"").append(jsonEscape(rs.getString("first_name"))).append("\",");
                json.append("\"email\":\"").append(jsonEscape(rs.getString("email"))).append("\",");
                json.append("\"phone\":\"").append(jsonEscape(rs.getString("phone"))).append("\",");
                json.append("\"status\":\"").append(jsonEscape(rs.getString("status"))).append("\"");
                json.append("}");
                out.print(json.toString());
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().print("{\"error\":\"Employee not found\"}");
            }

        } catch (SQLException e) {
            handleSQLException(response, e);
        }
    }

    /**
     * POST : Met à jour les informations d'un employé.
     * Nous utilisons POST ici pour la simplicité de la soumission de formulaire.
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
        String roleS = (String) session.getAttribute("role");

        // Si l'utilisateur n'est NI Admin, NI RH, on bloque l'accès.
        if (!"Admin".equals(userType) && !"RH".equals(roleS)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"User not authorized for this resource.\"}");
            return;
        }
        
        // Récupération des données du formulaire
        int id = Integer.parseInt(request.getParameter("id"));
        String firstName = request.getParameter("first_name");
        String lastName = request.getParameter("last_name");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String role = request.getParameter("role");
        String status = request.getParameter("status");

        String sql = "UPDATE employees SET first_name = ?, last_name = ?, email = ?, " +
                     "phone = ?, role = ?, status = ? WHERE employee_id = ?";

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setString(3, email);
            stmt.setString(4, phone);
            stmt.setString(5, role);
            stmt.setString(6, status);
            stmt.setInt(7, id);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                response.getWriter().print("{\"message\":\"Employee updated successfully\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().print("{\"error\":\"Employee not found or no changes made\"}");
            }

        } catch (SQLException e) {
            handleSQLException(response, e);
        }
    }

    /**
     * DELETE : Supprime un employé, MAIS seulement s'il est "inactive".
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
        String role = (String) session.getAttribute("role");

        // Si l'utilisateur n'est NI Admin, NI RH, on bloque l'accès.
        if (!"Admin".equals(userType) && !"RH".equals(role)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"User not authorized for this resource.\"}");
            return;
        }
        
        String idParam = request.getParameter("id");
        if (idParam == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().print("{\"error\":\"Missing employee ID\"}");
            return;
        }
        
        int id = Integer.parseInt(idParam);
        String checkStatusSql = "SELECT status FROM employees WHERE employee_id = ?";
        String deleteSql = "DELETE FROM employees WHERE employee_id = ?";

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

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
                    response.getWriter().print("{\"message\":\"Employee not found\"}");
                    return;
                }
            }

            // Étape 2 : Appliquer la logique de suppression
            if ("inactive".equalsIgnoreCase(status)) {
                try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                    deleteStmt.setInt(1, id);
                    int rowsAffected = deleteStmt.executeUpdate();
                    if (rowsAffected > 0) {
                        response.getWriter().print("{\"message\":\"Employee deleted successfully\"}");
                    }
                }
            } else {
                // Statut "active" ou autre
                response.setStatus(HttpServletResponse.SC_FORBIDDEN); // 403 Forbidden
                response.getWriter().print("{\"message\":\"Only inactive employees can be deleted\"}");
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
