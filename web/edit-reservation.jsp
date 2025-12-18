<%-- 
    Document   : edit-reservation
    Created on : Nov 1, 2025, 12:00:00 PM
    Author     : AQUARIAN
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Edit Reservation - Admin Panel</title>
    
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap" rel="stylesheet">
        <link href="https://fonts.googleapis.com/icon?family=Material+Icons+Outlined" rel="stylesheet">
        <link rel="stylesheet" href="master.css">
      
        <style>
            .form-grid {
                display: grid;
                grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
                gap: 20px;
            }
            .form-group {
                display: flex;
                flex-direction: column;
            }
            .form-group label {
                font-weight: 600;
                margin-bottom: 8px;
                font-size: 14px;
            }
            .form-group input,
            .form-group select {
                padding: 12px 15px;
                border: 1px solid var(--color-border);
                border-radius: 8px;
                font-family: 'Poppins', sans-serif;
                font-size: 14px;
            }
            .form-group input:focus,
            .form-group select:focus {
                outline: none;
                border-color: var(--color-primary);
                box-shadow: 0 0 0 2px var(--color-blue-light);
            }
            /* Style pour champ en lecture seule */
            .form-group input:read-only {
                background-color: var(--color-gray-light);
                cursor: not-allowed;
            }
            .form-actions {
                display: flex;
                gap: 15px;
                margin-top: 25px;
                justify-content: flex-end;
            }
        </style>
    </head>
    <body>
        <div class="dashboard-container">
        
            <input type="checkbox" id="menu-toggle" class="menu-toggle-input">
            <label for="menu-toggle" class="sidebar-overlay"></label>

            <aside class="sidebar">
                <div class="sidebar-header">
                    <span class="icon">apartment</span>
                    Grand Hotel
                </div>
                <nav class="sidebar-nav">
                    <ul>
                        <li><a href="ADMIN.jsp"><span class="icon">dashboard</span> Dashboard</a></li>
                        <li><a href="Employees-admin.jsp"><span class="icon">badge</span> Employees</a></li>
                        <li><a href="stock-admin.jsp"><span class="icon">inventory_2</span> Stock</a></li>
                        
                        <li><a href="Reservations-admin.jsp" class="active"><span class="icon">book_online</span> Reservations</a></li>
                        <li><a href="Users-admin.jsp"><span class="icon">group</span> Users</a></li>
                        <li><a href="Rooms-admin.jsp"><span class="icon">king_bed</span> Rooms</a></li>
                    </ul>
                </nav>
                <a href="" class="logout-btn">Logout</a>
            </aside>

            <main class="main-content">
            
                <header class="main-header">
                    <div class="header-left">
                        <label for="menu-toggle" class="menu-button">
                             <span class="icon">menu</span>
                        </label>
                        <h1>Edit Reservation</h1>
                    </div>
                </header>

                <section class="card">
                    <div class="card-header">
                        <h3>Reservation Details</h3>
                    </div>

                    <form id="edit-reservation-form">
                        <input type="hidden" id="reservation-id" name="id">
                        
                        <div class="form-grid">
                            
                            <div class="form-group">
                                <label for="guest-name">Guest Name</label>
                                <input type="text" id="guest-name" name="guest_name" readonly>
                            </div>

                            <div class="form-group">
                                <label for="room">Room</label>
                                <select id="room" name="room_id" required>
                                    <option value="">Loading rooms...</option>
                                </select>
                            </div>

                            <div class="form-group">
                                <label for="check-in-date">Check-in Date</label>
                                <input type="date" id="check-in-date" name="check_in_date" required>
                            </div>
                            
                            <div class="form-group">
                                <label for="check-out-date">Check-out Date</label>
                                <input type="date" id="check-out-date" name="check_out_date" required>
                            </div>
                            
                            <div class="form-group">
                                <label for="status">Status</label>
                                <select id="status" name="status" required>
                                    <option value="Completed">Completed</option>
                                    <option value="Confirmed">Confirmed</option>
                                    <option value="Pending">Pending</option>
                                    <option value="Cancelled">Cancelled</option>
                                </select>
                            </div>
                        </div>

                        <div class="form-actions">
                            <a href="Reservations-admin.jsp" class="btn btn-secondary">
                                Cancel
                             </a>
                             <button type="submit" class="btn btn-primary">
                                <span class="icon">save</span> Save Changes
                             </button>
                        </div>
                   </form>

                </section>
            </main>
        </div>
        
         <script src="ADMIN/edit-reservation.js"></script>
    </body>
</html>
