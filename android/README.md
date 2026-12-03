# JARVIS para Android

Aplicación Android nativa de JARVIS, desarrollada con Kotlin y Jetpack Compose.

## Conexión directa con Google Gemini

La aplicación Android realiza las solicitudes directamente a la API REST de Gemini (generateContent) mediante HTTPS. No necesita Cloudflare Worker, FreeLLMAPI, Node.js ni Termux para conversar con el modelo.

En el primer uso, abre CONFIGURAR CLAVE API e introduce tu clave de Gemini. La clave se cifra en el dispositivo con AES-GCM y una clave generada y protegida por Android Keystore. El texto de la clave no se guarda en SharedPreferences ni en el repositorio. Puedes eliminarla desde la misma pantalla de configuración.

Modelo configurado: gemini-3.8-flash.

## Aviso de seguridad importante

El cifrado local protege la clave almacenada en reposo, pero no convierte una clave de API incluida o utilizada por una aplicación cliente en un secreto imposible de extraer. Una persona con control técnico del dispositivo, acceso al proceso de la app o una versión modificada podría recuperar o reutilizar la clave. No compartas el APK con otras personas si utiliza tu clave personal; revisa periódicamente el uso y las cuotas en Google AI Studio. No publiques la clave en GitHub, capturas, mensajes ni registros.

La aplicación envía la clave directamente a Google mediante HTTPS en el encabezado x-goog-api-key. No la envía a Cloudflare. No habilites facturación ni límites de gasto sin revisarlo con tu padre, madre o tutor.

## Construcción

GitHub Actions compila la variante APK de depuración. La app requiere Android 8.0 (API 26) o posterior.

## Próximas etapas

1. Probar la conversación de texto con Gemini desde el teléfono.
2. Añadir reconocimiento y síntesis de voz.
3. Evaluar activación por palabra clave, teniendo en cuenta batería y restricciones de Android.
4. Añadir memoria local con controles para consultar y borrar datos.
5. Implementar captura de pantalla mediante MediaProjection, siempre con permiso del usuario.
6. Implementar automatización mediante AccessibilityService, activada explícitamente por el usuario.
7. Solicitar confirmación antes de enviar, comprar, borrar o modificar ajustes sensibles.
