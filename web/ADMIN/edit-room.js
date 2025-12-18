/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */


document.addEventListener('DOMContentLoaded', () => {
    
    const form = document.getElementById('edit-room-form');
    const roomIdInput = document.getElementById('room-id');
    const roomNumberInput = document.getElementById('room-number');
    const roomTypeSelect = document.getElementById('room-type');
    const statusSelect = document.getElementById('status');

    // Récupérer l'ID de la chambre depuis l'URL
    const urlParams = new URLSearchParams(window.location.search);
    const roomId = urlParams.get('id');

    if (!roomId) {
        alert('No room ID provided.');
        window.location.href = 'Rooms-admin.jsp';
        return;
    }

    /**
     * Charge la liste des types de chambres 
     */
    async function loadRoomTypes() {
        try {
            const response = await fetch('room-types');
            if (!response.ok) throw new Error('Failed to fetch room types');
            
            const types = await response.json();
            
            roomTypeSelect.innerHTML = ''; // Vider "Loading..."
            types.forEach(type => {
                const option = document.createElement('option');
                option.value = type.id;
                option.textContent = type.name;
                roomTypeSelect.appendChild(option);
            });
        } catch (error) {
            console.error('Error loading room types:', error);
            roomTypeSelect.innerHTML = '<option value="">Could not load types</option>';
        }
    }

    /**
     * Charge les données de la chambre spécifique
     */
    async function loadRoomData() {
        try {
            const response = await fetch(`room?id=${roomId}`);
            if (!response.ok) throw new Error('Failed to fetch room data');

            const room = await response.json();

            // Remplir le formulaire
            roomIdInput.value = room.room_id;
            roomNumberInput.value = room.room_number;
            statusSelect.value = room.status;
            roomTypeSelect.value = room.room_type_id; // Fonctionne car loadRoomTypes() a été appelé avant

        } catch (error) {
            console.error('Error loading room:', error);
            alert('Could not load room data. Redirecting to room list.');
            window.location.href = 'Rooms-admin.jsp';
        }
    }

    /**
     * la soumission du formulaire
     */
    form.addEventListener('submit', async (event) => {
        event.preventDefault(); 
        
        const formData = new URLSearchParams();
        formData.append('id', roomIdInput.value);
        formData.append('room_number', roomNumberInput.value);
        formData.append('room_type_id', roomTypeSelect.value); // Envoie l'ID du type
        formData.append('status', statusSelect.value);

        try {
            // Appel POST au servlet /room
            const response = await fetch('room', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: formData
            });

            if (response.ok) {
                alert('Room updated successfully!');
                window.location.href = 'Rooms-admin.jsp'; 
            } else {
                const errorData = await response.json();
                throw new Error(errorData.message || 'Failed to update room.');
            }

        } catch (error) {
            console.error('Error updating room:', error);
            alert(`Error: ${error.message}`);
        }
    });

    /**
     * Fonction d'initialisation pour charger les types d'abord, PUIS les données de la chambre
     */
    async function initializePage() {
        await loadRoomTypes(); // Attendre que les types soient chargés
        await loadRoomData();  // Charger les données de la chambre et pré-sélectionner
    }

    initializePage();
});