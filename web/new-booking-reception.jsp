<%-- 
    Document   : new-booking-reception
    Created on : Nov 3, 2025, 3:58:18 PM
    Author     : AQUARIAN
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    if (session.getAttribute("employeeId") == null || !"Receptionist".equals(session.getAttribute("role"))) {
        response.sendRedirect("index.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <title>Reception - New Booking</title>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link href="https://fonts.googleapis.com/icon?family=Material+Icons+Outlined" rel="stylesheet">
    
    <link rel="stylesheet" href="master.css"> 
    <link rel="stylesheet" href="reception-booking.css">
    
    <style>
        .form-section {
            background-color: #fff;
            padding: 24px;
            border-radius: 8px;
            box-shadow: 0 4px 12px rgba(0,0,0,0.05);
            margin-bottom: 32px;
        }
        .form-section h2 {
            margin-top: 0;
            margin-bottom: 20px;
        }
        .form-group {
            display: flex;
            flex-direction: column;
            gap: 8px;
            flex: 1;
            min-width: 200px;
            margin-bottom: 16px;
        }
        .form-group label {
            font-weight: 600;
            font-size: 0.9rem;
        }
        .form-group input, .form-group select {
            padding: 12px;
            border: 1px solid #ddd;
            border-radius: 6px;
            font-family: 'Poppins', sans-serif;
            font-size: 1rem;
        }
        .date-search-form {
            display: flex;
            gap: 16px;
            align-items: flex-end;
            flex-wrap: wrap;
        }
        .date-search-form .btn {
            height: 48px;
        }
        .date-search-form .form-group {
            margin-bottom: 0; /*supp marge anba a pou button ka aligne sou menm lign*/
        }
        
        /* Styles pour la recherche de client */
        #client-search-results {
            max-height: 200px;
            overflow-y: auto;
            border: 1px solid #ddd;
            border-top: none;
            border-radius: 0 0 6px 6px;
            margin-top: -8px;
        }
        .client-result-item {
            padding: 10px 15px;
            cursor: pointer;
            border-bottom: 1px solid #f0f0f0;
        }
        .client-result-item:hover {
            background-color: #f5f5f5;
        }
        .client-result-item:last-child {
            border-bottom: none;
        }
        #selected-client-display {
            font-weight: 600;
            color: #007BFF;
            padding: 10px;
            background-color: #f0f7ff;
            border-radius: 6px;
            margin-top: 10px;
        }
        
    </style>
</head>
<body>
    <div class="dashboard-container">
        <input type="checkbox" id="menu-toggle" class="menu-toggle-input">
        <label for="menu-toggle" class="sidebar-overlay"></label>

        <aside class="sidebar">
            <div class="sidebar-header"><span class="icon">apartment</span> Grand Hotel</div>
            <nav class="sidebar-nav">
                <ul>
                     <li><a href="RECEPTION.jsp"><span class="icon">dashboard</span> Dashboard</a></li>
                     <li><a href="Reservations-reception.jsp" class="active"><span class="icon">book_online</span> Reservations</a></li>
                     <li><a href="Rooms-reception.jsp"><span class="icon">king_bed</span> Rooms</a></li>
                     <li><a href=""><span class="icon">group</span> Guests</a></li>
                </ul>
            </nav>
            <a href="logout" class="logout-btn">Logout</a>
        </aside>

        <main class="main-content">
            <header class="main-header">
               <div class="header-left">
                    <label for="menu-toggle" class="menu-button"><span class="icon">menu</span></label>
                    <h1>New Client Booking</h1>
                </div>
                <div class="header-actions">
                    <div class="user-profile"></div>
                </div>
            </header>

            <section class="form-section">
                <h2>Step 1: Select a Client</h2>
                <div class="form-group">
                    <label for="client-search-input">Search Client (by name or username)</label>
                    <input type="text" id="client-search-input" placeholder="Start typing a client's name...">
                </div>
                <div id="client-search-results"></div>
                <div id="selected-client-display" style="display: none;"></div>
            </section>

            <section class="form-section" id="room-search-section" style="opacity: 0.5; pointer-events: none;">
                <h2>Step 2: Find Available Room</h2>
                <div class="date-search-form">
                    <div class="form-group">
                        <label for="check-in-date">Check-in Date</label>
                        <input type="date" id="check-in-date">
                    </div>
                    <div class="form-group">
                        <label for="check-out-date">Check-out Date</label>
                        <input type="date" id="check-out-date">
                    </div>
                    <button id="search-rooms-btn" class="btn btn-primary">
                        <span class="icon">search</span>
                        Search
                    </button>
                </div>
            </section>

            <section class="reservations-section">
                <h2>Available Rooms</h2>
                <div class="reservations-grid" id="available-rooms-grid">
                    <p style="text-align: center; color: #777; padding: 20px;">
                        Please select a client and search for dates to see available rooms.
                    </p>
                </div>
            </section>
            
        </main>
    </div>
    
    <script src="RECEPTION/new-booking-reception.js"></script>
</body>
</html>