/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

document.addEventListener('DOMContentLoaded', () => {
            
    const tbody = document.getElementById('reservations-tbody');
    const filterBtn = document.getElementById('filter-btn');
    const checkinInput = document.getElementById('checkin-date');
    const checkoutInput = document.getElementById('checkout-date');
    const statusInput = document.getElementById('status-filter');
    const searchInput = document.getElementById('reservation-search-input'); 

    // Fonction principale pour charger les réservations
    async function loadReservations() {
        
        const params = new URLSearchParams();
        
        if (checkinInput.value) {
            params.append('checkin', checkinInput.value);
        }
        if (checkoutInput.value) {
            params.append('checkout', checkoutInput.value);
        }
        if (statusInput.value) {
            params.append('status', statusInput.value);
        }
        if (searchInput.value) {
            params.append('search', searchInput.value);
        }
        
        const queryParams = params.toString() ? `?${params.toString()}` : '';
        tbody.innerHTML = '<tr><td colspan="7">Chargement des données...</td></tr>';
        
        try {
            const response = await fetch(`reservations${queryParams}`); 
            
            if (!response.ok) {
                throw new Error(`Erreur HTTP: ${response.status}`);
            }
            
            const reservations = await response.json();
            tbody.innerHTML = '';
            
            if (reservations.length === 0) {
                tbody.innerHTML = '<tr><td colspan="7">Aucune réservation trouvée.</td></tr>';
                return;
            }

            reservations.forEach(res => {
                const tr = document.createElement('tr');
                
                let statusText = res.status; // Le texte par defaut est le statut de la BDD
                let statusClass = res.status.toLowerCase(); // La classe CSS
              
                // Logique pour afficher "In Progress" si la reservation est confirmee et en cours
                if (statusClass === 'confirmed') {
                    const today = new Date();
                    // Pour comparer uniquement les dates sans l'heure
                    today.setHours(0, 0, 0, 0); 
                    const checkinDate = new Date(res.checkin);
                    checkinDate.setHours(0, 0, 0, 0); 
                    const checkoutDate = new Date(res.checkout);
                    checkoutDate.setHours(0, 0, 0, 0); 

                    
                    if (today >= checkinDate && today < checkoutDate) {
                        statusText = 'In Progress'; // Nouveau texte d'affichage
                        // On garde statusClass = 'confirmed' pour conserver le style vert.
                    }
                }
                
                let actionsHtml = `
                    <button class="btn-icon btn-view" title="View" data-id="${res.id}"><span class="icon">visibility</span></button>
                    <button class="btn-icon btn-edit" title="Edit" data-id="${res.id}"><span class="icon">edit</span></button>
                `;

                if (res.status.toLowerCase() === 'pending') {
                    actionsHtml += `
                        <button class="btn-icon btn-confirm" title="Confirm" data-id="${res.id}">
                            <span class="icon">check_circle</span>
                        </button>
                        <button class="btn-icon delete btn-cancel" title="Cancel" data-id="${res.id}">
                            <span class="icon">cancel</span>
                        </button>
                    `;
                } else if (res.status.toLowerCase() === 'confirmed') {
                    actionsHtml += `
                        <button class="btn-icon btn-completed" title="Set Completed / Check In" data-id="${res.id}">
                            <span class="icon">task_alt</span>
                        </button>
                        <button class="btn-icon delete btn-cancel" title="Cancel" data-id="${res.id}">
                            <span class="icon">cancel</span>
                        </button>
                    `;
                } else if (res.status.toLowerCase() === 'occupied') {
                     actionsHtml += `
                        <button class="btn-icon btn-checkout" title="Check Out" data-id="${res.id}">
                            <span class="icon">logout</span>
                        </button>
                    `;
                }

                tr.innerHTML = `
                    <td data-label="Booking ID">${res.id}</td>
                    <td data-label="Guest Name">${res.guestName}</td>
                    <td data-label="Check-in">${res.checkin}</td>
                    <td data-label="Check-out">${res.checkout}</td>
                    <td data-label="Room">${res.room}</td>
                    <td data-label="Status"><span class="status ${statusClass}">${statusText}</span></td>
                    <td data-label="Actions">
                        <div class="table-actions">
                            ${actionsHtml}
                        </div>
                    </td>
                `;
                tbody.appendChild(tr);
            });

        } catch (error) {
            console.error('Erreur lors du chargement des réservations:', error);
            tbody.innerHTML = `<tr><td colspan="7">Impossible de charger les données. Vérifiez la console.</td></tr>`;
        }
    }

    // Événement pour le bouton "Filter"
    filterBtn.addEventListener('click', () => {
        loadReservations();
    });

    // Pour la recherche (bar de recherche la)
    searchInput.addEventListener('input', () => {
        loadReservations();
    });

    // Gestion des clics sur les boutons 
    
    tbody.addEventListener('click', (event) => {
        const button = event.target.closest('button');
        if (!button) return;

        const id = button.dataset.id;
        const status = button.dataset.status;

        if (button.classList.contains('btn-edit')) {
            handleEdit(id);
        } else if (button.classList.contains('btn-view')) {
            // Logique pour voir les détails (à implémenter si besoin)
//            alert(`Affichage des détails pour la réservation ${id} (non implémenté).`);
        } else if (button.classList.contains('btn-confirm')) {
            updateReservationStatus(id, 'Confirmed', 'Confirm');
        } else if (button.classList.contains('btn-cancel')) {
            updateReservationStatus(id, 'Cancelled', 'Cancel');
        } else if (button.classList.contains('btn-completed')) {
            updateReservationStatus(id, 'Completed', 'Set Completed'); // Ou 'Occupied' selon votre flux
        } else if (button.classList.contains('btn-checkout')) {
            updateReservationStatus(id, 'Completed', 'Check Out');
        }
    });

    /**
     * Redirige vers la page d'édition
     */
    function handleEdit(id) {
        window.location.href = `edit-reservation.jsp?id=${id}`;
    }

    /*
     * Gere la mise a jour rapide du statut (Confirm, Cancel, Check-out, etc.)
     */
    async function updateReservationStatus(id, newStatus, actionName) {
        
        // Confirmation utilisateur
        if (!confirm(`Are you sure you want to ${actionName} reservation (ID: ${id})?`)) {
            return;
        }

        try {
            // Utilise la méthode PUT du servlet ReservationAServlet
            const response = await fetch(`reservation?id=${id}&status=${newStatus}`, { 
                method: 'PUT'
            });

            if (response.ok) {
                // alert(`Reservation ${actionName} successfully.`); 
                loadReservations(); // Recharger la liste pour voir le nouveau statut/boutons
            } else {
                const errorData = await response.json();
                alert(`Failed to ${actionName} reservation: ${errorData.message}`);
            }
        } catch (error) {
            console.error(`Error during ${actionName}:`, error);
            alert('An error occurred. Please check the console.');
        }
    }

    // Chargement initial des données
    loadReservations();
            
});