/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

document.addEventListener('DOMContentLoaded', () => {
    const listContainer = document.getElementById('reservations-list');
    const searchInput = document.getElementById('reservation-search-input');

    function formatDateRange(checkInStr, checkOutStr) {
        try {
            const inDate = new Date(checkInStr + 'T00:00:00');
            const outDate = new Date(checkOutStr + 'T00:00:00');

            const inMonth = inDate.toLocaleDateString('en-US', { month: 'short' });
            const inDay = inDate.getDate();
            const outDay = outDate.getDate();
            const year = inDate.getFullYear();

            // Format : Dec 24-27, 2024
            return `${inMonth} ${inDay}-${outDay}, ${year}`;
        } catch (e) {
            console.error("Error formatting date:", e);
            return `${checkInStr} to ${checkOutStr}`;
        }
    }
    
    // Fonction pour obtenir la classe CSS du statut
    function getStatusClass(status) {
        if (!status) return 'pending';
        return status.toLowerCase().trim();
    }

    async function loadReservations(searchTerm = '') {
        listContainer.innerHTML = '<p style="text-align: center; padding: 20px;">Loading reservations...</p>';
        
        try {
            const params = new URLSearchParams();
            if (searchTerm) {
                params.append('search', searchTerm);
            }
            
            const response = await fetch(`client-reservations?${params.toString()}`);

            
            if (!response.ok) {
                if (response.status === 401) {
                     listContainer.innerHTML = '<p style="text-align: center; padding: 20px;">Authentication error. Please log in again.</p>';
                     return;
                }
                throw new Error(`HTTP Error: ${response.status}`);
            }
            
            const reservations = await response.json();
            listContainer.innerHTML = ''; 
            
            if (reservations.length === 0) {
                listContainer.innerHTML = '<p style="text-align: center; padding: 20px;">No reservations found.</p>';
                return;
            }

            reservations.forEach(res => {
                const article = document.createElement('article');
                article.className = 'reservation-item';
                
                const formattedDateRange = formatDateRange(res.checkIn, res.checkOut);
                
                let displayStatus = res.status; 
                let statusClass = getStatusClass(res.status); // Classe CSS (couleur)

                // Si confirmed, verifier si c'est "In Progress"
                if (statusClass === 'confirmed') {
                    const today = new Date();
                    today.setHours(0, 0, 0, 0);
                    
                    // Ajout de l'heure pour assurer un parsing correct en date locale
                    const checkInDate = new Date(res.checkIn + 'T00:00:00');
                    const checkOutDate = new Date(res.checkOut + 'T00:00:00');

                    if (today >= checkInDate && today < checkOutDate) {
                        displayStatus = 'In Progress';
                        // On garde statusClass tel quel pour conserver la couleur verte
                    }
                }

                article.innerHTML = `
                    <img src="https://placehold.co/120x120/EBF5FF/808080?text=Hotel" alt="Hotel Image">
                    <div class="item-details">
                        <h4>${res.roomName}</h4>
                        <p>#${res.roomNumber} | ${formattedDateRange}</p>
                    </div>
                    <span class="status-badge status-${statusClass}">${displayStatus}</span>
                    <a href="#" class="view-details-link">View Details</a>
                `;
                listContainer.appendChild(article);
            });

        } catch (error) {
            console.error('Failed to load reservations:', error);
            listContainer.innerHTML = '<p style="text-align: center; padding: 20px;">Could not load reservations. Please try again later.</p>';
        }
    }

    // Ajouter un écouteur d'événement à la barre de recherche
    searchInput.addEventListener('input', () => {
        loadReservations(searchInput.value);
    });

    // Chargement initial des réservations
    loadReservations();
    
});
