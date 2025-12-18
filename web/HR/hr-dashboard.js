/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

document.addEventListener('DOMContentLoaded', () => {
    
    // Statistiques
    const statTotalEmployees = document.getElementById('stat-total-employees');
    const statActiveEmployees = document.getElementById('stat-active-employees');
    const statInactiveEmployees = document.getElementById('stat-inactive-employees');
    const statNewHires = document.getElementById('stat-new-hires');
    
    // Graphique Donut (Statut)
    const statusChart = document.getElementById('status-donut-chart');
    const statusPercentage = document.getElementById('status-percentage');
    const statusLabel = document.getElementById('status-label');
    
    // Liste des embauches récentes
    const recentHiresList = document.getElementById('recent-hires-list');

    /**
     * Remplit les cartes de statistiques.
     */
    function populateStats(stats) {
        if (stats) {
            statTotalEmployees.textContent = stats.total || 0;
            statActiveEmployees.textContent = stats.active || 0;
            statInactiveEmployees.textContent = stats.inactive || 0;
            statNewHires.textContent = stats.newHires || 0;
        }
    }

    /**
     * Remplit le graphique donut de statut des employes.
     */
    function populateStatusChart(statusData) {
        if (statusData && statusChart) {
            const percentage = statusData.percentage || 0;
            const active = statusData.active || 0;
            const total = statusData.total || 0;

            statusPercentage.textContent = `${percentage}%`;
            statusLabel.textContent = `${active} / ${total} Actifs`;
            
            // Met a jour le fond conic-gradient pour le donut
            statusChart.style.background = `conic-gradient(
                var(--color-green) 0% ${percentage}%, 
                var(--color-red-light) ${percentage}% 100%
            )`;
        }
    }

    /**
     * Remplit la liste des embauches recentes.
     */
    function populateRecentHires(hires) {
        if (!recentHiresList) return;

        // Vider le contenu statique
        recentHiresList.innerHTML = ''; 

        if (hires && hires.length > 0) {
            hires.forEach(hire => {
                const row = document.createElement('li');
                row.className = 'activity-item';
                // Utilise la structure CSS déjà définie (.activity-icon.user)
                row.innerHTML = `
                    <div class="activity-icon user">
                        <span class="icon">person_add</span>
                    </div>
                    <div class="activity-text">
                        <p><strong>${escapeHTML(hire.name)}</strong> a été embauché(e).</p>
                        <span>${escapeHTML(hire.hireDate)}</span>
                    </div>
                `;
                recentHiresList.appendChild(row);
            });
        } else {
            // Message si aucune embauche récente n'est trouvée
            recentHiresList.innerHTML = `
                <li class="activity-item">
                    <div class="activity-text">
                        <p>Aucune embauche récente trouvée.</p>
                    </div>
                </li>`;
        }
    }

    /**
     * Fonction de chargement principale.
     */
    async function loadDashboard() {
        try {
            // Afficher un état de chargement
            statTotalEmployees.textContent = '...';
            statActiveEmployees.textContent = '...';
            statInactiveEmployees.textContent = '...';
            statNewHires.textContent = '...';
            statusPercentage.textContent = '...%';
            recentHiresList.innerHTML = `
                <li class="activity-item">
                    <div class="activity-text"><p>Loading...</p></div>
                </li>`;

            // Appel au nouveau Servlet
            const response = await fetch('hr-dashboard');
            
            if (!response.ok) {
                throw new Error(`HTTP Error: ${response.status}`);
            }
            
            const data = await response.json();

            // Remplir toutes les sections avec les données reçues
            populateStats(data.stats);
            populateStatusChart(data.statusChart);
            populateRecentHires(data.recentHires);

        } catch (error) {
            console.error('Failed to load HR dashboard:', error);
            // Afficher des messages d'erreur dans l'UI
            statTotalEmployees.textContent = 'Err';
            statActiveEmployees.textContent = 'Err';
            statInactiveEmployees.textContent = 'Err';
            statNewHires.textContent = 'Err';
            statusPercentage.textContent = `Err`;
            statusLabel.textContent = `Could not load data`;
            recentHiresList.innerHTML = `
                <li class="activity-item">
                    <div class="activity-text"><p style="color: red;">Error loading data.</p></div>
                </li>`;
        }
    }

    // Fonction utilitaire pour éviter les injections XSS
    function escapeHTML(str) {
        if (str === null || str === undefined) return '';
        return str.toString()
                 .replace(/&/g, '&amp;')
                 .replace(/</g, '&lt;')
                 .replace(/>/g, '&gt;')
                 .replace(/"/g, '&quot;')
                 .replace(/'/g, '&#039;');
    }

    // Lancement
    loadDashboard();
});