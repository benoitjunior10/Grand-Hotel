/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */


document.addEventListener('DOMContentLoaded', () => {
    const listContainer = document.getElementById('payments-list');
    // Cible pour la nouvelle section
    const historyContainer = document.getElementById('payment-history-list');

    // Function to format the date range
    function formatDateRange(checkInStr, checkOutStr) {
        try {
            const inDate = new Date(checkInStr + 'T00:00:00');
            const outDate = new Date(checkOutStr + 'T00:00:00');

            const inMonth = inDate.toLocaleDateString('en-US', { month: 'short' });
            const inDay = inDate.getDate();
            const outDay = outDate.getDate();
            const year = inDate.getFullYear();

            // Format : Dec 24-27, 2024
            return `${inMonth} ${inDay}-${outDay}, ${year}`;
        } catch (e) {
            console.error("Error formatting date:", e);
            return `${checkInStr} to ${checkOutStr}`;
        }
    }
    
    // Fonction pour formater la date de paiement
    function formatPaymentDate(dateStr) {
        try {
            const date = new Date(dateStr);
            // Format: November 7, 2025
            return date.toLocaleDateString('en-US', {
                year: 'numeric',
                month: 'long',
                day: 'numeric'
            });
        } catch (e) {
            return dateStr;
        }
    }
    
    // Function to get the CSS class for the status
    function getStatusClass(status) {
        if (!status) return 'pending';
        return status.toLowerCase().trim();
    }
    
    function formatCurrency(amount) {
        return amount.toLocaleString('fr-HT', {
            style: 'currency',
            currency: 'HTG'
        });
    }

    // Fonction existante pour les paiements en attente
    async function loadPayments() {
        listContainer.innerHTML = '<p style="text-align: center; padding: 20px;">Loading pending payments...</p>';
        
        try {
            const response = await fetch('client-payments');
            
            if (!response.ok) {
                if (response.status === 401) {
                     listContainer.innerHTML = '<p style="text-align: center; padding: 20px;">Authentication error. Please log in again.</p>';
                     return;
                }
                throw new Error(`HTTP Error: ${response.status}`);
            }
            
            const reservations = await response.json();
            listContainer.innerHTML = ''; 
            
            if (reservations.length === 0) {
                listContainer.innerHTML = '<p style="text-align: center; padding: 20px;">No pending payments found.</p>';
                return;
            }

            reservations.forEach(res => {
                const article = document.createElement('article');
                article.className = 'reservation-item';
                
                const formattedDateRange = formatDateRange(res.checkIn, res.checkOut);
                const statusClass = getStatusClass(res.status);
                const formattedPrice = formatCurrency(res.totalPrice);

                // Create the HTML for the item, including price and Pay button
                article.innerHTML = `
                    <img src="https://placehold.co/120x120/EBF5FF/808080?text=Hotel" alt="Hotel Image">
                    
                    <div class="item-details">
                        <h4>${res.roomName}</h4>
                        <p>#${res.roomNumber} | ${formattedDateRange}</p>
                        <p style="font-weight: 600; color: var(--text-dark); margin-top: 4px;">Total: ${formattedPrice}</p>
                    </div>
                    
                    <span class="status-badge status-${statusClass}">${res.status}</span>
                    
                    <a href="initiate-payment?reservation_id=${res.id}" 
                       class="pay-button-img-container" 
                       style="margin-left: 10px; width: 80px; height: 50px;"> <img src="images/cash.png" alt="Pay with MonCash" style="width: 100%; height: 100%; object-fit: contain;">
                    </a>
                `;
                listContainer.appendChild(article);
            });

        } catch (error) {
            console.error('Failed to load payments:', error);
            listContainer.innerHTML = '<p style="text-align: center; padding: 20px;">Could not load payments. Please try again later.</p>';
        }
    }
    
    // Pour l'historique des paiements
    
    async function loadPaymentHistory() {
        historyContainer.innerHTML = '<p style="text-align: center; padding: 20px;">Loading payment history...</p>';
        
        try {
            const response = await fetch('payment-history'); 
            
            if (!response.ok) {
                // ... (gestion des erreurs existante) ...
                if (response.status === 401) {
                     historyContainer.innerHTML = '<p style="text-align: center; padding: 20px;">Authentication error. Please log in again.</p>';
                     return;
                }
                throw new Error(`HTTP Error: ${response.status}`);
            }
            
            const payments = await response.json();
            historyContainer.innerHTML = ''; 
            
            if (payments.length === 0) {
                historyContainer.innerHTML = '<p style="text-align: center; padding: 20px;">No payment history found.</p>';
                return;
            }

            payments.forEach(p => {
                const article = document.createElement('article');
                article.className = 'reservation-item';
                
                const formattedDateRange = formatDateRange(p.checkIn, p.checkOut);
                const formattedPrice = formatCurrency(p.amount);
                const formattedPaymentDate = formatPaymentDate(p.paymentDate);

                // Ajout du bouton d'impression avec des 'data-attributes'
                article.innerHTML = `
                    <img src="https://placehold.co/120x120/E3FCEC/1E864C?text=Paid" alt="Paid Reservation">
                    
                    <div class="item-details">
                        <h4>${p.roomType}</h4>
                        <p>#${p.roomNumber} | ${formattedDateRange}</p>
                        <p style="font-weight: 600; color: var(--text-dark); margin-top: 4px;">Paid: ${formattedPrice}</p>
                    </div>
                    
                    <span class="status-badge status-confirmed">Paid on ${formattedPaymentDate}</span>
                    
                    <button class="btn-print-receipt" 
                            title="Imprimer le reçu"
                            data-room-type="${p.roomType}"
                            data-room-number="${p.roomNumber}"
                            data-date-range="${formattedDateRange}"
                            data-price="${formattedPrice}"
                            data-payment-date="${formattedPaymentDate}"
                            data-check-in="${p.checkIn}"
                            data-check-out="${p.checkOut}"
                            >
                        <span class="material-icons">print</span>
                    </button>
                `;
                historyContainer.appendChild(article);
            });

        } catch (error) {
            console.error('Failed to load payment history:', error);
            historyContainer.innerHTML = '<p style="text-align: center; padding: 20px;">Could not load payment history. Please try again later.</p>';
        }
    }

    // Pour generer le PDF
    function generatePDF(data) {
        // Initialise jsPDF
        const { jsPDF } = window.jspdf;
        const doc = new jsPDF();
        
        // Récupère le logo depuis le JSP
        const logoImg = document.getElementById('hotel-logo-for-pdf');

        // le logo
        if (logoImg) {
            try {
                doc.addImage(logoImg, 'PNG', 15, 10, 50, 20); 
            } catch (e) {
                console.error("Erreur lors de l'ajout du logo:", e);
                doc.text("Logo de l'Hôtel", 15, 20); // Fallback
            }
        } else {
            doc.text("Logo de l'Hôtel", 15, 20); // Fallback
        }

        // Titre du document
        doc.setFontSize(22);
        // Aligne le titre au centre (105mm = centre d'une page A4 de 210mm)
        doc.text("Reçu de Paiement", 105, 45, { align: 'center' });

        // Détails du paiement
        doc.setFontSize(12);
        doc.line(15, 55, 195, 55); // Ligne horizontale

        // Utilise une mise en page simple (Label à gauche, Donnée à droite)
        const startXLabel = 15;
        const startXData = 70;
        let currentY = 65;

        doc.setFont("helvetica", "bold");
        doc.text("Chambre:", startXLabel, currentY);
        doc.setFont("helvetica", "normal");
        doc.text(`${data.roomType} (N° ${data.roomNumber})`, startXData, currentY);
        
        currentY += 10;
        doc.setFont("helvetica", "bold");
        doc.text("Séjour:", startXLabel, currentY);
        doc.setFont("helvetica", "normal");
        doc.text(data.dateRange, startXData, currentY);
        
        currentY += 10;
        doc.setFont("helvetica", "bold");
        doc.text("Client:", startXLabel, currentY);
        doc.setFont("helvetica", "normal");
        doc.text(data.clientName, startXData, currentY);

        currentY += 10;
        doc.setFont("helvetica", "bold");
        doc.text("Montant Payé:", startXLabel, currentY);
        doc.setFont("helvetica", "normal");
        
        let cleanPrice = data.price
            .replace(/\s/g, ' ')         // remplace tous les espaces spéciaux par des espaces simples
            .replace(/[^\d,.\sG]/g, '')  // supprime les symboles non imprimables
            .replace(/\s+G$/, ' G'); 
        doc.text(cleanPrice.trim(), startXData, currentY);

        currentY += 10;
        doc.setFont("helvetica", "bold");
        doc.text("Date de Paiement:", startXLabel, currentY);
        doc.setFont("helvetica", "normal");
        doc.text(data.paymentDate, startXData, currentY);

        doc.line(15, currentY + 10, 195, currentY + 10); // Ligne horizontale
        
        // Pied de page
        currentY += 20;
        doc.setFontSize(10);
        doc.text("Merci d'avoir choisi notre hôtel.", 105, currentY, { align: 'center' });
        
        // Sauvegarder le fichier
        // Génère un nom de fichier unique
        const fileName = `recu-hotel-${data.roomNumber}-${data.checkIn}.pdf`;
        doc.save(fileName);
    }

    // Ecouteur d'événements pour les clics sur l'icone
    historyContainer.addEventListener('click', (e) => {
        // Trouve le bouton le plus proche qui a été cliqué
        const printButton = e.target.closest('.btn-print-receipt');
        
        if (printButton) {
            e.preventDefault(); // Empeche toute action par defaut
            
            // Récupère toutes les données 'data-*' du bouton
            const data = printButton.dataset;
            // recuperer le nom du client a partir de la session
            data.clientName = `${clientFirstName} ${clientLastName}`;
            
            // Appelle la fonction de génération de PDF
            generatePDF(data);
        }
    });
    // Chargement initial
    loadPayments();
    loadPaymentHistory(); 
    
});
