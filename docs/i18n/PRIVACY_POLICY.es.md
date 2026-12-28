# Política de Privacidad — BeadCheck

**Fecha de vigencia:** 28 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contacto:** maanindersinghsidhu@gmail.com

## 1. Arquitectura Offline-First

La calculadora principal de parámetros de soldadura, el visualizador interactivo de perfiles de cordón, la guía de defectos y el almacenamiento local de recetas operan 100% offline en tu dispositivo sin requerir cuenta ni conexión a internet.

## 2. Acceso a Cámara y Fotos

- Los permisos de cámara y selección de galería se usan exclusivamente cuando decides capturar o seleccionar la foto de un cordón de soldadura para el análisis Pro de IA.
- Al usar el diagnóstico en vivo de Gemini 2.5 Flash (Pro), la foto seleccionada y los parámetros activos se envían de forma segura a Firebase AI Logic únicamente para generar tu resultado diagnóstico y no se venden ni utilizan con fines publicitarios.

## 3. Cuenta Opcional y Sincronización en la Nube

- Iniciar sesión con Google (mediante Android Credential Manager y Firebase Authentication) es estrictamente opcional.
- Si inicias sesión y habilitas la sincronización de flota, los perfiles de tus máquinas, recetas y auditorías se almacenan en tu ruta de usuario aislada en Cloud Firestore (`fleet-04-maani` / `bead-check`) exclusivamente como respaldo multipantalla.

## 4. Suscripciones y Pagos

Las compras dentro de la aplicación (`beadcheck_pro_monthly`, `beadcheck_pro_yearly`, `beadcheck_pro_lifetime`) son procesadas por Google Play Billing. Northfield Software LTD no recopila ni almacena números de tarjetas de pago.

## 5. Eliminación de Datos y Solicitudes

Puedes cerrar sesión o eliminar recetas y máquinas guardadas dentro de la aplicación en cualquier momento, o enviar un correo a `maanindersinghsidhu@gmail.com` para solicitar la eliminación de registros sincronizados en la nube.
