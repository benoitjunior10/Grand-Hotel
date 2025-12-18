<%-- 
    Document   : new-booking
    Created on : Oct 23, 2025
    Author     : AQUARIAN
--%>

<%@page contentType="text/html" pageEncoding="UTF-8" language="java"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Client - New Booking</title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap" rel="stylesheet">
        <link href="https://fonts.googleapis.com/icon?family=Material+Icons" rel="stylesheet">
        <link rel="stylesheet" href="client.css"> 
        
        <style>
            .date-search-form {
                display: flex;
                gap: 16px;
                background-color: var(--color-white);
                padding: 24px;
                border-radius: var(--card-border-radius);
                box-shadow: var(--shadow-light);
                align-items: flex-end;
                margin-bottom: 32px;
                flex-wrap: wrap;
            }
            .form-group {
                display: flex;
                flex-direction: column;
                gap: 8px;
                flex: 1;
                min-width: 200px;
            }
            .form-group label {
                font-weight: 600;
                font-size: 0.9rem;
                color: var(--text-dark);
            }
            .form-group input {
                padding: 12px;
                border: 1px solid var(--border-color);
                border-radius: var(--border-radius);
                font-family: var(--font-family);
                font-size: 1rem;
            }
            .date-search-form .btn-primary {
                height: 48px; /* Aligner la hauteur */
            }
        </style>
    </head>
    <body>
        <%
            if (session.getAttribute("userId") == null) {
                response.sendRedirect("index.jsp");
                return;
            }
            String firstName = (String) session.getAttribute("firstName"); // [cite: 4]
            String lastName = (String) session.getAttribute("lastName");
        %>
        
        <aside class="sidebar">
            <button class="mobile-close-btn" aria-label="Fermer le menu">
                <span class="material-icons">close</span>
            </button>
            <div class="sidebar-top">
                <div class="user-profile">
                    <img src="https://placehold.co/100x100" alt="Avatar"> <%-- [cite: 5] --%>
                    <div class="user-details">
                        <h4><%= firstName %> <%= lastName %></h4>
                        <p>Welcome back</p> 
                    </div>
                </div>
                <nav class="main-nav"> 
                    <ul>
                        <li>
                            <a href="CLIENT.jsp"> 
                                <span class="material-icons">dashboard</span>
                                <span>Dashboard</span> 
                            </a>
                        </li>
                        <li>
                            <a href="Reservations-client.jsp" class="active"> 
                                <span class="material-icons">book_online</span>
                                <span>Reservations</span> 
                            </a>
                        </li>
                        <li>
                            <a href="#"> 
                                <span class="material-icons">payment</span> 
                                <span>Payments</span>
                            </a>
                        </li> 
                        <li>
                            <a href="#">
                                <span class="material-icons">person</span>
                                <span>Profile</span> 
                            </a>
                        </li>
                    </ul>
                </nav>
            </div>
            <a href="logout" class="logout-btn">Logout</a>
        </aside>
        
        <div class="overlay"></div>

        <main class="main-content">
            <header class="content-header">
                <button class="mobile-menu-toggle" aria-label="Ouvrir le menu"> 
                    <span class="material-icons">menu</span>
                </button>
                <div class="header-title">
                    <h1>New Booking</h1>
                    <p>Find and book an available room.</p> 
                </div>
            </header>

            <section class="date-search-form">
                <div class="form-group">
                    <label for="check-in-date">Check-in Date</label>
                    <input type="date" id="check-in-date">
                </div>
                <div class="form-group">
                    <label for="check-out-date">Check-out Date</label>
                    <input type="date" id="check-out-date">
                </div>
                <button id="search-rooms-btn" class="btn btn-primary">
                    <span class="material-icons">search</span>
                    Search
                </button>
            </section>

            <section class_name="reservations-section">
                <h2>Available Rooms</h2>
               
                <div class="reservations-grid" id="available-rooms-grid">
                    <p style="text-align: center; color: var(--text-light); padding: 20px;">
                        Please select your dates and click search to find available rooms.
                    </p>
                </div>
            </section>
            
        </main>
        
        <script>
            document.addEventListener('DOMContentLoaded', () => {
                const menuToggle = document.querySelector('.mobile-menu-toggle'); // [cite: 31]
                const closeBtn = document.querySelector('.mobile-close-btn');
                const sidebar = document.querySelector('.sidebar');
                const overlay = document.querySelector('.overlay');

                const closeMenu = () => {
                    sidebar.classList.remove('open'); // [cite: 32]
                    overlay.classList.remove('open');
                };

                menuToggle.addEventListener('click', () => {
                    sidebar.classList.add('open');
                    overlay.classList.add('open'); // [cite: 33]
                });

                closeBtn.addEventListener('click', closeMenu);
                overlay.addEventListener('click', closeMenu);
            });
        </script>
        
        <script src="CLIENT/new-booking.js"></script>
        
    </body>
</html>