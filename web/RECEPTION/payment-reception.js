/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

/*
 * Logique pour charger les paiements dans le panel réceptionniste.
 */

document.addEventListener('DOMContentLoaded', () => {
    
    const searchInput = document.getElementById('payment-search-input');
    const tbody = document.getElementById('payments-tbody');
    
    // ----- Fonctions Utilitaires (Identiques a payment-admin.js) -----

    function debounce(func, delay = 300) {
        let timeout;
        return (...args) => {
            clearTimeout(timeout);
            timeout = setTimeout(() => {
                func.apply(this, args);
            }, delay);
        };
    }
    
    function formatCurrency(amount) {
        return amount.toLocaleString('fr-HT', {
            style: 'currency',
            currency: 'HTG'
        });
    }

    function formatPaymentDate(dateStr) {
        try {
            const date = new Date(dateStr);
            return date.toLocaleDateString('fr-FR', {
                year: 'numeric',
                month: 'long',
                day: 'numeric'
            });
        } catch (e) {
            return dateStr;
        }
    }
    
    function getStatusClass(status) {
        if (!status) return 'pending';
        const s = status.toLowerCase().trim();
        
        if (s === 'confirmed') return 'confirmed';
        if (s === 'pending') return 'pending';
        if (s === 'cancelled' || s === 'failed') return 'cancelled';
        
        return 'pending';
    }

    function escapeHTML(str) {
        return str.replace(/[&<>"']/g, function(match) {
            return {
                '&': '&amp;',
                '<': '&lt;',
                '>': '&gt;',
                '"': '&quot;',
                "'": '&#39;'
            }[match];
        });
    }

    // ----- Logique principale -----

    /**
     * Charge les paiements depuis le servlet et met à jour la table.
     * @param {string} [searchTerm] - Terme de recherche optionnel.
     */
    async function loadPayments(searchTerm = '') {
        
        // Appel du nouveau servlet dédié à la réception
        let url = 'all-payments'; 
        if (searchTerm) {
            url += `?search=${encodeURIComponent(searchTerm)}`;
        }

        try {
            const response = await fetch(url);
            
            if (!response.ok) {
                if (response.status === 401) {
                    tbody.innerHTML = `<tr><td colspan="5">Erreur: Non autorisé. Veuillez vous reconnecter.</td></tr>`;
                } else {
                    tbody.innerHTML = `<tr><td colspan="5">Erreur ${response.status} lors du chargement des données.</td></tr>`;
                }
                return;
            }

            const payments = await response.json();

            if (payments.length === 0) {
                if (searchTerm) {
                    tbody.innerHTML = `<tr><td colspan="5">Aucun paiement trouvé pour "${escapeHTML(searchTerm)}".</td></tr>`;
                } else {
                    tbody.innerHTML = `<tr><td colspan="5">Aucun paiement n'a été enregistré pour le moment.</td></tr>`;
                }
                return;
            }

            // Construit les lignes du tableau (identique à l'admin)
            tbody.innerHTML = payments.map(p => {
                const formattedAmount = formatCurrency(p.amount);
                const formattedDate = formatPaymentDate(p.payment_date);
                const statusClass = getStatusClass(p.status);
                
                return `
                    <tr>
                        <td data-label="Order ID">${escapeHTML(p.order_id)}</td>
                        <td data-label="Guest">${escapeHTML(p.guest_name)}</td>
                        <td data-label="Payment Date">${formattedDate}</td>
                        <td data-label="Amount">${formattedAmount}</td>
                        <td data-label="Status">
                            <span class="status ${statusClass}">${escapeHTML(p.status)}</span>
                        </td>
                    </tr>
                `;
            }).join('');

        } catch (error) {
            console.error('Erreur lors du chargement des paiements:', error);
            tbody.innerHTML = `<tr><td colspan="5">Une erreur est survenue. Vérifiez la console.</td></tr>`;
        }
    }

    searchInput.addEventListener('input', debounce((e) => {
        loadPayments(e.target.value);
    }));

    // Chargement initial des données
    loadPayments();
});
