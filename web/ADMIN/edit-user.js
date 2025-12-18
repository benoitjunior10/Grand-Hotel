/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */


document.addEventListener('DOMContentLoaded', () => {
    
    const form = document.getElementById('edit-user-form');
    const userIdInput = document.getElementById('user-id');
    const usernameInput = document.getElementById('username');
    const emailInput = document.getElementById('email');
    const firstNameInput = document.getElementById('first-name');
    const lastNameInput = document.getElementById('last-name');
    const roleInput = document.getElementById('role');

    // Recuperer l'ID de l'utilisateur depuis l'URL
    const urlParams = new URLSearchParams(window.location.search);
    const userId = urlParams.get('id');

    if (!userId) {
        alert('No user ID provided.');
        window.location.href = 'Users-admin.jsp';
        return;
    }

    /**
     * Charger les données de l'utilisateur et remplir le formulaire
     */
    async function loadUserData() {
        try {
            // Appel GET au nouveau servlet /user
            const response = await fetch(`user?id=${userId}`);
            
            if (!response.ok) {
                throw new Error(`Failed to fetch user data: ${response.status}`);
            }

            const user = await response.json();

            // Remplir le formulaire
            userIdInput.value = user.user_id;
            usernameInput.value = user.username;
            emailInput.value = user.email;
            firstNameInput.value = user.first_name;
            lastNameInput.value = user.last_name;
            roleInput.value = user.role;

        } catch (error) {
            console.error('Error loading user:', error);
            alert('Could not load user data. Redirecting to user list.');
            window.location.href = 'Users-admin.jsp';
        }
    }

    /**
     * Gerer la soumission du formulaire
     */
    form.addEventListener('submit', async (event) => {
        event.preventDefault(); // Empêcher la soumission classique
        
        // Préparer les données du formulaire pour l'envoi (URL-encoded)
        const formData = new URLSearchParams();
        formData.append('id', userIdInput.value);
        formData.append('first_name', firstNameInput.value);
        formData.append('last_name', lastNameInput.value);
        formData.append('email', emailInput.value);
        formData.append('role', roleInput.value);

        try {
            // Appel POST au nouveau servlet /user
            const response = await fetch('user', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: formData
            });

            if (response.ok) {
                alert('User updated successfully!');
                window.location.href = 'Users-admin.jsp'; 
            } else {
                const errorData = await response.json();
                throw new Error(errorData.message || 'Failed to update user.');
            }

        } catch (error) {
            console.error('Error updating user:', error);
            alert(`Error: ${error.message}`);
        }
    });

    // Charger les données au démarrage
    loadUserData();
});