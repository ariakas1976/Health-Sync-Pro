# Activities / Health Sync Pro

Aplicación Android nativa (Kotlin + XML + Activities) que lee **pasos, distancia, pulso y sueño** desde Health Connect, guarda resúmenes locales y permite sincronización manual o diaria.

## Compilar
1. Instala JDK 17 y Android SDK 35.
2. Ejecuta `./gradlew assembleDebug`.
3. APK: `app/build/outputs/apk/debug/app-debug.apk`.

Al subir el repositorio a GitHub, el flujo **Android CI** compila, prueba, ejecuta lint y publica el APK como artefacto.

## Uso
- Android 14+: Health Connect está integrado en el sistema.
- Android 8–13: instala Health Connect de Google Play.
- Concede los cuatro permisos de lectura y pulsa **Sincronizar últimos 7 días**.

## Huawei Health
Huawei Health no ofrece acceso directo universal a apps independientes. Para un reloj Huawei, conecta Huawei Health con Health Connect si la versión/región lo permite. La integración directa con Huawei Health Kit requiere cuenta de desarrollador Huawei, App ID, certificado de firma, aprobación de permisos y configuración en AppGallery Connect; esos secretos no se incluyen en el repositorio.

## Privacidad
Los datos quedan en Room dentro del dispositivo. No hay analítica, anuncios, servidor ni permisos de escritura. Para publicar, añade política de privacidad, ficha de seguridad de datos e iconos propios.

## Arquitectura
- `MainActivity`: permisos y sincronización manual.
- `HistoryActivity`: historial local.
- `SettingsActivity`: trabajo periódico con WorkManager.
- `HealthRepository`: paginación y lectura de Health Connect.
- `Room`: resúmenes de sincronización.
