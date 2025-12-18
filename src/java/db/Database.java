/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author AQUARIAN
 */

package db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.PreparedStatement;

public class Database {
    
    private static final Properties props = new Properties();

    // Bloc statique : s'exécute une seule fois au démarrage de l'application
    static {
        try {
            // Charger le driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Charger le fichier db.properties
            try (InputStream input = Database.class.getClassLoader().getResourceAsStream("db.properties")) {
                if (input == null) {
                    throw new RuntimeException("Fichier 'db.properties' introuvable dans src/java");
                }
                props.load(input);
            } catch (IOException ex) {
                throw new RuntimeException("Erreur lors de la lecture de db.properties", ex);
            }
            initDatabase(); // Initialiser la base de données (Création des tables + Admin par défaut)
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Erreur de chargement du driver MySQL", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            props.getProperty("db.url"), 
            props.getProperty("db.user"), 
            props.getProperty("db.password")
        );
    }
    
    private static void initDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            
            // Table USERS
            String sqlUsers = "CREATE TABLE IF NOT EXISTS users (" +
                    "user_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(50) UNIQUE NOT NULL, " +
                    "password VARCHAR(255) NOT NULL, " +
                    "type_user VARCHAR(20) NOT NULL, " +
                    "last_name VARCHAR(50), " +
                    "first_name VARCHAR(50), " +
                    "email VARCHAR(100) UNIQUE, " +
                    "phone VARCHAR(20)" +
                    ")";
            stmt.executeUpdate(sqlUsers);

            // Table EMPLOYEES
            String sqlEmployees = "CREATE TABLE IF NOT EXISTS employees (" +
                    "employee_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(50) UNIQUE NOT NULL, " +
                    "password VARCHAR(255) NOT NULL, " +
                    "role VARCHAR(50) NOT NULL, " +
                    "last_name VARCHAR(50), " +
                    "first_name VARCHAR(50), " +
                    "email VARCHAR(100) UNIQUE NOT NULL, " +
                    "phone VARCHAR(20), " +
                    "status ENUM('active','inactive') NOT NULL DEFAULT 'active', " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")";
            stmt.executeUpdate(sqlEmployees);

            // Table ROOM_TYPES
            String sqlRoomTypes = "CREATE TABLE IF NOT EXISTS room_types (" +
                    "room_type_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "type_name VARCHAR(50) NOT NULL, " +
                    "price_per_night DOUBLE NOT NULL, " +
                    "capacity INT NOT NULL" +
                    ")";
            stmt.executeUpdate(sqlRoomTypes);

            // Table ROOMS (Depend de ROOM_TYPES)
            String sqlRooms = "CREATE TABLE IF NOT EXISTS rooms (" +
                    "room_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "room_number VARCHAR(10) UNIQUE NOT NULL, " +
                    "room_type_id INT, " +
                    "status ENUM('available','occupied','maintenance') NOT NULL DEFAULT 'available'," +
                    "FOREIGN KEY (room_type_id) REFERENCES room_types(room_type_id)" +
                    ")";
            stmt.executeUpdate(sqlRooms);

            // Table RESERVATIONS (Dépend de USERS et ROOMS)
            String sqlReservations = "CREATE TABLE IF NOT EXISTS reservations (" +
                    "reservation_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "user_id INT, " +
                    "room_id INT, " +
                    "check_in_date DATE, " +
                    "check_out_date DATE, " +
                    "status ENUM('confirmed','pending','cancelled','completed') NOT NULL DEFAULT 'pending', " + 
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id), " +
                    "FOREIGN KEY (room_id) REFERENCES rooms(room_id)" +
                    ")";
            stmt.executeUpdate(sqlReservations);

            // Table PAYMENTS (Dépend de RESERVATIONS)
            String sqlPayments = "CREATE TABLE IF NOT EXISTS payments (" +
                    "payment_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "reservation_id INT, " +
                    "order_id VARCHAR(50), " +
                    "amount DECIMAL(10,2), " +
                    "status VARCHAR(20) NOT NULL DEFAULT 'Confirmed', " +
                    "moncash_transaction_id VARCHAR(50), " +
                    "payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "FOREIGN KEY (reservation_id) REFERENCES reservations(reservation_id)" +
                    ")";
            stmt.executeUpdate(sqlPayments);

            //Insertion de l'Admin (si inexistant)
            ResultSet rsAdmin = stmt.executeQuery("SELECT count(*) FROM users WHERE username = 'admin' OR user_id = 1");
            if (rsAdmin.next() && rsAdmin.getInt(1) == 0) {
                String insertAdmin = "INSERT INTO users (user_id, username, password, type_user, last_name, first_name, email, phone) " +
                                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertAdmin)) {
                    ps.setInt(1, 1);
                    ps.setString(2, "admin");
                    ps.setString(3, "admin123");
                    ps.setString(4, "Admin");
                    ps.setString(5, "Benoit");
                    ps.setString(6, "Junior");
                    ps.setString(7, "robertbenoitjr@gmail.com");
                    ps.setString(8, "4415-2937");
                    ps.executeUpdate();
                    System.out.println("-> Admin par défaut créé.");
                }
            }
            rsAdmin.close();
            
            //Insertion des TYPES DE CHAMBRES (si la table est vide)
            ResultSet rsTypes = stmt.executeQuery("SELECT count(*) FROM room_types");
            if (rsTypes.next() && rsTypes.getInt(1) == 0) {
                String insertTypes = "INSERT INTO room_types (room_type_id, type_name, price_per_night, capacity) VALUES " +
                        "(1, 'Suite Deluxe', 299.99, 2), " +
                        "(2, 'Standard Room', 100.99, 1), " +
                        "(3, 'Ocean View Villa', 300.00, 5), " +
                        "(4, 'City View Suite', 500.00, 6), " +
                        "(5, 'Garden View Room', 150.00, 2), " +
                        "(6, 'Soft View Room', 650.00, 6)";
                stmt.executeUpdate(insertTypes);
                System.out.println("-> Types de chambres insérés.");
            }
            rsTypes.close();
            
            // Insertion des CHAMBRES (si la table est vide)
            // On verifie d'abord que les types ont bien été insérés pour eviter les erreurs de FK
            ResultSet rsRooms = stmt.executeQuery("SELECT count(*) FROM rooms");
            if (rsRooms.next() && rsRooms.getInt(1) == 0) {
                String insertRooms = "INSERT INTO rooms (room_id, room_number, room_type_id, status) VALUES " +
                        "(1, '201', 1, 'available'), " +
                        "(2, '202', 2, 'maintenance'), " +
                        "(3, '203', 3, 'occupied'), " +
                        "(4, '204', 4, 'available'), " +
                        "(5, '205', 1, 'available'), " +
                        "(6, '206', 6, 'available'), " +
                        "(7, '207', 6, 'available')";
                stmt.executeUpdate(insertRooms);
                System.out.println("-> Chambres insérées.");
            }
            rsRooms.close();

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Erreur lors de l'initialisation de la base de données : " + e.getMessage());
        }
    }
}
