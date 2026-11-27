# IntervalsSyncAndroid

Proyecto Android nativo: Kotlin, XML, SDK 35, Java 17 y Gradle 8.9.

## Incluido
- Pantalla para guardar claves en `SharedPreferences`.
- Pruebas independientes para Intervals, Strava y Runalyze.
- Basic Auth de Intervals (`API_KEY:`), renovación de Strava y cabecera `token` de Runalyze.
- Almacén persistente de duplicados y tratamiento de `422 duplicate` como omitido.
- Diagnóstico con servicio, código, mensaje y payload.
- GitHub Actions que genera `app-debug.apk`.

## Compilar
1. Instala Android SDK 35 y Java 17.
2. Ejecuta `./gradlew assembleDebug`.

## Límite funcional importante
La petición original no define la fuente ni el esquema de los datos de salud, ni el rango/selector de actividades de Intervals, ni confirma los contratos JSON vigentes de cada endpoint `metrics/*`. Para evitar enviar datos inventados o incorrectos, el botón de sincronización queda protegido y muestra un aviso. `SyncManager.syncHealth()` es el punto de integración y ya implementa progreso, diagnóstico, persistencia y duplicados. Antes de activar la sincronización real, añade el adaptador de la fuente (por ejemplo Health Connect/Huawei) y valida los payloads con la documentación de Runalyze.

> Las claves se guardan en SharedPreferences según el requisito. Para producción se recomienda EncryptedSharedPreferences.
