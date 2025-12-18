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
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/register")
public class Register extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String username = request.getParameter("username");
        String lastName = request.getParameter("lastname");
        String firstName = request.getParameter("firstname");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String password = request.getParameter("password");

        try (Connection conn = Database.getConnection()) {
            // Check if username or email already exists to avoid duplicates
            String checkQuery = "SELECT * FROM users WHERE username = ? OR email = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
                checkStmt.setString(1, username);
                checkStmt.setString(2, email);
                if (checkStmt.executeQuery().next()) {
                    // If a user is found, set an error message and forward back to the form
                    request.setAttribute("registerError", "Username or email already exists.");
                    RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
                    rd.forward(request, response);
                    return; // Stop further execution
                }
            }

            // If no user exists, proceed with insertion
            String insertQuery = "INSERT INTO users (username, last_name, first_name, email, phone, password, type_user) VALUES (?, ?, ?, ?, ?, ?, 'Client')";
            try (PreparedStatement stmt = conn.prepareStatement(insertQuery)) {
                stmt.setString(1, username);
                stmt.setString(2, lastName);
                stmt.setString(3, firstName);
                stmt.setString(4, email);
                stmt.setString(5, phone);
                stmt.setString(6, password);
                
                int result = stmt.executeUpdate();
                
                if (result > 0) {
                    // On successful creation, set a success message and redirect to the login page
                    request.setAttribute("registrationSuccess", "Account created successfully! Please log in.");
                    RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
                    rd.forward(request, response);
                } else {
                    // Handle potential insertion failure
                    request.setAttribute("registerError", "An error occurred while creating your account. Please try again.");
                    RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
                    rd.forward(request, response);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Handle database connection or other errors
            request.setAttribute("registerError", "A database error occurred. Please contact support.");
            RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
            rd.forward(request, response);
        }
    }
}
