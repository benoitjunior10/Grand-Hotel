/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

document.addEventListener('DOMContentLoaded', () => {
    const tbody = document.getElementById('employees-tbody');
    const searchInput = document.getElementById('employee-search-input');

    function getStatusClass(status) {
        if (!status) return 'inactive';
        const lowerStatus = status.toLowerCase().trim();
        if (lowerStatus === 'active') return 'active';
        if (lowerStatus === 'inactive') return 'inactive';
        return 'inactive'; // Fallback
    }

    async function loadEmployees(searchTerm = '') {
        tbody.innerHTML = '<tr><td colspan="5">Loading employees...</td></tr>';
        
        try {
            const params = new URLSearchParams();
            if (searchTerm) {
                params.append('search', searchTerm);
            }
            
            const response = await fetch(`employees?${params.toString()}`);
            
            if (!response.ok) {
                throw new Error(`HTTP Error: ${response.status}`);
            }
            
            const employees = await response.json();
            tbody.innerHTML = ''; 
            
            if (employees.length === 0) {
                tbody.innerHTML = '<tr><td colspan="5">No employees found.</td></tr>';
                return;
            }

            employees.forEach(employee => {
                const tr = document.createElement('tr');
                const randomAvatarId = Math.floor(Math.random() * 70) + 1;
                const statusClass = getStatusClass(employee.status);

                tr.innerHTML = `
                    <td data-label="Name">
                        <div class="table-avatar">
                            <img src="https://i.pravatar.cc/40?img=${randomAvatarId}" alt="${employee.name}">
                            <span>${employee.name}</span>
                        </div>
                    </td>
                    <td data-label="Email">${employee.email}</td>
                    <td data-label="Role">${employee.role}</td>
                    <td data-label="Status"><span class="status ${statusClass}">${employee.status}</span></td>
                    <td data-label="Actions">
                        <div class="table-actions">
                            <button class="btn-icon btn-edit" title="Edit" data-id="${employee.id}">
                                <span class="icon">edit</span>
                            </button>
                            <button class="btn-icon delete btn-delete" title="Delete" data-id="${employee.id}" data-status="${employee.status}">
                                <span class="icon">delete</span>
                            </button>
                        </div>
                    </td>
                `;
                tbody.appendChild(tr);
            });

        } catch (error) {
            console.error('Failed to load employees:', error);
            tbody.innerHTML = '<tr><td colspan="5">Could not load data. Check console for errors.</td></tr>';
        }
    }

    // Gestion des clics sur les boutons

    tbody.addEventListener('click', (event) => {
        const button = event.target.closest('button');

        if (!button) return; // Pas un clic sur un bouton

        if (button.classList.contains('btn-edit')) {
            handleEdit(button.dataset.id);
        } else if (button.classList.contains('btn-delete')) {
            handleDelete(button.dataset.id, button.dataset.status);
        }
    });

    /**
     * Redirige vers la page d'édition
     */
    function handleEdit(id) {
        window.location.href = `edit-employee-hr.jsp?id=${id}`;
    }

    /**
     * Gère la suppression d'un employé
     */
    async function handleDelete(id, status) {
        if (status.toLowerCase() !== 'inactive') {
            alert('Error: Only employees with "inactive" status can be deleted.');
            return;
        }

        // Confirmation
        if (confirm(`Are you sure you want to delete this employee (ID: ${id})? This action cannot be undone.`)) {
            try {
                // Envoi de la requête DELETE au nouveau servlet
                const response = await fetch(`employee?id=${id}`, {
                    method: 'DELETE'
                });

                if (response.ok) {
                    alert('Employee deleted successfully.');
                    loadEmployees(searchInput.value); // Recharger la liste
                } else {
                    // Gérer les erreurs (ex: 403 Forbidden si le statut a changé)
                    const errorData = await response.json();
                    alert(`Failed to delete employee: ${errorData.message}`);
                }
            } catch (error) {
                console.error('Error during deletion:', error);
                alert('An error occurred. Please check the console and try again.');
            }
        }
    }

    searchInput.addEventListener('input', () => {
        loadEmployees(searchInput.value);
    });

    // Chargement initial
    loadEmployees();
});

