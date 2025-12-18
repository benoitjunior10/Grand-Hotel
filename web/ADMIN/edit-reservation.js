/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */


document.addEventListener('DOMContentLoaded', () => {
    
    // Références aux éléments du formulaire
    const form = document.getElementById('edit-reservation-form');
    const reservationIdInput = document.getElementById('reservation-id');
    const guestNameInput = document.getElementById('guest-name');
    const roomSelect = document.getElementById('room');
    const checkInInput = document.getElementById('check-in-date');
    const checkOutInput = document.getElementById('check-out-date');
    const statusSelect = document.getElementById('status');

    // Recuperer l'ID de la réservation depuis l'URL
    const urlParams = new URLSearchParams(window.location.search);
    const reservationId = urlParams.get('id');

    if (!reservationId) {
        alert('No reservation ID provided.');
        window.location.href = 'Reservations-admin.jsp';
        return;
    }

    /**
     * Charge la liste de TOUTES les chambres
     */
    async function loadAllRooms() {
        try {
            const response = await fetch('rooms');
            if (!response.ok) throw new Error('Failed to fetch rooms');
            
            const rooms = await response.json();
            
            roomSelect.innerHTML = ''; // Vider "Loading..."
            if (rooms.length === 0) {
                 roomSelect.innerHTML = '<option value="">No rooms available</option>';
                 return;
            }
            
            rooms.forEach(room => {
                // Affiche le numéro ET le type de chambre
                const option = document.createElement('option');
                option.value = room.id; 
                option.textContent = `Room ${room.number} (${room.type})`;
                roomSelect.appendChild(option);
            });
        } catch (error) {
            console.error('Error loading rooms:', error);
            roomSelect.innerHTML = '<option value="">Could not load rooms</option>';
        }
    }

    /**
     * Charge les donnees de la reservation spécifique
     */
    async function loadReservationData() {
        try {
            const response = await fetch(`reservation?id=${reservationId}`);
            if (!response.ok) throw new Error('Failed to fetch reservation data');

            const reservation = await response.json();

            // Remplir le formulaire
            reservationIdInput.value = reservation.id;
            guestNameInput.value = reservation.guest_name;
            checkInInput.value = reservation.check_in_date;
            checkOutInput.value = reservation.check_out_date;
            statusSelect.value = reservation.status;
            roomSelect.value = reservation.room_id; // Fonctionne car loadAllRooms() a été appelé avant

        } catch (error) {
            console.error('Error loading reservation:', error);
            alert('Could not load reservation data. Redirecting to reservation list.');
            window.location.href = 'Reservations-admin.jsp';
        }
    }

    /*
     * soumission du formulaire
     */
    form.addEventListener('submit', async (event) => {
        event.preventDefault(); 
        
        const formData = new URLSearchParams();
        formData.append('id', reservationIdInput.value);
        formData.append('room_id', roomSelect.value);
        formData.append('check_in_date', checkInInput.value);
        formData.append('check_out_date', checkOutInput.value);
        formData.append('status', statusSelect.value);

        try {
            // Appel POST au servlet /reservation
            const response = await fetch('reservation', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: formData
            });

            if (response.ok) {
                alert('Reservation updated successfully!');
                window.location.href = 'Reservations-admin.jsp'; 
            } else {
                const errorData = await response.json();
                throw new Error(errorData.message || 'Failed to update reservation.');
            }

        } catch (error) {
            console.error('Error updating reservation:', error);
            alert(`Error: ${error.message}`);
        }
    });

    /**
     * Fonction d'initialisation pour charger les chambres d'abord, puis les donnees de la reservation
     */
    async function initializePage() {
        await loadAllRooms(); // Attendre que les chambres soient chargées
        await loadReservationData();  // Charger les données de la réservation et pré-sélectionner
    }

    initializePage();
});