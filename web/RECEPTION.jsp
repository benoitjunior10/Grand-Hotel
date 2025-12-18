<%-- 
    Document   : RECEPTION
    Created on : Oct 31, 2025, 6:44:10 PM
    Author     : AQUARIAN
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    if (session.getAttribute("employeeId") == null || !"Receptionist".equals(session.getAttribute("role"))) {
        response.sendRedirect("index.jsp");
        return;
    }
    String firstName = (String) session.getAttribute("firstName");
    String lastName = (String) session.getAttribute("lastName");
%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Reception Dashboard - Grand Hotel</title>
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
                        <li><a href="RECEPTION.jsp" class="active"><span class="icon">dashboard</span> Dashboard</a></li>
                        <li><a href="Reservations-reception.jsp"><span class="icon">book_online</span> Reservations</a></li>
                        <li><a href="Payments-reception.jsp"><span class="icon">payment</span><span>Payments</span></a></li>
                        <li><a href="Rooms-reception.jsp"><span class="icon">king_bed</span> Rooms</a></li>
                        <li><a href="Users-reception.jsp"><span class="icon">group</span> Users</a></li>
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
                        <h1>Reception Dashboard</h1>
                    </div>
                
                    <div class="header-actions">
                        <div class="search-bar">
                            <span class="icon">search</span>
                            <input type="text" placeholder="Search guests...">
                        </div>
                        <div class="user-profile"></div>
                    </div>
                </header>

                <h2 class="welcome-title">Welcome Back, Receptionist <%= firstName %> <%= lastName %>!</h2>

                <section class="stats-grid">
                    <div class="card stat-card">
                        <div class="stat-icon check-in">
                            <span class="icon">login</span>
                        </div>
                        <div class="stat-info">
                            <h3 id="stat-check-ins">...</h3>
                            <p>Today's Arrivals</p>
                        </div>
                    </div>
                    <div class="card stat-card">
                        <div class="stat-icon check-out">
                            <span class="icon">logout</span>
                        </div>
                        <div class="stat-info">
                            <h3 id="stat-check-outs">...</h3>
                            <p>Today's Departures</p>
                        </div>
                    </div>
                    <div class="card stat-card">
                        <div class="stat-icon bookings"> <%-- Re-using style from adm.css --%>
                            <span class="icon">meeting_room</span>
                        </div>
                        <div class="stat-info">
                            <h3 id="stat-rooms-available">...</h3>
                            <p>Available Rooms</p>
                        </div>
                    </div>
                    <div class="card stat-card">
                        <div class="stat-icon clean">
                            <span class="icon">cleaning_services</span>
                        </div>
                        <div class="stat-info">
                            <h3 id="stat-rooms-clean">...</h3>
                            <p>Rooms to Clean</p>
                        </div>
                    </div>
                </section>

                <%-- Main grid is now Arrivals + Occupancy, not Activity --%>
                <section class="main-grid">
                
                    <div class="card reservations-card">
                        <h3>Today's Arrivals</h3>
                        <table class="reservations-table">
                            <thead>
                                <tr>
                                    <th>Name</th>
                                    <th>Check-in</th>
                                    <th>Room Type</th>
                                    <th>Status</th>
                                </tr>
                            </thead>
                            <tbody id="arrivals-tbody">
                                </tbody>
                        </table>
                    </div>

                    <div class="card">
                        <h3>Room Occupancy</h3>
                        <div class="occupancy-chart">
                            <div class="donut-chart">
                                <div class="chart-text">
                                    <span class="percentage" id="occupancy-percentage">...%</span>
                                    <span class="label" id="occupancy-label">... / ... Rooms</span>
                                </div>
                            </div>
                        </div>
                    </div>
                </section>

                <%-- A new section for departures --%>
                <section class="card reservations-card">
                    <h3>Today's Departures</h3>
                    <table class="reservations-table">
                        <thead>
                            <tr>
                                <th>Guest Name</th>
                                <th>Check-out</th>
                                <th>Room Type</th>
                                <th>Status</th>
                            </tr>
                        </thead>
                        <tbody id="departures-tbody">
                            </tbody>
                    </table>
                </section>

            </main>
        </div>
        <script src="RECEPTION/reception-dashboard.js"></script>
    </body>
</html>