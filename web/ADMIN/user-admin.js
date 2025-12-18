/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

document.addEventListener('DOMContentLoaded', () => {
    const tbody = document.getElementById('users-tbody');
    const searchInput = document.getElementById('user-search-input');

    async function loadUsers(searchTerm = '') {
        tbody.innerHTML = '<tr><td colspan="6">Loading users...</td></tr>';
        
        try {
            const params = new URLSearchParams();
            if (searchTerm) {
                params.append('search', searchTerm);
            }
            
            const response = await fetch(`users?${params.toString()}`);
            
            if (!response.ok) {
                throw new Error(`HTTP Error: ${response.status}`);
            }
            
            const users = await response.json();
            tbody.innerHTML = ''; 
            
            if (users.length === 0) {
                tbody.innerHTML = '<tr><td colspan="6">No users found.</td></tr>';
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
                    <td data-label="Role">${user.role}</td>
                    <td data-label="Email">${user.email}</td>
                    <td data-label="Phone">${user.phone || ''}</td>
                    <td data-label="Actions">
                        <div class="table-actions">
                            <button class="btn-icon btn-edit" title="Edit" data-id="${user.id}">
                                <span class="icon">edit</span>
                            </button>
                            <button class="btn-icon delete btn-delete" title="Delete" data-id="${user.id}">
                                <span class="icon">delete</span>
                            </button>
                        </div>
                    </td>
                `;
                tbody.appendChild(tr);
            });

        } catch (error) {
            console.error('Failed to load users:', error);
            tbody.innerHTML = '<tr><td colspan="6">Could not load data. Check console for errors.</td></tr>';
        }
    }

    // Gestion des clics sur les boutons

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
     * Redirige vers la page d'édition de l'utilisateur
     */
    function handleEdit(id) {
        window.location.href = `edit-user.jsp?id=${id}`;
    }

    /**
     * Gère la suppression d'un utilisateur
     */
    async function handleDelete(id) {
        // Confirmation
        if (confirm(`Are you sure you want to delete this user (ID: ${id})? This action cannot be undone.`)) {
            try {
                // Envoi de la requête DELETE au nouveau servlet /user
                const response = await fetch(`user?id=${id}`, {
                    method: 'DELETE'
                });

                if (response.ok) {
                    alert('User deleted successfully.');
                    loadUsers(searchInput.value); // Recharger la liste
                } else {
                    const errorData = await response.json();
                    alert(`Failed to delete user: ${errorData.message}`);
                }
            } catch (error) {
                console.error('Error during deletion:', error);
                alert('An error occurred. Please check the console and try again.');
            }
        }
    }

    // Add an event listener to the search input
    searchInput.addEventListener('input', () => {
        loadUsers(searchInput.value);
    });

    // Initial load of all non-admin users
    loadUsers();
});