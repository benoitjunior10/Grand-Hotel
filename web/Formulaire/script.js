/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

// Fonction pour changer d'onglet (Login / Create Account)
function switchTab(event, tabName) {
    // Cacher tous les contenus d'onglet
    const tabContents = document.querySelectorAll('.tab-content');
    tabContents.forEach(content => {
        content.style.display = 'none';
        content.classList.remove('active');
    });

    // Desactiver tous les liens d'onglet
    const tabLinks = document.querySelectorAll('.tab-link');
    tabLinks.forEach(link => {
        link.classList.remove('active');
    });

    // Afficher l'onglet et le contenu sélectionnes
    document.getElementById(tabName).style.display = 'block';
    document.getElementById(tabName).classList.add('active');
    event.currentTarget.classList.add('active');

    // Mettre à jour le titre du formulaire
    const formTitle = document.getElementById('form-title');
    if (tabName === 'login') {
        formTitle.textContent = 'Welcome Back';
    } else {
        formTitle.textContent = 'Create Your Account';
    }
}

// Fonctionnalite pour afficher/masquer le mot de passe
document.addEventListener('DOMContentLoaded', () => {
    const passwordToggles = document.querySelectorAll('.password-toggle');

    passwordToggles.forEach(toggle => {
        toggle.addEventListener('click', () => {
            const passwordInput = toggle.previousElementSibling;
            const type = passwordInput.getAttribute('type') === 'password' ? 'text' : 'password';
            passwordInput.setAttribute('type', type);

            // Changer l'icone de l'œil
            toggle.classList.toggle('fa-eye');
            toggle.classList.toggle('fa-eye-slash');
        });
    });
    
    // Initialiser le premier onglet comme actif
    document.querySelector('.tab-link').click();
});
