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

@WebServlet("/reservations")
public class AllReservationServlet extends HttpServlet {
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
        if (!"Admin".equals(userType) && !"Receptionist".equals(role)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"error\":\"User not authorized for this resource.\"}");
            return;
        }
        
        // Récupérer tous les paramètres de filtre
        String checkin = request.getParameter("checkin");
        String checkout = request.getParameter("checkout");
        String status = request.getParameter("status");
        String searchTerm = request.getParameter("search"); // NOUVEAU: Récupérer le terme de recherche

        // Requête SQL de base
        StringBuilder sql = new StringBuilder(
            "SELECT r.reservation_id, " +
            "CONCAT(u.first_name, ' ', u.last_name) AS guest_name, " +
            "r.check_in_date, r.check_out_date, rt.type_name, r.status " +
            "FROM reservations r " +
            "JOIN users u ON r.user_id = u.user_id " +
            "JOIN rooms rm ON r.room_id = rm.room_id " +
            "JOIN room_types rt ON rm.room_type_id = rt.room_type_id " +
            "WHERE 1=1" // Base pour ajouter des conditions
        );

        List<Object> params = new ArrayList<>();

        // Filtres existants (inchangés)
        if (checkin != null && !checkin.isEmpty()) {
            sql.append(" AND r.check_in_date >= ?");
            params.add(checkin);
        }
        if (checkout != null && !checkout.isEmpty()) {
            sql.append(" AND r.check_out_date <= ?");
            params.add(checkout);
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND r.status = ?");
            params.add(status);
        }

        // NOUVEAU: Logique de recherche
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            String searchPattern = "%" + searchTerm + "%";
            
            // On commence un bloc de conditions OR pour la recherche
            sql.append(" AND (");
            
            // Recherche sur les noms (prénom, nom, ou nom complet)
            sql.append("u.first_name LIKE ? OR u.last_name LIKE ? OR CONCAT(u.first_name, ' ', u.last_name) LIKE ?");
            params.add(searchPattern);
            params.add(searchPattern);
            params.add(searchPattern);

            // Tenter de rechercher sur les ID (reservation_id ou user_id)
            // UNIQUEMENT si le terme de recherche est un nombre valide.
            try {
                int numericSearchTerm = Integer.parseInt(searchTerm);
                // Si c'est un nombre, on ajoute la recherche sur les ID
                sql.append(" OR r.reservation_id = ? OR r.user_id = ?");
                params.add(numericSearchTerm);
                params.add(numericSearchTerm);
            } catch (NumberFormatException e) {
                // Le terme n'est pas un nombre, on ne fait rien (la recherche LIKE sur les noms suffit).
            }
            
            sql.append(")"); // Ferme le bloc de conditions OR
        }

        sql.append(" ORDER BY r.check_in_date DESC");


        try (Connection conn = Database.getConnection(); 
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            // Cette boucle assigne TOUS les paramètres (filtres + recherche)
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
                json.append("\"id\":").append(rs.getInt("reservation_id")).append(",");
                json.append("\"guestName\":\"").append(jsonEscape(rs.getString("guest_name"))).append("\","); 
                json.append("\"checkin\":\"").append(rs.getDate("check_in_date").toString()).append("\",");
                json.append("\"checkout\":\"").append(rs.getDate("check_out_date").toString()).append("\",");
                json.append("\"room\":\"").append(jsonEscape(rs.getString("type_name"))).append("\",");
                json.append("\"status\":\"").append(jsonEscape(rs.getString("status"))).append("\"");
                json.append("}");
            }
            json.append("]");
            
            out.print(json.toString());

        } catch (SQLException e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"Erreur lors de la récupération des données: " + e.getMessage() + "\"}");
        }
    }
    
    private String jsonEscape(String str) {
        if (str == null) return "null";
        return str.replace("\"", "\\\"");
    }
}