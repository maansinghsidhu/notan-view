# NotanView — Visor de Valores e HUD de Composição ao Ar Livre

**NotanView** (`com.northfield.notanview`) é um visor dedicado à pintura e desenho ao ar livre, construído com Kotlin nativo e Jetpack Compose.

## Principais Recursos
- **Visor Tonal ao Vivo:** Notan em tempo real de 2 passos (disco de limiar preto/branco ajustável), mapas de valor Munsell de 3/5/9 passos e filtros isoladores ópticos vermelho e verde.
- **Retículas de Composição Interativas:** Regra dos terços, espiral áurea rotativa e espelhada, diagonales barroca e sinistra, e máscaras de corte `1:1.414` / `4:5` / `16:9` / `1:1`.
- **Superpoderes de Campo para Luvas:** Obturador pelas teclas físicas de volume, bloco de configurações rápidas, atalhos do inicializador e widget de tela inicial Jetpack Glance.
- **Cartões de Paleta de Pigmentos:** Registre proporções de tubos de aquarela, gouache ou óleo e notas de papel offline junto a cada local.
- **100% Grátis Offline e Pro Comercial:** Versão básica totalmente gratuita sem anúncios e sem login obrigatório. O Pro opcional desbloqueia crítica de massas de valores por Gemini 2.5 Flash, folhas de estudo de campo PDF imprimíveis, escalas de valor personalizadas de 2 a 12 passos e sincronização opcional na nuvem do Google.

## Compilação
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```
