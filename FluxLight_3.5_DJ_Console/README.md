# Flux Light 3.5 — DJ Deck + vocal envelope

Proyecto Android/Kotlin para tiras RGB convencionales y controladores BLE compatibles con la familia usada por Lotus Lantern.

## Cambios de 3.5

- Consola DJ rediseñada como deck independiente: 12 pads grandes, distribución de 4 × 3 y pantalla completa al girar el teléfono a horizontal.
- La consola se superpone al Music Sync: los pads no reinician la captura ni detienen el análisis de la canción.
- Nuevos pads: ola, brillo, paleta de portada, doble impacto y ambiente, además de flash, pulso, color, apagón, estrobo 2 Hz e impacto.
- Respuesta musical más ágil: ataque de nivel más rápido y liberación suavizada para evitar que la iluminación se sienta lenta.
- Envolvente vocal estimada con ataque rápido y desvanecimiento lento. Cuando la actividad de medios compatible con voz se mantiene, la salida sube a brillo casi máximo y después cae gradualmente.
- Versión Android actualizada a 3.5 (versionCode 10).
- Se conserva el servicio BLE y el procesamiento local de audio.

## Sobre «Reina Pepiada»

El efecto está diseñado para reaccionar a vocales sostenidas como «AHHHH» y «COSAAAS»: subir rápidamente el brillo y dejarlo desvanecer conforme disminuye la señal vocal estimada.

**Límite técnico:** la app no reconoce las palabras «AHHHH» o «COSAAAS». Sin separación de fuentes o un modelo de reconocimiento vocal, el teléfono solo puede estimar actividad vocal mediante el espectro. Guitarras, sintetizadores y otros instrumentos en frecuencias parecidas pueden activar parcialmente el efecto. Hay que probarlo con la canción real y ajustar el umbral con un registro de audio.

## Seguridad

- El estrobo de la consola está limitado a 2 Hz. Evítalo si las luces intermitentes te causan molestias.
- Las tiras RGB convencionales son una sola zona: no pueden mostrar animaciones espaciales por píxel si el hardware no es direccionable.

## Estructura del proyecto

El proyecto Android está en `FluxLight_v1/FluxLight`. El workflow del repositorio busca esa carpeta dentro de `FluxLight_3.4_DJ_Inteligente`.

Para actualizar el repositorio, reemplaza el contenido de la carpeta `FluxLight_3.4_DJ_Inteligente` con los archivos `FluxLight_v1` de este paquete. Conserva el `.github/workflows/build-apk.yml` de la raíz del repositorio o reemplázalo por el workflow incluido si quieres que busque automáticamente el proyecto dentro de esa carpeta.
