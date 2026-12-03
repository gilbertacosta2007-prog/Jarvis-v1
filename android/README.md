# JARVIS para Android

Aplicación Android nativa de JARVIS, desarrollada con Kotlin y Jetpack Compose.

## Conexión con inteligencia artificial

La aplicación envía los mensajes al Cloudflare Worker de JARVIS:

`https://jarvis-v1.gilbertacosta2007.workers.dev/`

El Worker se comunica con Google Gemini y devuelve la respuesta a la aplicación. La clave `GEMINI_API_KEY` permanece como secreto en Cloudflare; no se incluye en el APK, en GitHub ni en el código Android.

La app no requiere FreeLLMAPI, Node.js, Termux, una clave unificada ni configurar una URL manualmente. Solo necesita conexión a Internet.

## Configuración del Worker

En Cloudflare, el Worker debe tener configurado el secreto `GEMINI_API_KEY` y estar desplegado con el archivo `worker.js` del repositorio. Nunca escribas la clave en archivos del repositorio ni la compartas en capturas o mensajes.

**Nota de seguridad:** el endpoint actual del Worker no autentica individualmente a cada instalación de la app. CORS no es un mecanismo de autenticación para aplicaciones móviles. Antes de distribuir públicamente el APK, añade límites de solicitudes y protección contra abuso en Cloudflare. Mantén el uso dentro de los límites gratuitos y no habilites facturación sin revisarlo con tu padre, madre o tutor.

## Construcción

GitHub Actions compila la variante APK de depuración. La app requiere Android 8.0 (API 26) o posterior.

## Próximas etapas

1. Probar la conversación de texto con Gemini.
2. Añadir reconocimiento y síntesis de voz.
3. Evaluar activación por palabra clave, teniendo en cuenta batería y restricciones de Android.
4. Añadir memoria local con controles para consultar y borrar datos.
5. Implementar captura de pantalla mediante MediaProjection, siempre con permiso del usuario.
6. Implementar automatización mediante AccessibilityService, activada explícitamente por el usuario.
7. Solicitar confirmación antes de enviar, comprar, borrar o modificar ajustes sensibles.
