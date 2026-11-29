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
