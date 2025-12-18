<%-- 
    Document   : new-room
    Created on : Nov 2, 2025, 3:33:43 PM
    Author     : AQUARIAN
--%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    if (session.getAttribute("userId") == null || !"Admin".equals(session.getAttribute("userType"))) {
        response.sendRedirect("index.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Add Room - Admin Panel</title>
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap" rel="stylesheet">
        <link href="https://fonts.googleapis.com/icon?family=Material+Icons+Outlined" rel="stylesheet">
        <link rel="stylesheet" href="master.css">
     
        <style>
            .form-grid {
                display: grid;
                grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
                gap: 20px;
                margin-bottom: 25px;
            }
            .form-group {
                display: flex;
                flex-direction: column;
                gap: 8px;
            }
            .form-group label {
                font-weight: 600;
                font-size: 14px;
                color: var(--color-text);
            }
            .form-group input,
            .form-group select {
                padding: 12px 15px;
                border: 1px solid var(--color-border);
                border-radius: 8px;
                font-family: 'Poppins', sans-serif;
                font-size: 14px;
                background-color: var(--color-bg);
            }
            .form-actions {
                display: flex;
                justify-content: flex-end;
                gap: 15px;
                padding-top: 20px;
                border-top: 1px solid var(--color-border);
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
                        <li><a href="Reservations-admin.jsp"><span class="icon">book_online</span> Reservations</a></li>
                        <li><a href="Users-admin.jsp"><span class="icon">group</span> Users</a></li>
                        <li><a href="Rooms-admin.jsp" class="active"><span class="icon">king_bed</span> Rooms</a></li>
                    </ul>
                </nav>
                <a href="logout" class="logout-btn">Logout</a>
            </aside>

            <main class="main-content">
            
                <header class="main-header">
                    <div class="header-left">
                        <label for="menu-toggle" class="menu-button">
                             <span class="icon">menu</span>
                        </label>
                        <h1>Add New Room</h1>
                     </div>
                </header>

                <section class="card">
                    <div class="card-header">
                        <h3>Room Details</h3>
                    </div>
                
                    <form id="new-room-form" action="create-room" method="POST">
                        <div class="form-grid">
                            
                            <div class="form-group">
                                <label for="room-number">Room Number</label>
                                <input type="text" id="room-number" name="room_number" required>
                            </div>
                            
                            <div class="form-group">
                                <label for="room-type">Room Type</label>
                                <select id="room-type" name="room_type_id" required>
                                  <option value="">Loading types...</option>
                                </select>
                            </div>

                            <div class="form-group">
                                <label for="status">Status</label>
                                <select id="status" name="status" required>
                                    <option value="Available" selected>Available</option>
                                    <option value="Occupied">Occupied</option>
                                    <option value="Maintenance">Maintenance</option>
                                </select>
                            </div>
                        </div>

                        <div class="form-actions">
                            <a href="Rooms-admin.jsp" class="btn btn-secondary">Cancel</a>
                            <button type="submit" class="btn btn-primary">
                                <span class="icon">save</span> Save Room
                            </button>
                        </div>
                    </form>
                </section>
            </main>
        </div>
        
        <script src="ADMIN/new-room.js"></script>
    </body>
</html>
