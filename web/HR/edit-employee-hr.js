/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

document.addEventListener('DOMContentLoaded', () => {
    
    const form = document.getElementById('edit-employee-form');
    const employeeIdInput = document.getElementById('employee-id');
    const usernameInput = document.getElementById('username');
    const emailInput = document.getElementById('email');
    const firstNameInput = document.getElementById('first-name');
    const lastNameInput = document.getElementById('last-name');
    const phoneInput = document.getElementById('phone');
    const roleInput = document.getElementById('role');
    const statusSelect = document.getElementById('status');

    // Récupérer l'ID de l'employé depuis l'URL
    const urlParams = new URLSearchParams(window.location.search);
    const employeeId = urlParams.get('id');

    if (!employeeId) {
        alert('No employee ID provided.');
        // Redirection vers la liste HR
        window.location.href = 'Employees-hr.jsp';
        return;
    }

    /*
     Charger les données de l'employé et remplir le formulaire
     */
    async function loadEmployeeData() {
        try {
            // Appel GET au servlet /employee
            const response = await fetch(`employee?id=${employeeId}`);
            
            if (!response.ok) {
                throw new Error(`Failed to fetch employee data: ${response.status}`);
            }

            const employee = await response.json();

            // Remplir le formulaire
            employeeIdInput.value = employee.employee_id;
            usernameInput.value = employee.username;
            emailInput.value = employee.email;
            firstNameInput.value = employee.first_name;
            lastNameInput.value = employee.last_name;
            phoneInput.value = employee.phone;
            roleInput.value = employee.role;
            statusSelect.value = employee.status.toLowerCase();

        } catch (error) {
            console.error('Error loading employee:', error);
            alert('Could not load employee data. Redirecting to employee list.');
            // Redirection vers la liste HR
            window.location.href = 'Employees-hr.jsp';
        }
    }

    /**
     * Soumission du formulaire
     */
    form.addEventListener('submit', async (event) => {
        event.preventDefault(); // Empêcher la soumission classique
        
        // Préparer les données du formulaire pour l'envoi 
        const formData = new URLSearchParams();
        formData.append('id', employeeIdInput.value);
        formData.append('first_name', firstNameInput.value);
        formData.append('last_name', lastNameInput.value);
        formData.append('email', emailInput.value);
        formData.append('phone', phoneInput.value);
        formData.append('role', roleInput.value);
        formData.append('status', statusSelect.value);

        try {
            // Appel POST au servlet /employee
            const response = await fetch('employee', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: formData
            });

            if (response.ok) {
                alert('Employee updated successfully!');
                // Redirection vers la liste HR
                window.location.href = 'Employees-hr.jsp';
            } else {
                const errorData = await response.json();
                throw new Error(errorData.message || 'Failed to update employee.');
            }

        } catch (error) {
            console.error('Error updating employee:', error);
            alert(`Error: ${error.message}`);
        }
    });

    // Charger les données au démarrage
    loadEmployeeData();
});