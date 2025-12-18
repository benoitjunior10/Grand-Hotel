
const chatBtn = document.getElementById('chat-btn');
const chatbox = document.getElementById('chatbox');
const sendBtn = document.getElementById('send-btn');
const msgInput = document.getElementById('msg-input');
const chatBody = document.getElementById('chat-body');

chatBtn.addEventListener('click', () => {
  chatbox.style.display = (chatbox.style.display === 'flex') ? 'none' : 'flex';
});

sendBtn.addEventListener('click', sendMessage);
msgInput.addEventListener('keypress', e => {
  if (e.key === 'Enter') sendMessage();
});

function sendMessage() {
  const msg = msgInput.value.trim();
  if (msg === "") return;

  // Afficher le message utilisateur
  const userMsg = document.createElement('div');
  userMsg.classList.add('message', 'user-message');
  userMsg.textContent = msg;
  chatBody.appendChild(userMsg);
  chatBody.scrollTop = chatBody.scrollHeight;
  msgInput.value = "";

  // Ajouter un loader pendant le traitement
  const loader = document.createElement('div');
  loader.classList.add('loader');
  chatBody.appendChild(loader);
  chatBody.scrollTop = chatBody.scrollHeight;

  // Envoi au serveur (Servlet)
  fetch('ChatServlet', {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: 'message=' + encodeURIComponent(msg)
  })
  .then(res => res.text())
  .then(data => {
    loader.remove(); // Supprimer le loader
    const aiMsg = document.createElement('div');
    aiMsg.classList.add('message');
    aiMsg.textContent = data;
    chatBody.appendChild(aiMsg);
    chatBody.scrollTop = chatBody.scrollHeight;
  })
  .catch(err => {
    loader.remove();
    const errMsg = document.createElement('div');
    errMsg.classList.add('message');
    errMsg.textContent = "⚠️ Erreur de connexion au serveur";
    chatBody.appendChild(errMsg);
  });
}
