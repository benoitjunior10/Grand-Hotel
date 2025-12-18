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

@WebServlet("/hr-dashboard")
public class HrDashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

	HttpSession session = request.getSession(false);
        // On vérifie si la session existe ET si le rôle est 'RH'
        if (session == null || session.getAttribute("role") == null || !"RH".equalsIgnoreCase((String) session.getAttribute("role"))) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"Unauthorized access. HR login required.\"}");
            return;
        }
        
        // Formatteur de date pour la liste des embauches
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        // Chaînes pour les différentes parties du JSON
        String statsJson = "{}";
        String statusChartJson = "{}";
        String recentHiresJson = "[]";

        try (Connection conn = Database.getConnection()) {
            
            // Requête pour les Statistiques (Stats)
            String statsSql = "SELECT " +
                "(SELECT COUNT(*) FROM employees) AS total, " +
                "(SELECT COUNT(*) FROM employees WHERE status = 'active') AS active, " +
                "(SELECT COUNT(*) FROM employees WHERE status = 'inactive') AS inactive, " +
                "(SELECT COUNT(*) FROM employees WHERE created_at >= CURDATE() - INTERVAL 30 DAY) AS newHires";
            
            try (PreparedStatement stmt = conn.prepareStatement(statsSql); ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    statsJson = String.format("{\"total\":%d, \"active\":%d, \"inactive\":%d, \"newHires\":%d}",
                        rs.getInt("total"),
                        rs.getInt("active"),
                        rs.getInt("inactive"),
                        rs.getInt("newHires")
                    );
                }
            }

            // Requete pour le Graphique(Status) ---
            String statusSql = "SELECT COUNT(*) AS total, " +
                               "SUM(CASE WHEN status = 'active' THEN 1 ELSE 0 END) AS active " +
                               "FROM employees";
            
            try (PreparedStatement stmt = conn.prepareStatement(statusSql); ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int total = rs.getInt("total");
                    int active = rs.getInt("active");
                    // Calcul du pourcentage d'employés actifs
                    int percentage = (total > 0) ? (int) Math.round(((double) active / total) * 100) : 0;
                    
                    statusChartJson = String.format("{\"percentage\":%d, \"active\":%d, \"total\":%d}",
                        percentage,
                        active,
                        total
                    );
                }
            }

            // Requete pour les Embauches Récentes ---
            String recentHiresSql = "SELECT CONCAT(first_name, ' ', last_name) AS full_name, created_at " +
                                    "FROM employees " +
                                    "ORDER BY created_at DESC " +
                                    "LIMIT 5"; 
            
            try (PreparedStatement stmt = conn.prepareStatement(recentHiresSql); ResultSet rs = stmt.executeQuery()) {
                StringBuilder json = new StringBuilder("[");
                boolean first = true;
                while (rs.next()) {
                    if (!first) json.append(",");
                    first = false;
                    
                    // Utilise created_at pour la date d'embauche
                    json.append("{");
                    json.append("\"name\":\"").append(jsonEscape(rs.getString("full_name"))).append("\",");
                    json.append("\"hireDate\":\"").append(sdf.format(rs.getDate("created_at"))).append("\"");
                    json.append("}");
                }
                json.append("]");
                recentHiresJson = json.toString();
            }
            
            // Combiner tous les résultats ---
            out.print("{");
            out.print("\"stats\":" + statsJson + ",");
            out.print("\"statusChart\":" + statusChartJson + ",");
            out.print("\"recentHires\":" + recentHiresJson);
            out.print("}");

        } catch (SQLException e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            // Renvoie une erreur JSON complète pour aider au débogage côté client si besoin
            out.print("{\"error\":\"Database error: " + jsonEscape(e.getMessage()) + "\"}");
        }
    }

    /**
     * Échappe les caractères pour une sortie JSON valide.
     */
    private String jsonEscape(String str) {
        if (str == null) return "";
        return str.replace("\"", "\\\"")
                  .replace("\\", "\\\\")
                  .replace("\b", "\\b")
                  .replace("\f", "\\f")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
}