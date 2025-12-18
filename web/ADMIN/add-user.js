/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

document.addEventListener('DOMContentLoaded', () => {
    
    const form = document.getElementById('add-user-form');

    form.addEventListener('submit', async (event) => {
        event.preventDefault(); // Empêcher la soumission classique

        // Récupérer les données du formulaire
        const formData = new URLSearchParams(new FormData(form));

        try {
            // Appel POST au nouveau servlet /addUser
            const response = await fetch('addUser', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: formData
            });

            const result = await response.json();

            if (response.ok) {
                alert(result.message || 'User created successfully!');
                // Rediriger vers la liste des utilisateurs
                window.location.href = 'Users-admin.jsp'; 
            } else {
                // Afficher l'erreur retournée par le servlet (ex: "Username exists")
                throw new Error(result.error || 'Failed to create user.');
            }

        } catch (error) {
            console.error('Error creating user:', error);
            alert(`Error: ${error.message}`);
        }
    });
});