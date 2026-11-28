# JARVIS AI

Asistente personal multiplataforma en desarrollo.

## Versión 0.2 — Conexión inicial con Gemini
- Interfaz adaptable a Android y escritorio.
- Conversación mediante texto.
- Reconocimiento de voz y lectura en voz alta cuando el navegador los admite.
- Backend en Cloudflare Workers para mantener la clave de Gemini fuera del navegador.
- Personalidad formal y profesional en español.

## Configuración de Cloudflare
1. El Worker usa el archivo `worker.js`.
2. En Cloudflare, abre el Worker `jarvis-ia-core`.
3. Ve a **Settings → Variables and Secrets → Add**.
4. Selecciona el tipo **Secret**.
5. Nombre: `GEMINI_API_KEY`.
6. Valor: pega la clave de Google AI Studio y pulsa **Deploy**.

No guardes la clave API en GitHub ni en `app.js`.

## Ejecutar
Abre `index.html` en un navegador moderno o publica el repositorio con GitHub Pages.

## Seguridad y límites
Este es un prototipo personal. La restricción CORS ayuda a limitar el uso desde otros sitios, pero no autentica a cada visitante ni impide solicitudes automatizadas. No publiques el enlace del Worker ampliamente; revisa los límites y el consumo de la API. Mantén la cuenta en el nivel gratuito y no habilites facturación sin la revisión de tu padre, madre o tutor.

## Próximas etapas
1. Mejorar protección contra abuso y límites de solicitudes.
2. Añadir memoria persistente con controles de privacidad.
3. Añadir modo offline limitado.
4. Crear integración de escritorio y Android.

## Compatibilidad
La interfaz está pensada para navegadores modernos. Windows 7 puede tener limitaciones por la antigüedad de sus navegadores; Android moderno será el entorno principal de pruebas.
