<%-- 
    Document   : newjsp
    Created on : Oct 18, 2025, 9:31:09 AM
    Author     : AQUARIAN
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Dashboard - Client</title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap" rel="stylesheet">
        <link href="https://fonts.googleapis.com/icon?family=Material+Icons" rel="stylesheet">
        <link rel="stylesheet" href="Chatbot/chat.css">
        <link rel="stylesheet" href="client.css">
    </head>
    <body>
        <%
            // Rediriger vers la page de connexion si aucune session n'est active
            if (session.getAttribute("userId") == null || !"Client".equals(session.getAttribute("userType"))) {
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
                        <h4><%= firstName %> <%= lastName %></h4>
                        <p>Welcome back</p>
                    </div>
                </div>
    
                <nav class="main-nav">
                    <ul>
                        <li>
                            <a href="CLIENT.jsp" class="active">
                                <span class="material-icons">dashboard</span>
                                <span>Dashboard</span>
                            </a>
                        </li>
                        <li>
                            <a href="Reservations-client.jsp">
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
                    <h1>Your Reservations</h1>
                    <p>View your upcoming and past stays.</p>
                </div>
            </header>

            <section class="reservations-section">
                <h2>Upcoming</h2>
                <div class="reservations-grid" id="upcoming-grid">
<!--                    <article class="reservation-card">
                        <div class="card-header">
                            <h3>King Suite</h3>
                            <span class="status-badge status-confirmed">Confirmed</span>
                        </div>
                        <p class="room_number">#360</p> <p class="date">
                            <span class="material-icons">calendar_today</span>
                            Dec 24 - 27, 2024
                        </p>
                        <a href="#" class="btn btn-secondary">View Details</a>
                    </article>

                    <article class="reservation-card">
                        <div class="card-header">
                            <h3>Deluxe Double Room</h3>
                            <span class="status-badge status-pending">Pending</span>
                        </div>
                        <p class="room_number">#5</p> <p class="date">
                            <span class="material-icons">calendar_today</span>
                            Nov 15 - 18, 2024
                        </p>
                        <a href="#" class="btn btn-secondary">View Details</a>
                    </article>-->
                </div>
            </section>
            <!-- Bouton flottant -->
            <button class="chat-btn" id="chat-btn">💬</button>

            <!-- Chatbox -->
            <div class="chatbox" id="chatbox">
                <div class="chat-header">Grand Hotel chat</div>
                <div class="chat-body" id="chat-body">
                    <div class="message">Salut 👋 Comment puis-je t’aider ?</div>
                </div>
                <div class="chat-input">
                    <input type="text" id="msg-input" placeholder="Écris ton message...">
                    <button id="send-btn">Envoyer</button>
                </div>
            </div>

            <section class="reservations-section">
                <h2>Past</h2>
                <div class="reservations-list" id="past-list">
                    <!--     
                    <article class="reservation-item">
                        <img src="https://placehold.co/120x120/EBF5FF/808080?text=Hotel" alt="The Plaza, New York">
                        <div class="item-details">
                            <h4>City View Suite</h4>
                            <p>#20 | May 5-8, 2022</p>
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

                // Fonction pour fermer le menu
                const closeMenu = () => {
                    sidebar.classList.remove('open');
                    overlay.classList.remove('open');
                };

                // Ouvrir le menu
                menuToggle.addEventListener('click', () => {
                    sidebar.classList.add('open');
                    overlay.classList.add('open');
                });

                // Fermer avec le bouton 'X'
                closeBtn.addEventListener('click', closeMenu);

                // Fermer en cliquant sur l'overlay
                overlay.addEventListener('click', closeMenu);
            });
        </script>
        <script src="CLIENT/client-dashboard.js"></script>
        <script src="Chatbot/chat.js"></script>
    </body>
</html>
