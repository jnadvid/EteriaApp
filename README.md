# Eteria Sync

Aplicación Android nativa que genera estimulación auditiva para inducir arrastre
de frecuencia cerebral (Frequency Following Response) mediante **batidos
binaurales** y **tonos isocrónicos**. Se inspira en el método Hemi-Sync descrito
en el documento desclasificado *"Analysis and Assessment of the Gateway Process"*
(US Army, 1983).

Toda la señal se **sintetiza por software en tiempo real** (no hay audio
pregrabado). La app funciona en local, sin conexión y sin servicios en la nube.

## Principio técnico

Las frecuencias cerebrales objetivo (1–40 Hz) están por debajo del umbral
audible, así que no se reproducen directamente:

- **Binaural**: cada oído recibe una portadora distinta (F y F + batido). El
  cerebro percibe la diferencia como un batido a la frecuencia objetivo.
  *Requiere auriculares estéreo.*
- **Isocrónico**: una sola portadora con modulación de amplitud (encendido/apagado
  suave) a la frecuencia objetivo. Funciona con o sin auriculares.

## Stack

- Kotlin · Jetpack Compose · Material 3
- Audio en tiempo real con `AudioTrack` (44100 Hz, 16 bits, estéreo, streaming)
- Foreground Service con notificación de controles (play/pausa/stop, tiempo restante)
- Arquitectura MVVM: `AudioEngine` desacoplado de la UI vía `PlaybackController` y `StateFlow`
- minSdk 26 · targetSdk 34

## Estructura

```
app/src/main/java/com/eteria/gateway/
  audio/
    AudioEngine.kt        // síntesis binaural e isocrónica en tiempo real
    NoiseGenerator.kt     // ruido rosa, marrón y oleaje
    PlaybackController.kt // estado compartido UI <-> servicio
    PlaybackService.kt    // foreground service + notificación
    PlaybackState.kt
  data/
    Preset.kt
    PresetRepository.kt   // catálogo de presets
  ui/
    PresetListScreen.kt / PresetDetailScreen.kt / PlayerScreen.kt / InfoScreen.kt
    SafetyDisclaimer.kt / WaveVisualizer.kt / theme/
  MainActivity.kt
  PlayerViewModel.kt
```

## Presets

- **Bandas cerebrales**: Delta profundo (1 Hz), Delta (2 Hz), Delta-Theta (3.5 Hz),
  Theta bajo/medio/alto (4.5–7 Hz), Alfa bajo (8 Hz), Alfa (10 Hz), SMR (12.5 Hz),
  Beta bajo/medio/alto (15–25 Hz), Gamma (40 Hz), Gamma alto (50 Hz)
- **Resonancia terrestre**: Schumann (7.83 Hz) y armónicos (14.3 / 20.8 / 27.3 / 33.8 Hz), OM (136.1 Hz)
- **Frecuencias Solfeggio**: 174, 285, 396, 417, 528, 639, 741, 852, 963 Hz
- **Chakras**: afinación planetaria/OM de los 7 chakras (raíz → corona)
- **Estados Gateway** (experimentales): Focus 10, 12, 15/21 (portadora 2877.3 Hz), 21, 23, 24-26, 27
- **Paranormal y psíquico** (experimentales): sueños lúcidos, proyección astral,
  visión remota, telepatía, intuición, tercer ojo/pineal, kundalini, manifestación,
  yo superior, regresión / vidas pasadas

Las categorías Solfeggio, Chakras, Gateway y Paranormal muestran un aviso explícito
de que sus efectos **no tienen validación científica**.

## Encuadre honesto

La app separa lo verificable (generación de tonos, arrastre de frecuencia como
fenómeno medible, efectos de relajación con evidencia parcial) de lo **no
validado científicamente** (salida del cuerpo, percepción remota, fenómenos
paranormales). Los estados Gateway se presentan como experienciales, no como
resultados garantizados, y muestran un aviso explícito.

## Seguridad

No usar con epilepsia/convulsiones/trastornos neurológicos sin consultar a un
médico; no usar al conducir; el modo binaural requiere auriculares; mantener un
volumen cómodo. No es un dispositivo médico.

## Compilar

```
./gradlew assembleDebug
```

Requiere el Android SDK (con `compileSdk 34`) configurado vía `ANDROID_HOME` o
`local.properties`.
