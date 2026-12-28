# Política de Privacidade do NotanView

**Data de Vigência:** 28 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (`support@northfieldsoftware.co.uk`)  
**Endereço:** 89 Queens Head Road, Birmingham, Reino Unido

## 1. Funcionamento Offline e Permissões Mínimas
O NotanView foi projetado para funcionar 100% offline, sem anúncios e sem rastreadores de publicidade de terceiros.
- **Câmera (`android.permission.CAMERA`):** Usada estritamente no dispositivo para renderizar mapas de valores de luminância em tempo real e capturar estudos de campo locais. Os quadros brutos da câmera nunca são enviados sem a sua ação explícita.
- **Armazenamento Local:** Estudos capturados, cartões de paleta de pigmentos e preferências são armazenados localmente no seu dispositivo usando Room e DataStore.

## 2. Sincronización em Nuvem e Crítica por IA Opcionais (Pro)
- **Login Opcional com o Google:** O login nunca é obrigatório. Se você optar por ativar a Sincronização do Caderno nas Configurações, o Firebase Authentication (`notan-view-35949`) e o Cloud Firestore (`notan-view`) armazenam apenas os metadatos dos seus próprios estudos e notas de pigmentos em seu documento de usuário privado.
- **Crítica de Valores por IA (Gemini 2.5 Flash via Firebase AI Logic):** Quando você toca explicitamente em *Analisar massas de valores (IA)*, apenas a miniatura do estudo selecionada e as métricas de distribuição de valores são enviadas para gerar a crítica.
- **Faturamento do Google Play:** Compras no aplicativo e assinaturas são processadas exclusivamente pelo Google Play Billing.

## 3. Exclusão de Dados e Contato
Você pode excluir estudos individuais e cartões de pigmentos diretamente no aplicativo, sair da conta a qualquer momento ou entrar em contato com `support@northfieldsoftware.co.uk` para solicitar a exclusão de registros na nuvem.
