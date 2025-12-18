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
import java.sql.ResultSet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class Login extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try (Connection conn = Database.getConnection()) {
            
            // Étape 1 : Vérifier la table 'users' (Admin et Client)
//            String userQuery = "SELECT * FROM users WHERE username = ? AND password = ?";
            String userQuery = "SELECT * FROM users WHERE (username = ? OR email = ?) AND password = ?";
            try (PreparedStatement userStmt = conn.prepareStatement(userQuery)) {
                userStmt.setString(1, username);
                userStmt.setString(2, username); 
                userStmt.setString(3, password);

                ResultSet rs = userStmt.executeQuery();
                
                if (rs.next()) {
                    String userType = rs.getString("type_user");
                    
                    HttpSession session = request.getSession();
                    session.setAttribute("userId", rs.getInt("user_id"));
                    session.setAttribute("firstName", rs.getString("first_name"));
                    session.setAttribute("lastName", rs.getString("last_name"));
                    session.setAttribute("userType", userType);
                    session.setMaxInactiveInterval(300); 

                    if ("Admin".equalsIgnoreCase(userType)) {
                        response.sendRedirect("ADMIN.jsp");
                    } else if ("Client".equalsIgnoreCase(userType)) {
                        response.sendRedirect("CLIENT.jsp");
                    } else {
                        // Type d'utilisateur non géré dans la table 'users'
                        request.setAttribute("loginError", "Type d'utilisateur non valide.");
                        RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
                        rd.forward(request, response);
                    }
                } else {
                    // --- NON TROUVÉ DANS USERS, VÉRIFIER LA TABLE EMPLOYEES ---
                    String empQuery = "SELECT * FROM employees WHERE (username = ? OR email = ?) AND password = ?";
                    try (PreparedStatement empStmt = conn.prepareStatement(empQuery)) {
                        empStmt.setString(1, username);
                        empStmt.setString(2, username);
                        empStmt.setString(3, password);
    
                        ResultSet empRs = empStmt.executeQuery();
    
                        if (empRs.next()) {
                            // *** NOUVELLE ÉTAPE : VÉRIFIER LE STATUT AVANT TOUT ***
                            String status = empRs.getString("status");

                            if ("active".equalsIgnoreCase(status.trim())) {
                                // L'EMPLOYÉ EST ACTIF, ON PEUT VÉRIFIER LE RÔLE
                                String role = empRs.getString("role");
            
                                if ("Receptionist".equalsIgnoreCase(role.trim())) {
                                    // Créer la session pour le réceptionniste
                                    HttpSession session = request.getSession();
                                    session.setAttribute("employeeId", empRs.getInt("employee_id"));
                                    session.setAttribute("firstName", empRs.getString("first_name"));
                                    session.setAttribute("lastName", empRs.getString("last_name"));
                                    session.setAttribute("role", empRs.getString("role")); 
                                    session.setMaxInactiveInterval(120);
                
                                    response.sendRedirect("RECEPTION.jsp"); // Rediriger vers le tableau de bord Réception
                                } else if ("RH".equalsIgnoreCase(role.trim())) { 
                                    // Créer la session pour le RH
                                    HttpSession session = request.getSession();
                                    session.setAttribute("employeeId", empRs.getInt("employee_id"));
                                    session.setAttribute("firstName", empRs.getString("first_name"));
                                    session.setAttribute("lastName", empRs.getString("last_name"));
                                    session.setAttribute("role", empRs.getString("role")); 
                                    session.setMaxInactiveInterval(120);
                
                                    response.sendRedirect("HR.jsp"); // Rediriger vers le tableau de bord RH
            
                                } else {
                                    // L'employé est actif mais n'a pas un rôle autorisé (ex: Housekeeping)
                                    request.setAttribute("loginError", "Accès non autorisé pour ce type d'employé.");
                                    RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
                                    rd.forward(request, response);
                                }
                            } else {
                                // L'EMPLOYE EST TROUVE MAIS INACTIF
                                request.setAttribute("loginError", "Votre compte est inactif. Veuillez contacter l'administration de l'hotel.");
                                RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
                                rd.forward(request, response);
                            }
                        } else {
                            // Non trouve dans 'users' ET non trouve dans 'employees'
                            request.setAttribute("loginError", "Nom d'utilisateur ou mot de passe incorrect.");
                            RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
                            rd.forward(request, response);
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("loginError", "Erreur de connexion à la base de données.");
            RequestDispatcher rd = request.getRequestDispatcher("index.jsp");
            rd.forward(request, response);
        }
    }
}