<%-- 
    Document   : add-user
    Created on : Nov 7, 2025, 5:19:40 PM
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
    <title>Add User - Admin Panel</title>
    
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link href="https://fonts.googleapis.com/icon?family=Material+Icons+Outlined" rel="stylesheet">
    <link rel="stylesheet" href="master.css"> 
    
    <style>
        .form-group {
            margin-bottom: 20px;
        }
        .form-group label {
            display: block;
            font-weight: 500;
            margin-bottom: 8px;
            color: var(--color-text-light);
        }
        .form-group input,
        .form-group select {
            width: 100%;
            padding: 12px 15px;
            border: 1px solid var(--color-border);
            border-radius: 8px;
            font-family: 'Poppins', sans-serif;
            font-size: 14px;
            background-color: var(--color-white);
            box-sizing: border-box; /* Assure que le padding n'affecte pas la largeur */
        }
        .form-actions {
            display: flex;
            gap: 15px;
            margin-top: 25px;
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
                    <li><a href="ADMIN.jsp"><span class="icon">dashboard</span> Dashboard</a></li>
                    <li><a href="Employees-admin.jsp"><span class="icon">badge</span> Employees</a></li> 
                    <li><a href="stock-admin.jsp"><span class="icon">inventory_2</span> Stock</a></li>
                    <li><a href="Reservations-admin.jsp"><span class="icon">book_online</span> Reservations</a></li>
                    <li><a href="Users-admin.jsp" class="active"><span class="icon">group</span> Users</a></li> 
                    <li><a href="Rooms-admin.jsp"><span class="icon">king_bed</span> Rooms</a></li>
                </ul>
            </nav>
            <a href="logout" class="logout-btn">Logout</a> 
        </aside>

        <main class="main-content">
            <header class="main-header">
                <div class="header-left">
                    <label for="menu-toggle" class="menu-button"><span class="icon">menu</span></label> 
                    <h1>Add New User</h1>
                </div>
                <div class="header-actions">
                    <a href="Users-admin.jsp" class="btn btn-secondary"><span class="icon">arrow_back</span> Back to List</a>
                </div>
            </header>

            <section class="card">
                <div class="card-header">
                    <h3>New User Details</h3>
                </div>

                <form id="add-user-form">
                    
                    <div class="form-group">
                        <label for="username">Username</label>
                        <input type="text" id="username" name="username" required>
                    </div>
                    
                    <div class="form-group">
                        <label for="password">Password</label>
                        <input type="password" id="password" name="password" required>
                    </div>
                    
                    <div class="form-group">
                        <label for="first-name">First Name</label>
                        <input type="text" id="first-name" name="first_name">
                    </div>
                    
                    <div class="form-group">
                        <label for="last-name">Last Name</label>
                        <input type="text" id="last-name" name="last_name">
                    </div>
                    
                    <div class="form-group">
                        <label for="email">Email</label>
                        <input type="email" id="email" name="email" required>
                    </div>
                    
                    <div class="form-group">
                        <label for="phone">Phone</label>
                        <input type="tel" id="phone" name="phone" required>
                    </div>
                    
                    <div class="form-group">
                        <label for="role">Role (User Type)</label>
                        <select id="role" name="role" required>
                            <option value="Client">Client</option>
                            <option value="Admin">Admin</option>
                        </select>
                    </div>

                    <div class="form-actions">
                        <button type="submit" class="btn btn-primary"><span class="icon">save</span> Create User</button>
                    </div>
                </form>
            </section>
        </main>
    </div>
    
    <script src="ADMIN/add-user.js"></script>
</body>
</html>