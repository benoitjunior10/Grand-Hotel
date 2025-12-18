/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */


document.addEventListener('DOMContentLoaded', () => {
    const checkInInput = document.getElementById('check-in-date');
    const checkOutInput = document.getElementById('check-out-date');
    const searchBtn = document.getElementById('search-rooms-btn');
    const gridContainer = document.getElementById('available-rooms-grid');

    // Mettre une date minimale (aujourd'hui)
    const today = new Date().toISOString().split('T')[0];
    checkInInput.setAttribute('min', today);
    checkOutInput.setAttribute('min', today);

    // Fonction pour charger les chambres disponibles
    async function searchAvailableRooms() {
        const checkIn = checkInInput.value;
        const checkOut = checkOutInput.value;

        if (!checkIn || !checkOut) {
            alert('Please select both a check-in and check-out date.');
            return;
        }
        if (new Date(checkOut) <= new Date(checkIn)) {
            alert('Check-out date must be after the check-in date.');
            return;
        }

        gridContainer.innerHTML = '<p style="text-align: center; padding: 20px;">Searching for available rooms...</p>';

        try {
            const response = await fetch(`available-rooms?check_in=${checkIn}&check_out=${checkOut}`);
            
            if (!response.ok) {
                throw new Error(`HTTP Error: ${response.status}`);
            }

            const rooms = await response.json();
            displayAvailableRooms(rooms, checkIn, checkOut);

        } catch (error) {
            console.error('Failed to load rooms:', error);
            gridContainer.innerHTML = '<p style="text-align: center; padding: 20px;">Could not load rooms. Please try again later.</p>';
        }
    }

    // Fonction pour afficher les cartes des chambres
    function displayAvailableRooms(rooms, checkIn, checkOut) {
        gridContainer.innerHTML = ''; // Vider les résultats
        
        if (rooms.length === 0) {
            gridContainer.innerHTML = '<p style="text-align: center; padding: 20px;">No available rooms found for the selected dates.</p>';
            return;
        }

        rooms.forEach(room => {
            const card = document.createElement('article');
            card.className = 'reservation-card'; 
            
            card.innerHTML = `
                <div class="card-header">
                    <h3>${room.type}</h3>
                    <span class="status-badge status-confirmed">Available</span>
                </div>
                <p class="room_number">Room #${room.number} (Capacity: ${room.capacity})</p>
                <div class="date">
                    <strong>${room.price.toFixed(2)}G</strong> / night
                </div>
                <button 
                    class="btn btn-secondary btn-book-now"
                    data-room-id="${room.id}"
                    data-check-in="${checkIn}"
                    data-check-out="${checkOut}"
                >
                    Book Now
                </button>
            `;
            gridContainer.appendChild(card);
        });
    }

    // Fonction pour créer la réservation
    async function createBooking(roomId, checkIn, checkOut) {
        if (!confirm('Are you sure you want to book this room?')) {
            return;
        }
        
        try {
            const bodyParams = new URLSearchParams();
            bodyParams.append('roomId', roomId);
            bodyParams.append('checkIn', checkIn);
            bodyParams.append('checkOut', checkOut);

            const response = await fetch('create-reservation', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded'
                },
                body: bodyParams
            });

            if (response.status === 201) { 
                alert('Reservation created successfully! Your booking is pending confirmation.');
                window.location.href = 'Reservations-client.jsp'; // Rediriger vers la liste
            } else {
                const errorData = await response.json();
                throw new Error(errorData.error || 'Failed to create reservation.');
            }

        } catch (error) {
            console.error('Booking failed:', error);
            alert(`Booking Failed: ${error.message}`);
        }
    }

    // Écouteur pour le bouton de recherche
    searchBtn.addEventListener('click', searchAvailableRooms);

    // Écouteur pour les boutons "Book Now" 
    gridContainer.addEventListener('click', (e) => {
        if (e.target.classList.contains('btn-book-now')) {
            const btn = e.target;
            const roomId = btn.dataset.roomId;
            const checkIn = btn.dataset.checkIn;
            const checkOut = btn.dataset.checkOut;
            createBooking(roomId, checkIn, checkOut);
        }
    });
});