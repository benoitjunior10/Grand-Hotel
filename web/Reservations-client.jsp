<%-- 
    Document   : Reservations-client
    Created on : Oct 18, 2025, 9:42:47 AM
    Author     : AQUARIAN
--%>

<%@page contentType="text/html" pageEncoding="UTF-8" language="java"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Dashboard Client - Reservations</title> <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap" rel="stylesheet">
        <link href="https://fonts.googleapis.com/icon?family=Material+Icons" rel="stylesheet">
        <link rel="stylesheet" href="client.css">
    </head>
    <body>
        <%
            if (session.getAttribute("userId") == null) {
                response.sendRedirect("index.jsp");
                return;
            }
            String firstName = (String) session.getAttribute("firstName");
            String lastName = (String) session.getAttribute("lastName");
        %>
        <aside class="sidebar">
            <button class="mobile-close-btn" aria-label="Fermer le menu">
                <span class="material-icons">close</span>
            </button>

            <div class="sidebar-top">
                <div class="user-profile">
                    <img src="https://placehold.co/100x100" alt="Avatar de John Doe">
                    <div class="user-details">
                        <!-- <h4>John Doe</h4> -->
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
                            <a href="Payments-client.jsp"> 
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
                    <h1>All Reservations</h1>
                    <p>Search and manage all bookings.</p>
                </div>
                <a href="new-booking.jsp" id="new-booking-btn" class="btn btn-primary">
                    <span class="material-icons">add</span>
                    New Booking
                </a>
            </header>

            <section class="search-section">
                <div class="search-bar">
                    <span class="material-icons">search</span>
                    <input type="text" id="reservation-search-input" placeholder="Search by name...">
                </div>
            </section>

            <section class="reservations-section">
                <h2>All Bookings</h2>
                <div class="reservations-list" id="reservations-list">

                <!--                

                    <article class="reservation-item">
                        <img src="https://placehold.co/120x120/EBF5FF/808080?text=Hotel" alt="The Plaza, New York">
                        <div class="item-details">
                            <h4 id="room-name">City View Suite</h4>
                            <p id="room-number-and-date-reservation">#20 | May 5-8, 2022</p>
                        </div>
                        <span class="status-badge status-cancelled">Cancelled</span>
                        <a href="#" class="view-details-link">View Details</a>
                    </article>-->
                </div>
            </section>
            
            
        </main>
           <script>
            document.addEventListener('DOMContentLoaded', () => {
                const menuToggle = document.querySelector('.mobile-menu-toggle');
                const closeBtn = document.querySelector('.mobile-close-btn');
                const sidebar = document.querySelector('.sidebar');
                const overlay = document.querySelector('.overlay');

                const closeMenu = () => {
                    sidebar.classList.remove('open');
                    overlay.classList.remove('open');
                };

                menuToggle.addEventListener('click', () => {
                    sidebar.classList.add('open');
                    overlay.classList.add('open');
                });

                closeBtn.addEventListener('click', closeMenu);
                overlay.addEventListener('click', closeMenu);
            });
        </script>
        <script src="CLIENT/reservation-client.js"></script>
        
    </body>
</html>
