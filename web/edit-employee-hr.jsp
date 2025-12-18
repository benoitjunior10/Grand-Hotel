<%-- 
    Document   : edit-employee-hr
    Created on : Nov 4, 2025, 7:44:11 PM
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
        <title>Edit Employee - HR Panel</title>
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap" rel="stylesheet">
        <link href="https://fonts.googleapis.com/icon?family=Material+Icons+Outlined" rel="stylesheet">
        <link rel="stylesheet" href="master.css">
        
        <style>
            .form-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(250px, 1fr)); gap: 20px; }
            .form-group { display: flex; flex-direction: column; }
            .form-group label { font-weight: 600; margin-bottom: 8px; font-size: 14px; }
            .form-group input, .form-group select {
                padding: 12px 15px; border: 1px solid var(--color-border);
                border-radius: 8px; font-family: 'Poppins', sans-serif; font-size: 14px;
            }
            .form-group input:focus, .form-group select:focus {
                outline: none; border-color: var(--color-primary);
                box-shadow: 0 0 0 2px var(--color-blue-light);
            }
            .form-group input[readonly] { background-color: var(--color-gray-light); cursor: not-allowed; }
            .form-actions { display: flex; gap: 15px; margin-top: 25px; justify-content: flex-end; }
        </style>
    </head>
    <body>
        <div class="dashboard-container">
        
            <input type="checkbox" id="menu-toggle" class="menu-toggle-input">
            <label for="menu-toggle" class="sidebar-overlay"></label>

            <aside class="sidebar">
                <div class="sidebar-header">
                    <span class="icon">apartment</span>
                    Grand Hotel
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
                        <h1>Edit Employee</h1>
                    </div>
                </header>

                <section class="card">
                    <div class="card-header">
                        <h3>Employee Details</h3>
                    </div>

                    <form id="edit-employee-form">
                        <input type="hidden" id="employee-id" name="id">
                        
                        <div class="form-grid">
                            <div class="form-group">
                                <label for="username">Username</label>
                                <input type="text" id="username" name="username" readonly>
                            </div>
                            <div class="form-group">
                                <label for="email">Email</label>
                                <input type="email" id="email" name="email" required>
                            </div>
                            <div class="form-group">
                                <label for="first-name">First Name</label>
                                <input type="text" id="first-name" name="first_name" required>
                            </div>
                             <div class="form-group">
                                <label for="last-name">Last Name</label>
                                <input type="text" id="last-name" name="last_name" required>
                             </div>
                            <div class="form-group">
                                <label for="phone">Phone</label>
                                <input type="tel" id="phone" name="phone">
                            </div>
                            <div class="form-group">
                                <label for="role">Role</label>
                                <select id="role" name="role" required>
                                    <option value="Manager">Manager</option>
                                    <option value="Housekeeping">Housekeeping</option>
                                    <option value="Receptionist">Receptionist</option>
                                    <option value="HR">HR</option> </select>
                            </div>
                            <div class="form-group">
                                <label for="status">Status</label>
                                <select id="status" name="status" required>
                                    <option value="active">Active</option>
                                    <option value="inactive">Inactive</option>
                                </select>
                            </div>
                        </div>

                        <div class="form-actions">
                            <a href="Employees-hr.jsp" class="btn btn-secondary">
                                Cancel
                            </a>
                            <button type="submit" class="btn btn-primary">
                                <span class="icon">save</span> Save Changes
                            </button>
                        </div>
                    </form>
                </section>
            </main>
        </div>
        
        <script src="HR/edit-employee-hr.js"></script>
    </body>
</html>
