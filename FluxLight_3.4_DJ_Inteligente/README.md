# Flux Light 3.4 — paquete de desarrollo

Proyecto Android/Kotlin para tiras RGB convencionales y controladores BLE compatibles con la familia usada por Lotus Lantern.

## Cambios de esta versión

- Modo musical **Inteligente**: compara graves, actividad de medios/voz estimada e instrumentos/agudos y prioriza el rasgo dominante en cada instante.
- Selector principal reducido a cinco perfiles: Inteligente, Graves, Voz estimada, Instrumentos y Concierto. Los ajustes finos quedan en Ajustes.
- Drops con un acento breve y regreso a la paleta del álbum; se eliminó la secuencia aleatoria de arcoíris/estrobo que podía parecer un falso drop.
- Consola DJ con seis pads (flash, pulso, color, apagón, estrobo 2 Hz e impacto). Los pads se superponen al Music Sync y no reinician la captura de audio.
- Al girar el teléfono a horizontal se abre la pestaña DJ; al volver a vertical regresa a Música.
- Interfaz y pestañas principales en español, con fondo geométrico discreto y colores derivados de la portada.
- Se conserva el protocolo BLE y el análisis de audio local. No requiere conexión a internet durante el uso normal.

## Límites importantes

- "Voz estimada" no separa la voz de guitarra, sintetizador u otros instrumentos. Es una estimación basada en bandas de frecuencia; no equivale a reconocimiento de voz.
- El modo inteligente selecciona entre rasgos espectrales dominantes, no identifica instrumentos con certeza.
- Las tiras RGB convencionales son una sola zona: no pueden mostrar animaciones espaciales por píxel si el hardware no es direccionable.
- El estrobo de la consola DJ está limitado a 2 Hz. Evítalo si las luces intermitentes te causan molestias.

## Compilar con GitHub Actions

El proyecto Android está en `FluxLight_v1/FluxLight`. El workflow `.github/workflows/build-apk.yml` compila `gradle assembleDebug` y publica el artefacto `FluxLight-APK`.

1. Sube el contenido del ZIP a la raíz del repositorio, reemplazando los archivos anteriores.
2. Ejecuta **Actions → Build Flux Light APK → Run workflow** (o haz push a `main`).
3. Abre la ejecución terminada y descarga `FluxLight-APK`.

## Validación

Este entorno no dispone de Android SDK ni de Gradle, así que no puedo afirmar que el APK haya sido compilado aquí. El ZIP sí se valida estructuralmente; la compilación final debe confirmarse en GitHub Actions y el comportamiento BLE/audio debe probarse en el teléfono y la tira reales.
