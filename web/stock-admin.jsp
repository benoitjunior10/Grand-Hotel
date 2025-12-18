<%-- 
    Document   : stock-admin
    Created on : Oct 20, 2025, 12:29:25 PM
    Author     : AQUARIAN
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Stock - Admin Panel</title>
    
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
                    <li><a href="stock-admin.jsp" class="active"><span class="icon">inventory_2</span> Stock</a></li>
                    <li><a href="Reservations-admin.jsp"><span class="icon">book_online</span> Reservations</a></li>
                    <li><a href="Payments-admin.jsp"><span class="icon">payment</span><span>Payments</span></a></li>
                    <li><a href="Users-admin.jsp"><span class="icon">group</span> Users</a></li>
                    <li><a href="Rooms-admin.jsp"><span class="icon">king_bed</span> Rooms</a></li>
                </ul>
            </nav>
            <a href="" class="logout-btn">Logout</a>
        </aside>

        <main class="main-content">
            <header class="main-header">
                <div class="header-left">
                    <label for="menu-toggle" class="menu-button"><span class="icon">menu</span></label>
                    <h1>Stock</h1>
                </div>
                <div class="header-actions">
                    <div class="search-bar"><span class="icon">search</span><input type="text" placeholder="Search..."></div>
                    <span class="icon">notifications</span>
                    <div class="user-profile"></div>
                </div>
            </header>

            <section class="card">
                <div class="card-header">
                    <h3>Stock Inventory</h3>
                    <button class="btn btn-primary"><span class="icon">add</span> Add New Item</button>
                </div>

                <div class="data-table-container">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Item Name</th>
                                <th>Category</th>
                                <th>Quantity</th>
                                <th>Status</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td data-label="Item Name">Towels (Bath)</td>
                                <td data-label="Category">Linens</td>
                                <td data-label="Quantity">25</td>
                                <td data-label="Status"><span class="status low-stock">Low Stock</span></td>
                                <td data-label="Actions">
                                    <div class="table-actions">
                                        <button class="btn-icon" title="Restock"><span class="icon">add_shopping_cart</span></button>
                                        <button class="btn-icon" title="Edit"><span class="icon">edit</span></button>
                                    </div>
                                </td>
                            </tr>
                            <tr>
                                <td data-label="Item Name">Shampoo (Mini)</td>
                                <td data-label="Category">Toiletries</td>
                                <td data-label="Quantity">350</td>
                                <td data-label="Status"><span class="status available">In Stock</span></td>
                                <td data-label="Actions">
                                    <div class="table-actions">
                                        <button class="btn-icon" title="Restock"><span class="icon">add_shopping_cart</span></button>
                                        <button class="btn-icon" title="Edit"><span class="icon">edit</span></button>
                                    </div>
                                </td>
                            </tr>
                            <tr>
                                <td data-label="Item Name">Lightbulbs</td>
                                <td data-label="Category">Maintenance</td>
                                <td data-label="Quantity">120</td>
                                <td data-label="Status"><span class="status available">In Stock</span></td>
                                <td data-label="Actions">
                                    <div class="table-actions">
                                        <button class="btn-icon" title="Restock"><span class="icon">add_shopping_cart</span></button>
                                        <button class="btn-icon" title="Edit"><span class="icon">edit</span></button>
                                    </div>
                                </td>
                            </tr>
                        </tbody>
                    </table>
                </div>
            </section>
        </main>
    </div>
    </body>
</html>
