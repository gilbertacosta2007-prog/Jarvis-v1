# JARVIS para Android

Este directorio inicia la versión Android nativa de JARVIS. Se mantiene separada del prototipo web actual.

## Estado: etapa 1 — base de la aplicación
- Proyecto Android nativo con Kotlin y Jetpack Compose.
- Pantalla inicial futurista.
- Identificador: `com.jarvis.assistant`.
- Android mínimo: 8.0 (API 26).
- No contiene claves API ni permisos sensibles todavía.

## Próximos módulos
1. Motor de conversación conectado al Worker seguro de Gemini.
2. Voz: reconocimiento y síntesis.
3. Activación por palabra clave, sujeta a las restricciones de Android y al consumo de batería.
4. Memoria local con controles para consultar y borrar datos.
5. Captura de pantalla mediante MediaProjection, siempre iniciada con permiso del usuario.
6. Automatización mediante AccessibilityService, activada explícitamente por el usuario.
7. Confirmación obligatoria antes de enviar, comprar, borrar o cambiar ajustes sensibles.

## Construcción
El workflow de GitHub Actions compila un APK de depuración. No se deben guardar claves API en el repositorio. La clave de Gemini debe permanecer en el Worker.


## Motor multimodelo FreeLLMAPI
La app Android ahora implementa un cliente OpenAI-compatible para `POST /v1/chat/completions`. Usa el modelo `auto` para que el router seleccione proveedores y aplique su fallback. La URL del servidor y la clave unificada se configuran dentro de la app; la clave se cifra con Android Keystore y no se incluye en Git.

FreeLLMAPI no es una API pública alojada automáticamente: debe ejecutarse en un equipo o en Termux en el mismo teléfono. En Termux, sigue la guía oficial del proyecto y deja el servidor activo. La URL predeterminada para la app en el mismo teléfono es `http://127.0.0.1:3001/v1`. Genera la clave unificada desde la página Keys del panel de FreeLLMAPI.

La app no almacena ni solicita las claves individuales de Google, Groq u otros proveedores. Esas se configuran directamente en FreeLLMAPI.

## HTTP local durante desarrollo
El manifiesto de `app/src/debug/AndroidManifest.xml` permite tráfico HTTP únicamente en la variante **debug**, para que el APK de pruebas pueda conectarse al servidor FreeLLMAPI local de Termux en `http://127.0.0.1:3001/v1`. La variante de lanzamiento no hereda este permiso y conserva la protección predeterminada de Android contra tráfico HTTP sin cifrar. Para un servidor remoto, usa HTTPS.
