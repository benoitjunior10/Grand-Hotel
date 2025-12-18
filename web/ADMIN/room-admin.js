/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

document.addEventListener('DOMContentLoaded', () => {
    const tbody = document.getElementById('rooms-tbody');
    const searchInput = document.getElementById('room-search-input');

    // Formatteur de devise
    const priceFormatter = new Intl.NumberFormat('fr-HT', {
        style: 'currency',
        currency: 'HTG'
    });

    function getStatusClass(status) {
        if (!status) return 'inactive';
        const lowerStatus = status.toLowerCase().trim();
        if (lowerStatus.includes('available')) return 'available';
        if (lowerStatus.includes('occupied')) return 'occupied';
        if (lowerStatus.includes('maintenance')) return 'maintenance';
        return 'inactive'; 
    }

    async function loadRooms(searchTerm = '') {
        tbody.innerHTML = '<tr><td colspan="5">Loading rooms...</td></tr>';
        
        try {
            const params = new URLSearchParams();
            if (searchTerm) {
                params.append('search', searchTerm);
            }
            
//            const response = await fetch(`http://localhost:8080/rooms?${params.toString()}`);
              const response = await fetch(`rooms?${params.toString()}`);
            
            if (!response.ok) {
                throw new Error(`HTTP Error: ${response.status}`);
            }
            
            const rooms = await response.json();
            tbody.innerHTML = ''; 
            
            if (rooms.length === 0) {
                tbody.innerHTML = '<tr><td colspan="5">No rooms found.</td></tr>';
                return;
            }

            rooms.forEach(room => {
                const tr = document.createElement('tr');
                const statusClass = getStatusClass(room.status);
                const formattedPrice = priceFormatter.format(room.price);

                // AJOUT : Ajout des classes (btn-status, btn-edit, btn-delete) et des attributs data-
                tr.innerHTML = `
                    <td data-label="Room Number">${room.number}</td>
                    <td data-label="Room Type">${room.type}</td>
                    <td data-label="Price">${formattedPrice}</td>
                    <td data-label="Status"><span class="status ${statusClass}">${room.status}</span></td>
                    <td data-label="Actions">
                        <div class="table-actions">
                            <button class="btn-icon btn-status" title="Set Status" data-id="${room.id}" data-status="${room.status}">
                                <span class="icon">task_alt</span>
                            </button>
                            <button class="btn-icon btn-edit" title="Edit" data-id="${room.id}">
                                <span class="icon">edit</span>
                            </button>
                            <button class="btn-icon delete btn-delete" title="Delete" data-id="${room.id}" data-status="${room.status}">
                                <span class="icon">delete</span>
                            </button>
                        </div>
                    </td>
                `;
                tbody.appendChild(tr);
            });

        } catch (error) {
            console.error('Failed to load rooms:', error);
            tbody.innerHTML = '<tr><td colspan="5">Could not load data. Check console for errors.</td></tr>';
        }
    }

    // Gestion des clics sur les boutons

    tbody.addEventListener('click', (event) => {
        const button = event.target.closest('button');
        if (!button) return;

        const id = button.dataset.id;
        const status = button.dataset.status;

        if (button.classList.contains('btn-status')) {
            handleStatus(id, status);
        } else if (button.classList.contains('btn-edit')) {
            handleEdit(id);
        } else if (button.classList.contains('btn-delete')) {
            handleDelete(id, status);
        }
    });

    /**
     * Redirige vers la page d'édition
     */
    function handleEdit(id) {
        window.location.href = `edit-room.jsp?id=${id}`;
    }

    /**
     * Gère le changement de statut rapide
     */
    async function handleStatus(id, currentStatus) {
        const validStatuses = ['Available', 'Occupied', 'Maintenance'];
        // Filtre le statut actuel des options
        const otherStatuses = validStatuses.filter(s => s.toLowerCase() !== currentStatus.toLowerCase());
        
        const newStatus = prompt(`Set new status for room (ID: ${id}):\nAvailable options: ${otherStatuses.join(', ')}`, otherStatuses[0]);

        if (!newStatus) return; // L'utilisateur a annulé

        if (!validStatuses.map(s => s.toLowerCase()).includes(newStatus.toLowerCase())) {
            alert(`Invalid status: "${newStatus}". Please use one of ${validStatuses.join(', ')}.`);
            return;
        }

        try {
            // Envoi d'une requête PUT au nouveau servlet
            const response = await fetch(`room`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: new URLSearchParams({ id: id, status: newStatus })
            });

            if (response.ok) {
                alert('Status updated successfully.');
                loadRooms(searchInput.value); // Recharger la liste
            } else {
                const errorData = await response.json();
                alert(`Failed to update status: ${errorData.message}`);
            }
        } catch (error) {
            console.error('Error during status update:', error);
            alert('An error occurred. Please check the console.');
        }
    }

    /**
     * Gère la suppression d'une chambre
     */
    async function handleDelete(id, status) {
        //Ne pas supprimer une chambre occupee
        if (status.toLowerCase() === 'occupied') {
            alert('Error: Cannot delete an "Occupied" room.');
            return;
        }

        // Confirmation
        if (confirm(`Are you sure you want to delete this room (ID: ${id})? This action cannot be undone.`)) {
            try {
                // Envoi de la requête DELETE au nouveau servlet
                const response = await fetch(`room?id=${id}`, {
                    method: 'DELETE'
                });

                if (response.ok) {
                    alert('Room deleted successfully.');
                    loadRooms(searchInput.value); // Recharger la liste
                } else {
                    const errorData = await response.json();
                    alert(`Failed to delete room: ${errorData.message}`);
                }
            } catch (error) {
                console.error('Error during deletion:', error);
                alert('An error occurred. Please check the console and try again.');
            }
        }
    }

    searchInput.addEventListener('input', () => {
        loadRooms(searchInput.value);
    });

    // Chargement initial
    loadRooms();
});
