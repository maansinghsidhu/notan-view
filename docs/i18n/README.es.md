# NotanView — Buscador de Valores y HUD de Composición al Aire Libre

**NotanView** (`com.northfield.notanview`) es un visor de pintura y dibujo al aire libre dedicado, desarrollado con Kotlin nativo y Jetpack Compose.

## Características Principales
- **Visor Tonal en Vivo:** Notan de 2 pasos en tiempo real (rueda de umbral blanco/negro ajustable), mapas de valor Munsell de 3/5/9 pasos y filtros aisladores ópticos rojo y verde.
- **Retículas de Composición Interactivas:** Regla de tercios, espiral áurea rotativa y reflejada, diagonales barroca y siniestra, y máscaras de recorte `1:1.414` / `4:5` / `16:9` / `1:1`.
- **Superpoderes de Campo para Guantes:** Obturador con teclas de volumen físicas, baldosa de ajustes rápidos, accesos directos del lanzador y widget de inicio Jetpack Glance.
- **Tarjetas de Paleta de Pigmentos:** Registra proporciones de tubos de acuarela, gouache u óleo y notas de papel sin conexión junto a cada lugar.
- **100% Gratis sin Conexión y Pro Comercial:** Versión básica completamente gratuita sin anuncios ni inicios de sesión obligatorios. El modo Pro desbloquea la crítica de masas de valores de Gemini 2.5 Flash, hojas de estudio de campo PDF imprimibles, escalas de valor personalizadas de 2 a 12 pasos y sincronización opcional en la nube de Google.

## Compilación
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```
