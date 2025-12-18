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
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/users")
public class AllUsersServlet extends HttpServlet {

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

        // Si l'utilisateur n'est NI Admin, NI Réceptionniste, on bloque.
        if (!"Admin".equals(userType) && !"Receptionist".equals(role)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"User not authorized for this resource.\"}");
            return;
        }
        
        // Get the search parameter from the request
        String searchTerm = request.getParameter("search");

        // Base SQL query now excludes 'Admin' type
        StringBuilder sql = new StringBuilder(
            "SELECT user_id, username, type_user, email, phone, " +
            "CONCAT(first_name, ' ', last_name) AS full_name " +
            "FROM users WHERE type_user != 'Admin'"
        );

        List<Object> params = new ArrayList<>();

        // If a search term is provided, add conditions to the query
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            sql.append(" AND (username LIKE ? OR first_name LIKE ? OR last_name LIKE ?)");
            String searchPattern = "%" + searchTerm + "%";
            params.add(searchPattern);
            params.add(searchPattern);
            params.add(searchPattern);
        }

        sql.append(" ORDER BY last_name, first_name");

        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            // Set the parameters for the PreparedStatement
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            
            ResultSet rs = stmt.executeQuery();
            
            StringBuilder json = new StringBuilder("[");
            boolean first = true;
            
            while (rs.next()) {
                if (!first) {
                    json.append(",");
                }
                first = false;
                
                json.append("{");
                json.append("\"id\":").append(rs.getInt("user_id")).append(",");
                json.append("\"name\":\"").append(jsonEscape(rs.getString("full_name"))).append("\",");
                json.append("\"username\":\"").append(jsonEscape(rs.getString("username"))).append("\",");
                json.append("\"role\":\"").append(jsonEscape(rs.getString("type_user"))).append("\",");
                json.append("\"email\":\"").append(jsonEscape(rs.getString("email"))).append("\",");
                json.append("\"phone\":\"").append(jsonEscape(rs.getString("phone"))).append("\"");
                json.append("}");
            }
            json.append("]");
            
            out.print(json.toString());

        } catch (SQLException e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().print("{\"error\":\"Database error: " + e.getMessage() + "\"}");
        }
    }
    
    private String jsonEscape(String str) {
        if (str == null) return "";
        return str.replace("\"", "\\\"");
    }
}