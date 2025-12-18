/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

/*Charge uniquement les types de chambres au chargement de la page.*/
document.addEventListener('DOMContentLoaded', () => {
    
    const roomTypeSelect = document.getElementById('room-type');

    /**
     * Charge la liste des types de chambres 
     */
    async function loadRoomTypes() {
        try {
            const response = await fetch('room-types'); 
            if (!response.ok) throw new Error('Failed to fetch room types');
            
            const types = await response.json();
            
            roomTypeSelect.innerHTML = ''; // Vider "Loading..."
            
            if(types.length === 0) {
                 roomTypeSelect.innerHTML = '<option value="">No types found</option>';
                 return;
            }
            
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

    // Charger les types dès que la page est prête
    loadRoomTypes();
});
