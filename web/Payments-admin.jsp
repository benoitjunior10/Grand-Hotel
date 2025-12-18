<%-- 
    Document   : Payments-admin
    Created on : Nov 7, 2025, 8:04:57 PM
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
        <title>Payments - Admin Panel</title>
    
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap" rel="stylesheet">
        <link href="https://fonts.googleapis.com/icon?family=Material+Icons+Outlined" rel="stylesheet">
        <link rel="stylesheet" href="master.css">
        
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
                        <li><a href="ADMIN.jsp"><span class="icon">dashboard</span> Dashboard</a></li>
                        
                        <li><a href="Employees-admin.jsp"><span class="icon">badge</span> Employees</a></li>
                        <li><a href="stock-admin.jsp"><span class="icon">inventory_2</span> Stock</a></li>
                        <li><a href="Reservations-admin.jsp"><span class="icon">book_online</span> Reservations</a></li>
                        <li><a href="Payments-admin.jsp" class="active"><span class="icon">payment</span><span>Payments</span></a></li>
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
                        <h1>Payments</h1>
                    </div>
          
                    <div class="header-actions">
                        <div class="search-bar">
                            <span class="icon">search</span>
                            <input type="text" id="payment-search-input" placeholder="Search (Order ID, Name, Status)...">
    
                        </div>
                        <span class="icon">notifications</span>
                        <div class="user-profile"></div>
                    </div>
          
               </header>

                <section class="card">
                
                    <div class="card-header">
                        <h3>All Payments</h3>
                        </div>

            
                <div class="data-table-container">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Order ID</th>
                                <th>Name</th>
                                <th>Payment Date</th>
                                <th>Amount</th>
                                <th>Status</th>
                            </tr>
                        </thead>
                        <tbody id="payments-tbody">
                            </tbody>
                    </table>
                </div>

            </section>

        </main>
    </div>
        <script src="ADMIN/payment-admin.js"></script>
    </body>
</html>