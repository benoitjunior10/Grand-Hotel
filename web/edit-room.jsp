<%-- 
    Document   : edit-room
    Created on : Oct 27, 2025, 1:27:48 PM
    Author     : AQUARIAN
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Edit Room - Admin Panel</title>
    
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
                        <li><a href="Reservations-admin.jsp"><span class="icon">book_online</span> Reservations</a></li>
                        <li><a href="Users-admin.jsp"><span class="icon">group</span> Users</a></li>
                        <li><a href="Rooms-admin.jsp" class="active"><span class="icon">king_bed</span> Rooms</a></li>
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
                        <h1>Edit Room</h1>
                     </div>
                </header>

                <section class="card">
                    <div class="card-header">
                        <h3>Room Details</h3>
                     </div>

                    <form id="edit-room-form">
                        <input type="hidden" id="room-id" name="id">
                        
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
                                    <option value="Available">Available</option>
                                    <option value="Occupied">Occupied</option>
                                    <option value="Maintenance">Maintenance</option>
                                 </select>
                            </div>
                        </div>

                        <div class="form-actions">
                            <a href="Rooms-admin.jsp" class="btn btn-secondary">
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
        
         <script src="ADMIN/edit-room.js"></script>
    </body>
</html>
