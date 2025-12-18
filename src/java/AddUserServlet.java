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
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet dédié à l'ajout d'un utilisateur par un administrateur.
 */
@WebServlet("/addUser") // Nouveau chemin de servlet
public class AddUserServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String firstName = request.getParameter("first_name");
        String lastName = request.getParameter("last_name");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String role = request.getParameter("role"); // Le type_user

        // Validation basique
        if (username == null || password == null || email == null || role == null ||
            username.isEmpty() || password.isEmpty() || email.isEmpty() || role.isEmpty()) {
            
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"Missing required fields.\"}");
            return;
        }

        try (Connection conn = Database.getConnection()) {
            // 1. Vérifier si l'utilisateur existe déjà (logique de Register.java) 
            String checkQuery = "SELECT user_id FROM users WHERE username = ? OR email = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
                checkStmt.setString(1, username);
                checkStmt.setString(2, email);
                if (checkStmt.executeQuery().next()) {
                    // 409 Conflict
                    response.setStatus(HttpServletResponse.SC_CONFLICT);
                    out.print("{\"error\":\"Username or email already exists.\"}");
                    return;
                }
            }

            // Insérer le nouvel utilisateur
            String insertQuery = "INSERT INTO users (username, first_name, last_name, email, phone, password, type_user) " +
                                 "VALUES (?, ?, ?, ?, ?, ?, ?)";
            
            try (PreparedStatement stmt = conn.prepareStatement(insertQuery)) {
                stmt.setString(1, username);
                stmt.setString(2, firstName);
                stmt.setString(3, lastName);
                stmt.setString(4, email);
                stmt.setString(5, phone);
                stmt.setString(6, password); // NOTE: En production, il faut hasher ce mot de passe.
                stmt.setString(7, role);
                
                int result = stmt.executeUpdate();
                
                if (result > 0) {
                    // 201 Created
                    response.setStatus(HttpServletResponse.SC_CREATED);
                    out.print("{\"message\":\"User created successfully\"}");
                } else {
                    response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    out.print("{\"error\":\"An error occurred while creating the user.\"}");
                }
            }
        } catch (SQLException e) {
            handleSQLException(response, e);
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"An unexpected error occurred: " + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    private void handleSQLException(HttpServletResponse response, SQLException e) throws IOException {
        e.printStackTrace();
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        response.getWriter().print("{\"error\":\"Database error: " + e.getMessage() + "\"}");
    }
}
