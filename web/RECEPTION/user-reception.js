/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

document.addEventListener('DOMContentLoaded', () => {
    const tbody = document.getElementById('users-tbody');
    const searchInput = document.getElementById('user-search-input');

    async function loadUsers(searchTerm = '') {
        tbody.innerHTML = '<tr><td colspan="4">Loading users...</td></tr>';
        
        try {
            const params = new URLSearchParams();
            if (searchTerm) {
                params.append('search', searchTerm);
            }
            
            // Appelle le même servlet que la page Admin
            const response = await fetch(`users?${params.toString()}`);
            
            if (!response.ok) {
                throw new Error(`HTTP Error: ${response.status}`);
            }
            
            const users = await response.json();
            tbody.innerHTML = ''; 
            
            if (users.length === 0) {
                tbody.innerHTML = '<tr><td colspan="4">No users found.</td></tr>';
                return;
            }

            users.forEach(user => {
                const tr = document.createElement('tr');
                const randomAvatarId = Math.floor(Math.random() * 70) + 1;

                tr.innerHTML = `
                    <td data-label="Name">
                        <div class="table-avatar">
                            <img src="https://i.pravatar.cc/40?img=${randomAvatarId}" alt="${user.name}">
                            <span>${user.name}</span>
                        </div>
                    </td>
                    <td data-label="Username">${user.username}</td>
                    <td data-label="Email">${user.email}</td>
                    <td data-label="Phone">${user.phone || ''}</td>
                    
                `;
                tbody.appendChild(tr);
            });

        } catch (error) {
            console.error('Failed to load users:', error);
            tbody.innerHTML = '<tr><td colspan="4">Could not load data. Check console for errors.</td></tr>';
        }
    }

    // Gestion des clics sur les boutons (identique)

    tbody.addEventListener('click', (event) => {
        const button = event.target.closest('button');

        if (!button) return; 

        if (button.classList.contains('btn-edit')) {
            handleEdit(button.dataset.id);
        } else if (button.classList.contains('btn-delete')) {
            handleDelete(button.dataset.id);
        }
    });

    /**
     * Redirige vers la page d'édition de l'utilisateur (la même page)
     */
    function handleEdit(id) {
        // Réutilise la même page d'édition
        window.location.href = `edit-user-reception.jsp?id=${id}`;
    }

    // event listener to the search input
    searchInput.addEventListener('input', () => {
        loadUsers(searchInput.value);
    });

    // Initial load of all non-admin users
    loadUsers();
});

