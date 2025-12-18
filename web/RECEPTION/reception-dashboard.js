/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

document.addEventListener('DOMContentLoaded', () => {
    // Stats
    const statCheckIns = document.getElementById('stat-check-ins');
    const statCheckOuts = document.getElementById('stat-check-outs');
    const statRoomsAvailable = document.getElementById('stat-rooms-available');
    const statRoomsClean = document.getElementById('stat-rooms-clean');
    
    // Occupancy
    const occupancyChart = document.querySelector('.donut-chart');
    const occupancyPercentage = document.getElementById('occupancy-percentage');
    const occupancyLabel = document.getElementById('occupancy-label');
    
    // Tables
    const arrivalsTableBody = document.getElementById('arrivals-tbody');
    const departuresTableBody = document.getElementById('departures-tbody');

    function populateStats(stats) {
        if (stats) {
            statCheckIns.textContent = stats.todayCheckIns || 0;
            statCheckOuts.textContent = stats.todayCheckOuts || 0;
            statRoomsAvailable.textContent = stats.roomsAvailable || 0;
            statRoomsClean.textContent = stats.roomsToClean || 0;
        }
    }

    //diagram % chanb occupe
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

    function populateTable(tbody, reservations, type, emptyMessage) {
        if (!tbody) return;
        tbody.innerHTML = ''; 

        if (reservations && reservations.length > 0) {
            reservations.forEach(res => {
                const statusClass = res.status ? res.status.toLowerCase() : 'pending';
                const dateLabel = (type === 'arrival') ? 'Check-in' : 'Check-out';
                const dateValue = (type === 'arrival') ? res.checkin : res.checkout;
                
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td data-label="Guest Name">${escapeHTML(res.guestName)}</td>
                    <td data-label="${dateLabel}">${escapeHTML(dateValue)}</td>
                    <td data-label="Room Type">${escapeHTML(res.room)}</td>
                    <td data-label="Status"><span class="status ${statusClass}">${escapeHTML(res.status)}</span></td>
                `;
                tbody.appendChild(row);
            });
        } else {
            const colSpan = 4; // Tables have 4 columns
            tbody.innerHTML = `<tr><td colspan="${colSpan}" style="text-align: center;">${emptyMessage}</td></tr>`;
        }
    }

    /**
     * Main data loading function.
     */
    async function loadDashboard() {
        try {
            // Set loading states
            statCheckIns.textContent = '...';
            statCheckOuts.textContent = '...';
            statRoomsAvailable.textContent = '...';
            statRoomsClean.textContent = '...';
            occupancyPercentage.textContent = '...%';
            arrivalsTableBody.innerHTML = '<tr><td colspan="4" style="text-align: center;">Loading arrivals...</td></tr>';
            departuresTableBody.innerHTML = '<tr><td colspan="4" style="text-align: center;">Loading departures...</td></tr>';

            // Fetch data from the new servlet
            const response = await fetch('reception-dashboard');
            
            if (!response.ok) {
                throw new Error(`HTTP Error: ${response.status}`);
            }
            
            const data = await response.json();

            // Populate all sections
            populateStats(data.stats);
            populateOccupancy(data.occupancy);
            populateTable(arrivalsTableBody, data.arrivals, 'arrival', 'No arrivals scheduled for today.');
            populateTable(departuresTableBody, data.departures, 'departure', 'No departures scheduled for today.');

        } catch (error) {
            console.error('Failed to load reception dashboard:', error);
            // Display errors in the UI
            statCheckIns.textContent = 'Err';
            statCheckOuts.textContent = 'Err';
            statRoomsAvailable.textContent = 'Err';
            statRoomsClean.textContent = 'Err';
            occupancyPercentage.textContent = `Err`;
            occupancyLabel.textContent = `Could not load data`;
            arrivalsTableBody.innerHTML = `<tr><td colspan="4" style="text-align: center; color: red;">Error loading arrivals.</td></tr>`;
            departuresTableBody.innerHTML = `<tr><td colspan="4" style="text-align: center; color: red;">Error loading departures.</td></tr>`;
        }
    }

    // Utility function to prevent XSS
    function escapeHTML(str) {
        if (str === null || str === undefined) return '';
        return str.toString()
                 .replace(/&/g, '&amp;')
                 .replace(/</g, '&lt;')
                 .replace(/>/g, '&gt;')
                 .replace(/"/g, '&quot;')
                 .replace(/'/g, '&#039;');
    }

    // Initial load
    loadDashboard();
});
