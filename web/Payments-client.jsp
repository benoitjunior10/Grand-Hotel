<%-- 
    Document   : Payments-client
    Created on : Oct 30, 2025, 7:00:12 PM
    Author     : AQUARIAN
--%>

<%@page contentType="text/html" pageEncoding="UTF-8" language="java"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Dashboard Client - Payments</title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap" rel="stylesheet">
        <link href="https://fonts.googleapis.com/icon?family=Material+Icons" rel="stylesheet">
        
        <link rel="stylesheet" href="client.css">
        <script src="https://cdnjs.cloudflare.com/ajax/libs/jspdf/2.5.1/jspdf.umd.min.js"></script>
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
           
                    <img src="https://placehold.co/100x100" alt="Avatar de <%= firstName %>">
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
                            <a href="Reservations-client.jsp">
                                <span class="material-icons">book_online</span>
                                <span>Reservations</span>
                            </a>
                        </li>
                        <li>
                            <%-- This is now the active link --%>
                            <a href="Payments-client.jsp" class="active"> 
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
            <img id="hotel-logo-for-pdf" src="images/logo.png" alt="Logo de l'hôtel" style="display: none;">
            <header class="content-header">
                 <button class="mobile-menu-toggle" aria-label="Ouvrir le menu">
                    <span class="material-icons">menu</span>
                </button>
            
                <div class="header-title">
                    <h1>Pending Payments</h1>
                    <p>View and pay for your upcoming reservations.</p>
                </div>
            </header>


            <section class="reservations-section">
                <h2>Awaiting Payment</h2>
                <div class="reservations-list" id="payments-list">
                    
                </div>
            </section>
            
            <section class="reservations-section">
                <h2>Payment History</h2>
                <div class="reservations-list" id="payment-history-list">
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
        <script>
            const clientFirstName = "<%= firstName %>";
            const clientLastName = "<%= lastName %>";
        </script>
        <script src="CLIENT/payments-client.js"></script>
        
    </body>
</html>
