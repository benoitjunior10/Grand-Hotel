<%-- 
    Document   : ADMIN
    Created on : Oct 20, 2025, 11:55:05 AM
    Author     : AQUARIAN
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    if (session.getAttribute("userId") == null || !"Admin".equals(session.getAttribute("userType"))) {
        response.sendRedirect("index.jsp");
        return;
    }
//    String firstName = (String) session.getAttribute("firstName");
%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Tableau de Bord Admin - Grand Hotel</title>
        <link href="adm.css" rel="stylesheet">
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap" rel="stylesheet">
        <link href="https://fonts.googleapis.com/icon?family=Material+Icons+Outlined" rel="stylesheet">
    </head>
    <body>
        <div class="dashboard-container">
        
            <input type="checkbox" id="menu-toggle" class="menu-toggle-input">
        
            <label for="menu-toggle" class="sidebar-overlay"></label>

            <aside class="sidebar">
                <div class="sidebar-header">
                    <img src="images/logo2.png" alt="logo de grand hotel">
                </div>
            
                <nav class="sidebar-nav">
                    <ul>
                        <li><a href="ADMIN.jsp" class="active"><span class="icon">dashboard</span> Dashboard</a></li>
                        <li><a href="Employees-admin.jsp"><span class="icon">badge</span> Employees</a></li>
                        <li><a href="stock-admin.jsp"><span class="icon">inventory_2</span> Stock</a></li>
                        <li><a href="Reservations-admin.jsp"><span class="icon">book_online</span> Reservations</a></li>
                        <li><a href="Payments-admin.jsp"><span class="icon">payment</span><span>Payments</span></a></li>
                        <li><a href="Users-admin.jsp"><span class="icon">group</span> Users</a></li>
                        <li><a href="Rooms-admin.jsp"><span class="icon">king_bed</span> Rooms</a></li>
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
                        <h1>Dashboard</h1>
                    </div>
                
                    <div class="header-actions">
                        <div class="search-bar">
                            <span class="icon">search</span>
                            <input type="text" placeholder="Search...">
                        </div>
                        <span class="icon">notifications</span>
                        <div class="user-profile"></div>
                    </div>
                </header>

                <h2 class="welcome-title">Welcome Back, Admin!</h2>

                <section class="stats-grid">
                    <div class="card stat-card">
                        <div class="stat-icon check-in">
                            <span class="icon">login</span>
                        </div>
                        <div class="stat-info">
                            <h3 id="stat-check-ins">12</h3>
                            <p>Today's Check-ins</p>
                        </div>
                    </div>
                    <div class="card stat-card">
                    <div class="stat-icon check-out">
                        <span class="icon">logout</span>
                    </div>
                    <div class="stat-info">
                        <h3 id="stat-check-outs">8</h3>
                        <p>Today's Check-outs</p>
                    </div>
                </div>
                <div class="card stat-card">
                    <div class="stat-icon bookings">
                        <span class="icon">event_available</span>
                    </div>
                    <div class="stat-info">
                        <h3 id="stat-new-bookings">25</h3>
                        <p>New Bookings</p>
                    </div>
                </div>
                <div class="card stat-card">
                    <div class="stat-icon clean">
                        <span class="icon">cleaning_services</span>
                    </div>
                    <div class="stat-info">
                        <h3 id="stat-rooms-clean">5</h3>
                        <p>Rooms to Clean</p>
                    </div>
                </div>
            </section>

            <section class="main-grid">
                
                <div class="card">
                    <h3>Room Occupancy</h3>
                    <div class="occupancy-chart">
                        <div class="donut-chart">
                            <div class="chart-text">
                                <span class="percentage">75%</span>
                                <span class="label">Total Occupancy</span>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="card">
                    <h3>Recent Activity</h3>
                    <ul class="activity-list">
                        <li class="activity-item">
                            <div class="activity-icon check">
                                <span class="icon">check</span>
                            </div>
                            <div class="activity-text">
                                <p>New reservation #8435 for <strong>Jenny Josaphat</strong>.</p>
                                <span>2 minutes ago</span>
                            </div>
                        </li>
                        <li class="activity-item">
                            <div class="activity-icon user">
                                <span class="icon">person_add</span>
                            </div>
                            <div class="activity-text">
                                <p>New employee '<strong>Judith Bertrand</strong>' was added.</p>
                                <span>15 minutes ago</span>
                            </div>
                        </li>
                        <li class="activity-item">
                            <div class="activity-icon warning">
                                <span class="icon">warning</span>
                            </div>
                            <div class="activity-text">
                                <p>Stock for '<strong>Towels</strong>' is running low.</p>
                                <span>1 hour ago</span>
                            </div>
                        </li>
                        <li class="activity-item">
                            <div class="activity-icon payment">
                                <span class="icon">payments</span>
                            </div>
                            <div class="activity-text">
                                <p>Payment received from reservation #10.</p>
                                <span>3 hours ago</span>
                            </div>
                        </li>
                    </ul>
                </div>
            </section>

            <section class="card reservations-card">
                <h3>Upcoming Reservations</h3>
                <table class="reservations-table">
                    <thead>
                        <tr>
                            <th>Guest Name</th>
                            <th>Check-in</th>
                            <th>Check-out</th>
                            <th>Room Type</th>
                            <th>Status</th>
                        </tr>
                    </thead>
                    <tbody id="reservations-tbody">
                        <!--
                        <tr>
                            <td data-label="Guest Name">Robert Brown</td>
                            <td data-label="Check-in">2024-08-16</td>
                            <td data-label="Check-out">2024-08-18</td>
                            <td data-label="Room Type">Standard Room</td>
                            <td data-label="Status"><span class="status pending">Pending</span></td>
                        </tr>
                        <tr>
                            <td data-label="Guest Name">Charlie Davis</td>
                            <td data-label="Check-in">2024-08-17</td>
                            <td data-label="Check-out">2024-08-22</td>
                            <td data-label="Room Type">Family Room</td>
                            <td data-label="Status"><span class="status confirmed">Confirmed</span></td>
                        </tr>-->
                    </tbody>
                </table>
            </section>

        </main>
    </div>
        <script src="ADMIN/admin-dashboard.js"></script>
    </body>
</html>
