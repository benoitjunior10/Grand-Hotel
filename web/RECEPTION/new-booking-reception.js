/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

document.addEventListener('DOMContentLoaded', () => {
    // Etape 1: Client
    const clientSearchInput = document.getElementById('client-search-input');
    const clientResultsContainer = document.getElementById('client-search-results');
    const selectedClientDisplay = document.getElementById('selected-client-display');
    const roomSearchSection = document.getElementById('room-search-section');

    // Etape 2: Dates
    const checkInInput = document.getElementById('check-in-date');
    const checkOutInput = document.getElementById('check-out-date');
    const searchBtn = document.getElementById('search-rooms-btn');
    
    // Etape 3: Chambres
    const gridContainer = document.getElementById('available-rooms-grid');

    let selectedClientId = null;

    /**
     Recherche de clients via le servlet /users
     */
    async function searchClients(searchTerm) {
        if (searchTerm.length < 2) {
            clientResultsContainer.innerHTML = '';
            return;
        }

        try {
            const response = await fetch(`users?search=${searchTerm}`);
            if (!response.ok) throw new Error('Failed to fetch clients');
            
            const clients = await response.json();
            displayClientResults(clients);
        } catch (error) {
            console.error('Error searching clients:', error);
            clientResultsContainer.innerHTML = '<div class="client-result-item">Error loading clients.</div>';
        }
    }

    /**
     Affiche les resultats de la recherche de clients
     */
    function displayClientResults(clients) {
        clientResultsContainer.innerHTML = '';
        if (clients.length === 0) {
            clientResultsContainer.innerHTML = '<div class="client-result-item">No clients found.</div>';
            return;
        }

        clients.forEach(client => {
            const item = document.createElement('div');
            item.className = 'client-result-item';
            // Le servlet /users renvoie "name", "email", "id"
            item.innerHTML = `<strong>${client.name}</strong> (${client.email})`;
            item.dataset.clientId = client.id;
            item.dataset.clientName = client.name;
            clientResultsContainer.appendChild(item);
        });
    }

    /**
      Gere la sélection d'un client dans la liste
     */
    function selectClient(e) {
        const item = e.target.closest('.client-result-item');
        if (!item || !item.dataset.clientId) return;

        selectedClientId = item.dataset.clientId;
        const clientName = item.dataset.clientName;

        // Afficher le client sélectionné
        selectedClientDisplay.innerHTML = `Selected Client: ${clientName} (ID: ${selectedClientId})`;
        selectedClientDisplay.style.display = 'block';

        // Cacher les résultats et vider la recherche
        clientResultsContainer.innerHTML = '';
        clientSearchInput.value = clientName;

        // Activer la section de recherche de chambre
        roomSearchSection.style.opacity = '1';
        roomSearchSection.style.pointerEvents = 'auto';
        
        // Vider la grille des chambres
        gridContainer.innerHTML = '<p style="text-align: center; color: #777; padding: 20px;">Please select your dates and click search.</p>';
    }

    // Écouteurs pour la recherche client
    clientSearchInput.addEventListener('input', () => searchClients(clientSearchInput.value));
    clientResultsContainer.addEventListener('click', selectClient);


    // RECHERCHE CHAMBRE & BOOKING ---

    const today = new Date().toISOString().split('T')[0];
    checkInInput.setAttribute('min', today);
    checkOutInput.setAttribute('min', today);

    /**
     * Fonction pour charger les chambres disponibles
     */
    async function searchAvailableRooms() {
        if (!selectedClientId) {
            alert('Please select a client first.');
            return;
        }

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
            if (!response.ok) throw new Error(`HTTP Error: ${response.status}`);

            const rooms = await response.json();
            displayAvailableRooms(rooms, checkIn, checkOut);

        } catch (error) {
            console.error('Failed to load rooms:', error);
            gridContainer.innerHTML = '<p style="text-align: center; padding: 20px;">Could not load rooms. Please try again later.</p>';
        }
    }

    /**
     * Fonction pour afficher les cartes des chambres
     */
    function displayAvailableRooms(rooms, checkIn, checkOut) {
        gridContainer.innerHTML = ''; 
        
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

    /**
     * Fonction pour créer la réservation
     */
    async function createBooking(roomId, checkIn, checkOut) {
        if (!selectedClientId) {
            alert('Error: Client ID was lost. Please re-select the client.');
            return;
        }
        
        if (!confirm(`Are you sure you want to book this room for client ID ${selectedClientId}?`)) {
            return;
        }
        
        try {
            const bodyParams = new URLSearchParams();
            bodyParams.append('roomId', roomId);
            bodyParams.append('checkIn', checkIn);
            bodyParams.append('checkOut', checkOut);
            bodyParams.append('clientId', selectedClientId);// Envoyer l'ID du client que la receptionniste a choisi

            const response = await fetch('create-reservation-reception', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded'
                },
                body: bodyParams
            });

            if (response.status === 201) { 
                alert('Reservation created successfully! The booking is pending confirmation.');
                window.location.href = 'Reservations-reception.jsp'; // Rediriger vers la liste
            } else {
                const errorData = await response.json();
                throw new Error(errorData.error || 'Failed to create reservation.');
            }

        } catch (error) {
            console.error('Booking failed:', error);
            alert(`Booking Failed: ${error.message}`);
        }
    }

    // Ecouteur pour le bouton de recherche
    searchBtn.addEventListener('click', searchAvailableRooms);

    // Ecouteur pour les boutons "Book Now" 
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
