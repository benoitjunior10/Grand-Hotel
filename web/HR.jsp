<%-- 
    Document   : HR
    Created on : Nov 4, 2025, 7:35:07 PM
    Author     : AQUARIAN
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    if (session.getAttribute("employeeId") == null || !"RH".equals(session.getAttribute("role"))) {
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
        <title>Tableau de Bord RH - Grand Hotel</title>
        <link href="adm.css" rel="stylesheet">
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap" rel="stylesheet">
        <link href="https://fonts.googleapis.com/icon?family=Material+Icons+Outlined" rel="stylesheet">
        
        <style>
            /* (Vous pouvez copier les styles internes de adm.css ou ADMIN.jsp ici si nécessaire) */
            /* Pour cet exemple, nous supposons que master.css contient tout */
            .stats-grid {
                display: grid;
                grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
                gap: 20px;
                margin-bottom: 30px;
            }
            .stat-card { padding: 20px; display: flex; align-items: center; gap: 20px; }
            .stat-icon { font-size: 32px; padding: 15px; border-radius: 50%; color: var(--color-white); }
            
            /* --- NOUVEAUX STYLES AJOUTÉS --- */
            /* Styles de couleur pour les icônes de stats (inspirés de ADMIN.jsp) */
            .stat-icon.employees { background-color: var(--color-blue-light); color: var(--color-blue-icon); }
            .stat-icon.active { background-color: var(--color-green-light); color: var(--color-green); }
            .stat-icon.inactive { background-color: var(--color-gray-light); color: var(--color-gray); }
            .stat-icon.new-hires { background-color: var(--color-orange-light); color: var(--color-orange); }
            /* --- FIN DES NOUVEAUX STYLES --- */
            .stat-info h3 { font-size: 28px; margin: 0; }
            .stat-info p { font-size: 14px; color: var(--color-text-light); margin: 0; }
            
            .main-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 30px; }
            .donut-chart {
                width: 180px; height: 180px; border-radius: 50%;
                background: conic-gradient(var(--color-green) 0% 80%, var(--color-red-light) 80% 100%);
                display: flex; align-items: center; justify-content: center;
                margin: 20px auto; position: relative;
            }
            .donut-chart::before {
                content: '';
                position: absolute;
                width: 140px; height: 140px;
                background: var(--color-white); border-radius: 50%;
            }
            .chart-text { position: relative; text-align: center; }
            .chart-text .percentage { font-size: 32px; font-weight: 700; display: block; color: var(--color-text); }
            .chart-text .label { font-size: 14px; color: var(--color-text-light); }
            
            .activity-list { padding: 0; }
            .activity-item { display: flex; align-items: center; gap: 15px; margin-bottom: 20px; }
            .activity-icon {
                font-size: 20px; width: 40px; height: 40px;
                display: flex; align-items: center; justify-content: center;
                border-radius: 50%;
            }
            .activity-icon.user { background-color: var(--color-blue-light); color: var(--color-blue-icon); }
            .activity-text p { margin: 0; font-weight: 500; font-size: 14px; }
            .activity-text span { font-size: 12px; color: var(--color-text-light); }
            
            @media (max-width: 992px) { .main-grid { grid-template-columns: 1fr; } }
        </style>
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
                        <li><a href="HR.jsp" class="active"><span class="icon">dashboard</span> Dashboard</a></li>
                        <li><a href="Employees-hr.jsp"><span class="icon">badge</span> Employees</a></li>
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
                        <h1>Dashboard RH</h1>
                    </div>
                
                    <div class="header-actions">
                        <div class="search-bar">
                            <span class="icon">search</span>
                            <input type="text" placeholder="Search...">
                        </div>
                        <span class="icon">notifications</span>
                        <div class="user-profile"></div>
                    </div>
                </header>

                <h2 class="welcome-title">Welcome Back, HR Manager <%= firstName %> <%= lastName %>!</h2>

                <section class="stats-grid">
                    <div class="card stat-card">
                        <div class="stat-icon employees">
                            <span class="icon">group</span>
                        </div>
                        <div class="stat-info">
                            <h3 id="stat-total-employees">...</h3>
                            <p>Total Employees</p>
                        </div>
                    </div>
                    <div class="card stat-card">
                        <div class="stat-icon active">
                            <span class="icon">how_to_reg</span>
                        </div>
                        <div class="stat-info">
                            <h3 id="stat-active-employees">...</h3>
                            <p>Active Employees</p>
                        </div>
                    </div>
                    <div class="card stat-card">
                        <div class="stat-icon inactive">
                            <span class="icon">person_off</span>
                        </div>
                        <div class="stat-info">
                            <h3 id="stat-inactive-employees">...</h3>
                            <p>Inactive Employees</p>
                        </div>
                    </div>
                    <div class="card stat-card">
                        <div class="stat-icon new-hires">
                            <span class="icon">person_add</span>
                        </div>
                        <div class="stat-info">
                            <h3 id="stat-new-hires">...</h3>
                            <p>New Hires (30d)</p>
                        </div>
                    </div>
                </section>

                <section class="main-grid">
                    
                    <div class="card">
                        <h3>Employee Status</h3>
                        <div class="donut-chart" id="status-donut-chart">
                            <div class="chart-text">
                                <span class="percentage" id="status-percentage">...%</span>
                                <span class="label" id="status-label">Active</span>
                            </div>
                        </div>
                    </div>

                    <div class="card">
                        <h3>Recent Hires</h3>
                        <ul class="activity-list" id="recent-hires-list">
                            <li class="activity-item">
                                <div class="activity-text">
                                    <p>Loading...</p>
                                </div>
                            </li>
                        </ul>
                    </div>
                </section>
            </main>
        </div>
        
         <script src="HR/hr-dashboard.js"></script>
    </body>
</html>