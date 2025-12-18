/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

document.addEventListener('DOMContentLoaded', () => {

    // Stats
    const statCheckIns = document.getElementById('stat-check-ins');
    const statCheckOuts = document.getElementById('stat-check-outs');
    const statNewBookings = document.getElementById('stat-new-bookings');
    const statRoomsClean = document.getElementById('stat-rooms-clean');
    
    // Occupancy
    const occupancyChart = document.querySelector('.donut-chart');
    const occupancyPercentage = document.querySelector('.donut-chart .percentage');
    const occupancyLabel = document.querySelector('.donut-chart .label');
    
    // Upcoming Reservations
    const upcomingTableBody = document.getElementById('reservations-tbody');

    function populateStats(stats) {
        if (stats) {
            statCheckIns.textContent = stats.todayCheckIns || 0;
            statCheckOuts.textContent = stats.todayCheckOuts || 0;
            statNewBookings.textContent = stats.newBookings || 0;
            statRoomsClean.textContent = stats.roomsToClean || 0;
        }
    }

    function populateOccupancy(occupancy) {
        if (occupancy && occupancyChart) {
            const percentage = occupancy.percentage || 0;
            const occupied = occupancy.occupied || 0;
            const total = occupancy.total || 0;

            occupancyPercentage.textContent = `${percentage}%`;
            occupancyLabel.textContent = `${occupied} / ${total} Rooms`;
            
            occupancyChart.style.background = `conic-gradient(
                var(--color-primary-dark) 0% ${percentage}%, 
                var(--color-border) ${percentage}% 100%
            )`;
        }
    }

    function populateUpcoming(reservations) {
        if (!upcomingTableBody) return;

        // Vider le contenu statique
        upcomingTableBody.innerHTML = ''; 

        if (reservations && reservations.length > 0) {
            reservations.forEach(res => {
                const statusClass = res.status ? res.status.toLowerCase() : 'pending';
                
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td data-label="Guest Name">${escapeHTML(res.guestName)}</td>
                    <td data-label="Check-in">${escapeHTML(res.checkin)}</td>
                    <td data-label="Check-out">${escapeHTML(res.checkout)}</td>
                    <td data-label="Room Type">${escapeHTML(res.room)}</td>
                    <td data-label="Status"><span class="status ${statusClass}">${escapeHTML(res.status)}</span></td>
                `;
                upcomingTableBody.appendChild(row);
            });
        } else {
            const row = document.createElement('tr');
            row.innerHTML = `<td colspan="5" style="text-align: center;">No upcoming reservations found.</td>`;
            upcomingTableBody.appendChild(row);
        }
    }

    /**
     * Fonction de chargement principale.
     */
    async function loadDashboard() {
        try {
            // Afficher un état de chargement 
            statCheckIns.textContent = '...';
            statCheckOuts.textContent = '...';
            statNewBookings.textContent = '...';
            statRoomsClean.textContent = '...';
            upcomingTableBody.innerHTML = '<tr><td colspan="5" style="text-align: center;">Loading...</td></tr>';

            const response = await fetch('admin-dashboard');
            
            if (!response.ok) {
                throw new Error(`HTTP Error: ${response.status}`);
            }
            
            const data = await response.json();

            // Remplir toutes les sections
            populateStats(data.stats);
            populateOccupancy(data.occupancy);
            populateUpcoming(data.upcoming);

        } catch (error) {
            console.error('Failed to load admin dashboard:', error);
            // Afficher des messages d'erreur dans l'UI
            statCheckIns.textContent = 'Err';
            statCheckOuts.textContent = 'Err';
            statNewBookings.textContent = 'Err';
            statRoomsClean.textContent = 'Err';
            occupancyPercentage.textContent = `Err`;
            occupancyLabel.textContent = `Could not load data`;
            upcomingTableBody.innerHTML = `<tr><td colspan="5" style="text-align: center; color: red;">Error loading reservations.</td></tr>`;
        }
    }

    // Fonction utilitaire pour éviter les injections XSS
    function escapeHTML(str) {
        if (str === null || str === undefined) return '';
        return str.toString()
                 .replace(/&/g, '&amp;')
                 .replace(/</g, '&lt;')
                 .replace(/>/g, '&gt;')
                 .replace(/"/g, '&quot;')
                 .replace(/'/g, '&#039;');
    }

    // Lancement
    loadDashboard();
});
