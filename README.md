# IntervalsSyncAndroid

Reconstrucción limpia basada en el APK, `MainActivity.kt` y el ZIP recuperados.

## Funciones
- Actividades: Intervals.icu → Strava y Runalyze.
- Salud: Intervals.icu wellness → Runalyze para HRV, FC en reposo, sueño, presión arterial, glucosa, temperatura y estado mental.
- Duplicados persistentes con SharedPreferences.
- `HTTP 422` que contiene `duplicate` se marca como omitido, no como error.
- Diagnóstico con fecha, endpoint, HTTP, mensaje y payload.
- Mensajes de conexión independientes.

## Compilar
Java 17 y Android SDK 35. Ejecuta `./gradlew assembleDebug`.

## Autenticación
- Intervals: Basic Auth con usuario `API_KEY` y contraseña igual a la clave personal.
- Runalyze: cabecera `token`, sin Bearer.
- Strava: renovación por Client ID, Client Secret y Refresh Token.

## Nota
La prueba de Runalyze usa `GET /activities/uploads/1`: 401/403 indica token inválido; otras respuestas confirman que el token fue aceptado. La hora wellness usa `date_time` si Intervals la proporciona y, como compatibilidad con el código recuperado, usa 08:00Z si solo existe una fecha.
