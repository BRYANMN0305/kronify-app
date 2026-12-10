# Kronify - Manual de Entrega

## Aplicación móvil Android (Kotlin + Jetpack Compose)

### Descripción
Kronify es una aplicación móvil diseñada para que pequeños y medianos negocios de servicios gestionen su agenda, servicios, equipo y relación con clientes. La app está construida en Kotlin con Jetpack Compose, arquitectura MVVM, Hilt para inyección de dependencias y Retrofit para consumir la API REST.

### Requisitos previos
- Android Studio 2024.3.2 o superior
- JDK 17
- Emulador o dispositivo físico con Android 13 (API 35) o superior
- Conexión a internet para consumir el backend en `https://kronify-apis.duckdns.org/`

### Cómo ejecutar la aplicación
1. Clonar o abrir el repositorio en Android Studio.
2. Verificar que `local.properties` apunte al SDK correcto (ya configurado).
3. Ejecutar `./gradlew :app:assembleDebug` para generar el APK de debug.
4. Instalar el APK en el emulador o dispositivo:
   ```bash
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```
5. Levantar el emulador:
   ```bash
   emulator -avd Medium_Phone_API_35 -no-window -no-audio -no-boot-anim -gpu swiftshader_indirect
   ```
6. Iniciar la aplicación y usar las credenciales de prueba:
   - Correo: `demo.negocio@kronify.com`
   - Contraseña: `Kronify2026`

### Cambiar la URL del backend
La app apunta por defecto a `https://kronify-apis.duckdns.org/`. Para conectar a un backend local:
- Modificar el archivo `app/src/main/java/com/kronifyapp/di/UseCaseModule.kt` o el endpoint base en la clase `AppointmentApi` y los demás APIs.
- Asegurarse de agregar `android:usesCleartextTraffic="true"` en `AndroidManifest.xml` si el backend usa HTTP.
- Recompilar y reinstalar el APK.

### Cuentas de prueba
| Rol | Correo | Contraseña |
|-----|--------|------------|
| Dueño/Negocio | `demo.negocio@kronify.com` | `Kronify2026` |
| Empleado | (creado bajo el negocio dueño) | `Kronify2026` |
| Cliente | `laura.gomez@example.com` | (cita pública, sin login) |

### Módulos implementados
1. Autenticación (login/registro)
2. Onboarding (registro de negocio y configuración inicial)
3. Agenda / Calendario (visualización y gestión de citas)
4. Servicios (crear y administrar servicios)
5. Horarios (configurar disponibilidad y empleados)
6. Equipo (invitar y gestionar miembros)
7. Reseñas (consultar opiniones de clientes)
8. Plan (ver y gestionar suscripción)
9. Perfil (datos personales y del negocio)
10. Seguridad (cambiar contraseña)
11. Notificaciones (configurar alertas push)
12. Ayuda (FAQ y contacto)

### Estructura de capturas (docs/manual/capturas/)
Las capturas de pantalla fueron automáticas mediante `adb shell screencap` y `adb shell uiautomator dump`. Están ordenadas en `01-intro.png` hasta `26-agenda-detail.png` y acompañan al `USER_MANUAL.md`.

### Nota importante
El informe parcial (`Informe_Kronify_Parcial_Final.docx`) contiene información incorrecta sobre el stack tecnológico (carece Python/FastAPI). El backend real es **Kotlin + Spring Boot 4.1 + MySQL**. Esto debe corregirse en cualquier entrega futura.
