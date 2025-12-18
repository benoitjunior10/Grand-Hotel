/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

document.addEventListener('DOMContentLoaded', () => {
    const upcomingGrid = document.getElementById('upcoming-grid');
    const pastList = document.getElementById('past-list');

    // Formate la plage de dates
    function formatDateRange(checkInStr, checkOutStr) {
        try {
            const inDate = new Date(checkInStr + 'T00:00:00');
            const outDate = new Date(checkOutStr + 'T00:00:00');
            const inMonth = inDate.toLocaleDateString('en-US', { month: 'short' });
            const inDay = inDate.getDate();
            const outDay = outDate.getDate();
            const year = inDate.getFullYear();
            return `${inMonth} ${inDay} - ${outDay}, ${year}`;
        } catch (e) {
            return `${checkInStr} to ${checkOutStr}`;
        }
    }
    
    function getStatusClass(status) {
        if (!status) return 'pending';
        return status.toLowerCase().trim();
    }


    // Remplit la grille "Upcoming"
    function populateUpcoming(reservations) {
        if (reservations.length === 0) {
            upcomingGrid.innerHTML = '<p>No upcoming reservations found.</p>';
            return;
        }
        
        upcomingGrid.innerHTML = ''; // Vider le "Loading..."
        reservations.forEach(res => {
            const article = document.createElement('article');
            article.className = 'reservation-card';
            const statusClass = getStatusClass(res.status);
            const formattedDate = formatDateRange(res.checkIn, res.checkOut);

            article.innerHTML = `
                <div class="card-header">
                    <h3>${res.roomName}</h3>
                    <span class="status-badge status-${statusClass}">${res.status}</span>
                </div>
                <p class="room_number">#${res.roomNumber}</p>
                <p class="date">
                    <span class="material-icons">calendar_today</span>
                    ${formattedDate}
                </p>
                <a href="#" class="btn btn-secondary">View Details</a>
            `;
            upcomingGrid.appendChild(article);
        });
    }

    // Remplit la liste "Past"
    function populatePast(reservations) {
        if (reservations.length === 0) {
            pastList.innerHTML = '<p>No past reservations found.</p>';
            return;
        }
        
        pastList.innerHTML = ''; // Vider le "Loading..."
        reservations.forEach(res => {
            const article = document.createElement('article');
            article.className = 'reservation-item';
            const statusClass = getStatusClass(res.status);
            const formattedDate = formatDateRange(res.checkIn, res.checkOut);

            article.innerHTML = `
                <img src="https://placehold.co/120x120/EBF5FF/808080?text=Hotel" alt="Hotel Image">
                <div class="item-details">
                    <h4>${res.roomName}</h4>
                    <p>#${res.roomNumber} | ${formattedDate}</p>
                </div>
                <span class="status-badge status-${statusClass}">${res.status}</span>
                <a href="#" class="view-details-link">View Details</a>
            `;
            pastList.appendChild(article);
        });
    }

    // --- Fonction de chargement principale ---
    async function loadDashboard() {
        upcomingGrid.innerHTML = '<p>Loading upcoming reservations...</p>';
        pastList.innerHTML = '<p>Loading past reservations...</p>';
        
        try {
            const response = await fetch('client-dashboard');
            
            if (!response.ok) {
                if (response.status === 401) throw new Error('Authentication error');
                throw new Error(`HTTP Error: ${response.status}`);
            }
            
            const data = await response.json();
            
            // Remplir les deux sections
            populateUpcoming(data.upcoming || []);
            populatePast(data.past || []);

        } catch (error) {
            console.error('Failed to load dashboard:', error);
            upcomingGrid.innerHTML = '<p>Could not load reservations.</p>';
            pastList.innerHTML = '<p>Could not load reservations.</p>';
        }
    }

    // Lancement
    loadDashboard();
});
