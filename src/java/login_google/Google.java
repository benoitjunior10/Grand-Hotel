/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author AQUARIAN
 */
package login_google;
import db.Database;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Properties;
import java.util.stream.Collectors;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.InputStream;
import java.util.Properties;

import org.json.JSONObject;

@WebServlet("/google")
public class Google extends HttpServlet {

    private static final Properties PROPS = new Properties();

    private static final String CLIENT_ID;
    private static final String CLIENT_SECRET;
    private static final String REDIRECT_URI;
    
    // Bloc statique pour charger le fichier au demarrage de la classe
    static {
        try {
            try (InputStream input = Google.class.getClassLoader().getResourceAsStream("google_oauth.properties")) {
                if (input == null) {
                    throw new RuntimeException("Fichier 'google_oauth.properties' introuvable dans le classpath.");
                }
                PROPS.load(input);
                
                // Assurez-vous que les clés existent avant de les assigner
                CLIENT_ID = PROPS.getProperty("google.client.id");
                CLIENT_SECRET = PROPS.getProperty("google.client.secret");
                REDIRECT_URI = PROPS.getProperty("google.redirect.uri");
                
                if (CLIENT_ID == null || CLIENT_SECRET == null || REDIRECT_URI == null) {
                    throw new RuntimeException("Les clés de configuration Google (id, secret ou uri) sont manquantes dans google_oauth.properties.");
                }
            }
        } catch (Exception e) {
            // Ceci arrêtera le déploiement de la servlet et signalera l'erreur
            throw new RuntimeException("Erreur fatale lors du chargement des secrets Google.", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String code = request.getParameter("code");

        if (code == null || code.isEmpty()) {
            request.setAttribute("loginError", "Erreur d'authentification Google.");
            request.getRequestDispatcher("index.jsp").forward(request, response);
            return;
        }

        try {
            //1. Echanger le code contre un Access Token
            String tokenResponse = exchangeCodeForToken(code);
            JSONObject tokenJson = new JSONObject(tokenResponse);
            String accessToken = tokenJson.getString("access_token");

            // 2. Utiliser l'Access Token pour obtenir les informations de l'utilisateur
            String userInfoResponse = getUserInfo(accessToken);
            JSONObject userInfo = new JSONObject(userInfoResponse);

            String email = userInfo.getString("email");
            // String firstName = userInfo.optString("given_name"); // Vous pouvez aussi les récupérer
            // String lastName = userInfo.optString("family_name"); // si nécessaire

            if (email == null || email.isEmpty()) {
                request.setAttribute("loginError", "Impossible de récupérer l'email de Google.");
                request.getRequestDispatcher("index.jsp").forward(request, response);
                return;
            }

            // 3. Logique de connexion (similaire à votre Login.java mais basée sur l'email)
            performDatabaseLogin(email, request, response);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("loginError", "Une erreur est survenue lors de la connexion Google.");
            request.getRequestDispatcher("index.jsp").forward(request, response);
        }
    }

    private void performDatabaseLogin(String email, HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        try (Connection conn = Database.getConnection()) {
            
            // Étape 1 : Vérifier la table 'users'
            String userQuery = "SELECT * FROM users WHERE email = ?";
            try (PreparedStatement userStmt = conn.prepareStatement(userQuery)) {
                userStmt.setString(1, email);
                ResultSet rs = userStmt.executeQuery();
                
                if (rs.next()) {
                    String userType = rs.getString("type_user");
                    HttpSession session = request.getSession();
                    session.setAttribute("userId", rs.getInt("user_id"));
                    session.setAttribute("firstName", rs.getString("first_name"));
                    session.setAttribute("lastName", rs.getString("last_name"));
                    session.setAttribute("userType", userType);
                    session.setMaxInactiveInterval(120); 

                    if ("Admin".equalsIgnoreCase(userType)) {
                        response.sendRedirect("ADMIN.jsp");
                    } else if ("Client".equalsIgnoreCase(userType)) {
                        response.sendRedirect("CLIENT.jsp");
                    } else {
                        request.setAttribute("loginError", "Type d'utilisateur non valide pour cet email.");
                        request.getRequestDispatcher("index.jsp").forward(request, response);
                    }
                    return; // Connexion réussie
                }
            }

            // Étape 2 : Vérifier la table 'employees' (si non trouvé dans 'users')
            String empQuery = "SELECT * FROM employees WHERE email = ?";
            try (PreparedStatement empStmt = conn.prepareStatement(empQuery)) {
                empStmt.setString(1, email);
                ResultSet empRs = empStmt.executeQuery();
                
                if (empRs.next()) {
                    String status = empRs.getString("status");
                    
                    if (!"active".equalsIgnoreCase(status.trim())) {
                        request.setAttribute("loginError", "Votre compte employé est inactif.");
                        request.getRequestDispatcher("index.jsp").forward(request, response);
                        return;
                    }

                    String role = empRs.getString("role");
                    HttpSession session = request.getSession();
                    session.setAttribute("employeeId", empRs.getInt("employee_id"));
                    session.setAttribute("firstName", empRs.getString("first_name"));
                    session.setAttribute("lastName", empRs.getString("last_name"));
                    session.setAttribute("role", role);
                    session.setMaxInactiveInterval(120);

                    if ("Receptionist".equalsIgnoreCase(role.trim())) {
                        response.sendRedirect("RECEPTION.jsp");
                    } else if ("RH".equalsIgnoreCase(role.trim())) {
                        response.sendRedirect("HR.jsp");
                    } else {
                        request.setAttribute("loginError", "Accès non autorisé pour ce type d'employé.");
                        request.getRequestDispatcher("index.jsp").forward(request, response);
                    }
                } else {
                    // Non trouvé dans 'users' ET 'employees'
                    request.setAttribute("loginError", "Aucun compte n'est associé à cet email Google.");
                    request.getRequestDispatcher("index.jsp").forward(request, response);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("loginError", "Erreur de base de données lors de la connexion Google.");
            request.getRequestDispatcher("index.jsp").forward(request, response);
        }
    }

    // --- Méthodes pour communiquer avec Google ---

    private String exchangeCodeForToken(String code) throws IOException {
        String tokenUrl = "https://oauth2.googleapis.com/token";
        String params = "code=" + code +
                        "&client_id=" + CLIENT_ID +
                        "&client_secret=" + CLIENT_SECRET +
                        "&redirect_uri=" + REDIRECT_URI +
                        "&grant_type=authorization_code";

        return postToGoogle(tokenUrl, params);
    }

    private String getUserInfo(String accessToken) throws IOException {
        String userInfoUrl = "https://www.googleapis.com/oauth2/v3/userinfo";
        
        URL url = new URL(userInfoUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Authorization", "Bearer " + accessToken);

        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            return br.lines().collect(Collectors.joining());
        }
    }

    private String postToGoogle(String urlString, String params) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = params.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            return br.lines().collect(Collectors.joining());
        }
    }
}
