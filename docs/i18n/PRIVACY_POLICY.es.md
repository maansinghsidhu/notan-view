# Política de Privacidad de NotanView

**Fecha de vigencia:** 28 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (`support@northfieldsoftware.co.uk`)  
**Dirección:** 89 Queens Head Road, Birmingham, Reino Unido

## 1. Funcionamiento sin Conexión y Permisos Mínimos
NotanView está diseñado para funcionar 100% sin conexión, sin anuncios y sin rastreadores publicitarios de terceros.
- **Cámara (`android.permission.CAMERA`):** Se utiliza estrictamente en el dispositivo para renderizar mapas de valores de luminancia en tiempo real y capturar estudios de campo locales. Los fotogramas de la cámara nunca se cargan sin su acción explícita.
- **Almacenamiento Local:** Los estudios capturados, las tarjetas de paleta de pigmentos y las preferencias se almacenan localmente en su dispositivo mediante Room y DataStore.

## 2. Sincronización en la Nube y Crítica por IA Opcionales (Pro)
- **Inicio de sesión opcional con Google:** El inicio de sesión nunca es obligatorio. Si decide habilitar la sincronización en Configuración, Firebase Authentication (`notan-view-35949`) y Cloud Firestore (`notan-view`) almacenan únicamente los metadatos de sus propios estudios y notas de pigmentos bajo su documento de usuario privado.
- **Crítica de Valores por IA (Gemini 2.5 Flash mediante Firebase AI Logic):** Cuando toca explícitamente *Analizar masas de valores (IA)*, solo la miniatura del estudio seleccionada y las métricas de distribución de valores se envían para generar la crítica.
- **Facturación de Google Play:** Las compras dentro de la aplicación y las suscripciones son procesadas exclusivamente por Google Play Billing.

## 3. Eliminación de Datos y Contacto
Puede eliminar estudios individuales y tarjetas de pigmentos directamente en la aplicación, cerrar sesión en cualquier momento o ponerse en contacto con `support@northfieldsoftware.co.uk` para solicitar la eliminación de registros en la nube.
