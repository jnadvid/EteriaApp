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

## Catálogo (73 presets)

- **Sesiones** (20): programas listos para usar con duración, capa de ruido y
  ambiente precargados — dormir, siesta, calma exprés, estudio, trabajo profundo,
  meditación, creatividad, lectura, recuperación, lluvia nocturna, hoguera, noche
  en el campo, arroyo, viento, latido de calma, viaje chamánico, sueño lúcido,
  Focus 10 completa, etc.
- **Bandas cerebrales** (14): Delta profundo (1 Hz) → Gamma alto (50 Hz), con
  sub-bandas (delta-theta, SMR, beta bajo/alto…)
- **Resonancia terrestre** (6): Schumann (7.83 Hz) y armónicos (14.3 / 20.8 / 27.3 / 33.8 Hz), OM (136.1 Hz)
- **Frecuencias Solfeggio** (9): 174 → 963 Hz
- **Chakras** (7): afinación planetaria/OM de raíz a corona
- **Estados Gateway** (7, experimentales): Focus 10, 12, 15/21 (portadora 2877.3 Hz), 21, 23, 24-26, 27
- **Paranormal y psíquico** (10, experimentales): sueños lúcidos, proyección astral,
  visión remota, telepatía, intuición, tercer ojo/pineal, kundalini, manifestación,
  yo superior, regresión / vidas pasadas

Las categorías Solfeggio, Chakras, Gateway y Paranormal muestran un aviso explícito
de que sus efectos **no tienen validación científica**.

## Sonidos ambientales sintetizados

Además del ruido rosa y marrón, la capa ambiental ofrece ocho lechos generados
por software (sin archivos de audio): oleaje, lluvia con gotas individuales,
viento con ráfagas, arroyo con borboteo, hoguera con chasquidos, noche con
grillos y latido cardíaco en reposo (~57 ppm).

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
