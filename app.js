const form = document.getElementById('chat-form');
const input = document.getElementById('prompt');
const messages = document.getElementById('messages');
const state = document.getElementById('state');
const reactor = document.getElementById('reactor');
const voiceStatus = document.getElementById('voice-status');
const micButton = document.getElementById('mic');
const speakButton = document.getElementById('speak');

const API_URL = 'https://jarvis-v1.gilbertacosta2007.workers.dev';
let voiceEnabled = true;
let busy = false;

function addMessage(who, text) {
  const item = document.createElement('div');
  item.className = 'message ' + (who === 'user' ? 'user' : 'jarvis');
  const label = document.createElement('b');
  label.textContent = who === 'user' ? 'USTED' : 'JARVIS';
  const body = document.createElement('p');
  body.textContent = text;
  item.append(label, body);
  messages.appendChild(item);
  messages.scrollTop = messages.scrollHeight;
}

function speak(text) {
  if (!voiceEnabled || !('speechSynthesis' in window)) return;
  window.speechSynthesis.cancel();
  const utterance = new SpeechSynthesisUtterance(text);
  utterance.lang = 'es-ES';
  utterance.rate = 0.92;
  utterance.pitch = 0.88;
  window.speechSynthesis.speak(utterance);
}

async function respond(text) {
  if (busy) return;
  busy = true;
  state.textContent = 'PROCESANDO';
  voiceStatus.textContent = 'Conectando con JARVIS AI...';
  try {
    const controller = new AbortController();
    const timeoutId = setTimeout(() => controller.abort(), 30000);
    let response;
    try {
      response = await fetch(API_URL, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ message: text }),
        signal: controller.signal
      });
    } finally {
      clearTimeout(timeoutId);
    }
    const data = await response.json();
    if (!response.ok) {
      const diagnostic = data.diagnostic
        ? ` (HTTP ${data.diagnostic.httpStatus}; ${data.diagnostic.status}: ${data.diagnostic.message})`
        : '';
      throw new Error((data.error || 'No se pudo obtener una respuesta.') + diagnostic);
    }
    const answer = data.reply || 'No se recibió una respuesta válida.';
    addMessage('jarvis', answer);
    state.textContent = 'RESPUESTA GENERADA';
    voiceStatus.textContent = 'Conexión con IA activa';
    speak(answer);
  } catch (error) {
    const message = error.name === 'AbortError'
      ? 'La solicitud tardó más de 30 segundos. El servidor o Gemini no está respondiendo; vuelva a intentarlo más tarde.'
      : (error.message || 'No se pudo conectar con JARVIS.');
    addMessage('jarvis', message);
    state.textContent = 'ERROR DE CONEXIÓN';
    voiceStatus.textContent = 'Revise la conexión del servidor.';
  } finally {
    busy = false;
    setTimeout(() => {
      if (!busy && state.textContent !== 'ESCUCHANDO') state.textContent = 'EN ESPERA';
    }, 2200);
  }
}

form.addEventListener('submit', event => {
  event.preventDefault();
  const text = input.value.trim();
  if (!text || busy) return;
  addMessage('user', text);
  input.value = '';
  respond(text);
});

speakButton.addEventListener('click', () => {
  voiceEnabled = !voiceEnabled;
  speakButton.textContent = voiceEnabled ? '🔊 VOZ: ACTIVADA' : '🔇 VOZ: DESACTIVADA';
  if (!voiceEnabled && 'speechSynthesis' in window) window.speechSynthesis.cancel();
});

const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
if (SpeechRecognition) {
  const recognition = new SpeechRecognition();
  recognition.lang = 'es-ES';
  recognition.interimResults = false;
  recognition.maxAlternatives = 1;
  recognition.onstart = () => {
    state.textContent = 'ESCUCHANDO';
    voiceStatus.textContent = 'Escuchando...';
    reactor.style.filter = 'brightness(1.5)';
  };
  recognition.onresult = event => {
    const text = event.results[0][0].transcript;
    input.value = text;
    addMessage('user', text);
    respond(text);
  };
  recognition.onerror = event => {
    voiceStatus.textContent = 'No se pudo reconocer la voz: ' + event.error;
  };
  recognition.onend = () => {
    if (state.textContent === 'ESCUCHANDO') state.textContent = 'EN ESPERA';
    reactor.style.filter = '';
    if (voiceStatus.textContent === 'Escuchando...') voiceStatus.textContent = 'Entrada de voz lista';
  };
  micButton.addEventListener('click', () => {
    try { recognition.start(); }
    catch { voiceStatus.textContent = 'El micrófono ya está activo.'; }
  });
} else {
  micButton.disabled = true;
  micButton.textContent = 'VOZ NO DISPONIBLE';
  voiceStatus.textContent = 'Este navegador no admite reconocimiento de voz. Pruebe un navegador moderno.';
}
