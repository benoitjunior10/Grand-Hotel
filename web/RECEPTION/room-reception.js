/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

document.addEventListener('DOMContentLoaded', () => {
    const tbody = document.getElementById('rooms-tbody');
    const searchInput = document.getElementById('room-search-input');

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

    tbody.addEventListener('click', (event) => {
        const button = event.target.closest('button');
        if (!button) return;

        const id = button.dataset.id;
        const status = button.dataset.status;

        // Ne réagit qu'au bouton de statut
        if (button.classList.contains('btn-status')) {
            handleStatus(id, status);
        }
    });

    
    async function handleStatus(id, currentStatus) {
        const validStatuses = ['Available', 'Occupied', 'Maintenance'];
        const otherStatuses = validStatuses.filter(s => s.toLowerCase() !== currentStatus.toLowerCase());
        
        const newStatus = prompt(`Set new status for room (ID: ${id}):\nAvailable options: ${otherStatuses.join(', ')}`, otherStatuses[0]);

        if (!newStatus) return; // L'utilisateur a annulé

        if (!validStatuses.map(s => s.toLowerCase()).includes(newStatus.toLowerCase())) {
            alert(`Invalid status: "${newStatus}". Please use one of ${validStatuses.join(', ')}.`);
            return;
        }

        try {
            const response = await fetch(`room`, { // URL relative supposée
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

    // L'écouteur de recherche
    searchInput.addEventListener('input', () => {
        loadRooms(searchInput.value);
    });

    // Chargement initial
    loadRooms();
});
