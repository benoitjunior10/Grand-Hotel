<%-- 
    Document   : Employees-hr
    Created on : Nov 4, 2025, 7:42:37 PM
    Author     : AQUARIAN
--%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    if (session.getAttribute("employeeId") == null || !"RH".equals(session.getAttribute("role"))) {
        response.sendRedirect("index.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Employees - HR Panel</title>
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
                        <li><a href="HR.jsp"><span class="icon">dashboard</span> Dashboard</a></li>
                        <li><a href="Employees-hr.jsp" class="active"><span class="icon">badge</span> Employees</a></li>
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
                        <h1>Employees</h1>
                    </div>
                    <div class="header-actions">
                        <div class="search-bar">
                            <span class="icon">search</span>
                            <input type="text" id="employee-search-input" placeholder="Search...">
                        </div>
                        <span class="icon">notifications</span>
                        <div class="user-profile"></div>
                    </div>
                </header>

                <section class="card">
                    <div class="card-header">
                        <h3>All Employees</h3>
                        <a href="new-employee.jsp" class="btn btn-primary">
                            <span class="icon">add</span> Add New Employee
                        </a>
                    </div>

                    <div class="data-table-container">
                        <table class="data-table">
                            <thead>
                                <tr>
                                    <th>Name</th>
                                    <th>Email</th>
                                    <th>Role</th>
                                    <th>Status</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody id="employees-tbody">
                                </tbody>
                        </table>
                    </div>
                </section>
            </main>
        </div>
        
        <script src="HR/employee-rh.js"></script>
    </body>
</html>
