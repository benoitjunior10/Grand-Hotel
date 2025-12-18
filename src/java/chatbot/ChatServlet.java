/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package chatbot;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Properties;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import db.Database; 

@WebServlet("/ChatServlet")
public class ChatServlet extends HttpServlet {
    
    
    private static final String API_KEY;
    private static final String BASE_URL;
    private static final HttpClient client = HttpClient.newHttpClient();

    static {
        Properties props = new Properties();
        try (InputStream input = ChatServlet.class.getClassLoader().getResourceAsStream("gemini.properties")) {
            if (input == null) {
                throw new RuntimeException("Fichier 'gemini.properties' introuvable dans src/java");
            }
            props.load(input);
            API_KEY = props.getProperty("gemini.api.key");
            BASE_URL = props.getProperty("gemini.api.url");
            
            if (API_KEY == null || BASE_URL == null) {
                throw new RuntimeException("Clé API ou URL manquante dans gemini.properties");
            }
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors du chargement de la configuration Gemini", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String message = request.getParameter("message");
        response.setContentType("text/plain; charset=UTF-8");
        
        String reply = "";
        try {
            //gerer la récupération des données ET l'appel API
            reply = RESP(message);
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            reply = "⚠️ Erreur de connexion au serveur ou à la base de données.";
        }
        
        response.getWriter().write(reply);
    }
    
    /*
     Récupère les données de l'hotel depuis la BDD pour les fournir a l'IA.
     */
    private String getHotelDataFromDB() throws SQLException {
        
        StringBuilder hotelData = new StringBuilder();
        
        // Requete pour les types de chambres (depuis room_types)
        String sqlTypes = "SELECT type_name, price_per_night, capacity FROM room_types ORDER BY type_name";
        
        // Requete pour les chambres individuelles et leur statut (jointure)
        String sqlRooms = "SELECT r.room_number, r.status, rt.type_name " +
                          "FROM rooms r " +
                          "JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
                          "ORDER BY r.room_number";

        // Utilise try-with-resources pour gérer la connexion
        try (Connection conn = Database.getConnection()) {
            
            // Exécution de la requête (Types de chambres)
            hotelData.append("--- Types de Chambres (Prix et Capacité) ---\n");
            try (PreparedStatement stmt = conn.prepareStatement(sqlTypes);
                 ResultSet rs = stmt.executeQuery()) {
                
                while (rs.next()) {
                    hotelData.append("* Type: ").append(rs.getString("type_name"));
                    hotelData.append(", Prix: ").append(rs.getDouble("price_per_night")).append("G/nuit");
                    hotelData.append(", Capacité: ").append(rs.getInt("capacity")).append(" personnes.\n");
                }
            }
            
            hotelData.append("\n--- Statut Actuel des Chambres Individuelles ---\n");
            // Exécution de la requête (Statut des chambres)
            try (PreparedStatement stmt = conn.prepareStatement(sqlRooms);
                 ResultSet rs = stmt.executeQuery()) {
                
                while (rs.next()) {
                    hotelData.append("* Chambre N°").append(rs.getString("room_number"));
                    hotelData.append(" (Type: ").append(rs.getString("type_name")).append(")");
                    hotelData.append(" - Statut: ").append(rs.getString("status")).append(".\n");
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            throw new SQLException("Erreur lors de la lecture des données de l'hôtel.", e);
        }
        
        return hotelData.toString();
    }
    
    
    /*
     Construit le prompt, appelle l'API Gemini et retourne la reponse.
    */
    public String RESP(String userQuery) throws Exception {

        // --- 1. RECUPERATION DYNAMIQUE DES DONNÉES ---
        String dynamicHotelData;
        try {
            dynamicHotelData = getHotelDataFromDB();
        } catch (SQLException e) {
            // Si la BDD est inaccessible, on en informe l'utilisateur
            return "Je rencontre des difficultés à accéder aux informations des chambres. Veuillez réessayer plus tard.";
        }

        // --- 2. LE CENTRE DE CONTRÔLE (PROMPT ENGINEERING) ---
        // Nous injectons les données de la BDD dans les instructions.
        String systemInstructions = "IMPORTANT : Tu es 'Concierge-Bot', un assistant virtuel pour l'Hôtel 'Grand Hotel'. "
                + "Tu ne dois répondre STRICTEMENT qu'aux questions concernant cet hôtel. "
                + "Si on te pose une question générale (culture, maths, etc.), refuse poliment. "
                + "Ta réponse doit être en TEXTE BRUT uniquement. N'utilise AUCUN formatage markdown (pas de '**', pas de '*', pas de listes à puces), utilise un ',' pour separer plusieurs choses et un ':' avant de dire ces plusieurs choses "
                + "\n\n"
                + "Voici les informations DE LA BASE DE DONNÉES en temps réel sur l'hôtel :\n\n"
                + "--- DEBUT DES DONNÉES HÔTEL ---\n"
                + dynamicHotelData // <-- INJECTION DES DONNÉES DYNAMIQUES ICI
                + "--- FIN DES DONNÉES HÔTEL ---\n\n"
                
                + "RÈGLES IMPORTANTES POUR LES DISPONIBILITÉS :\n"
                + "1. Le 'statut' des chambres (available, occupied, maintenance) est le statut ACTUEL. "
                + "2. 'available' signifie que la chambre n'est pas occupée ou en maintenance EN CE MOMENT PRÉCIS. Cela ne garantit pas une disponibilité future."
                + "3. Si un utilisateur demande 'Avez-vous des chambres disponibles ?' ou 'Je veux réserver une chambre pour demain', "
                + "tu NE DOIS PAS te baser sur le statut 'available'. Tu DOIS OBLIGATOIREMENT lui demander ses dates de check-in et de check-out."
                + "\n\n"
                
                + "--- FIN DES INSTRUCTIONS ---\n\n"
                + "Maintenant, réponds à la question suivante de l'utilisateur, en te basant UNIQUEMENT sur ces informations et ton rôle :\n\n"
                + "Utilisateur : \"" + userQuery + "\"\n"
                + "Assistant : ";

        
        // --- 3. CONSTRUCTION SECURISÉE DE LA REQUETE JSON ---
        JsonObject textPart = new JsonObject();
        textPart.addProperty("text", systemInstructions);

        JsonArray partsArray = new JsonArray();
        partsArray.add(textPart);

        JsonObject content = new JsonObject();
        content.add("parts", partsArray);

        JsonArray contentsArray = new JsonArray();
        contentsArray.add(content);

        JsonObject requestBody = new JsonObject();
        requestBody.add("contents", contentsArray);
        
        String data = requestBody.toString();

        
        // --- 4. ENVOI DE LA REQUETE ---
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .header("x-goog-api-key", API_KEY)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(data))
                .build();

        HttpResponse<String> response = client.send(request,
                HttpResponse.BodyHandlers.ofString());
                
        // --- 5. PARSING DE LA RÉPONSE (Code original) ---
        JsonObject root = JsonParser.parseString(response.body().toString()).getAsJsonObject();
        JsonArray candidates = root.getAsJsonArray("candidates");
        JsonObject firstCandidate = candidates.get(0).getAsJsonObject();
        JsonObject contentResponse = firstCandidate.getAsJsonObject("content");
        JsonArray partsResponse = contentResponse.getAsJsonArray("parts");
        JsonObject firstPart = partsResponse.get(0).getAsJsonObject();

        String text = firstPart.get("text").getAsString();
        
        return text;
    }
}