# Manual de Usuario: Kronify

## Nombre de la aplicación
**Kronify**

## Para qué sirve y a quién va dirigida
Kronify es una aplicación móvil Android diseñada para que los pequeños y medianos negocios de servicios —barberías, centros de estética, consultorios, entrenadores personales y similares— gestionen su agenda, sus servicios, su equipo de trabajo y la relación con sus clientes de forma centralizada. La aplicación conecta con un backend Spring Boot que expone una API REST y utiliza una base de datos MySQL.

**Público objetivo:** Dueños de negocios (OWNER), empleados (EMPLOYEE) y clientes (CLIENT) que necesitan organizar citas, disponibilidad y servicios de manera práctica y móvil.

---

## Módulos de la aplicación

Kronify incluye los siguientes módulos, cubriendo todo el ciclo de vida de un negocio de servicios desde el registro hasta la gestión diaria:

---

### Módulo 1: Autenticación

**Nombre y propósito:** El módulo de Autenticación gestiona el acceso a la aplicación. Permite a los usuarios registrarse como nuevo negocio, iniciar sesión con correo y contraseña, y recuperar el acceso a su cuenta. Está compuesto por las pantallas de bienvenida, login y registro.

| Pantalla (en orden de uso) | Nombre | Explicación |
| :--- | :--- | :--- |
| `01-intro.png` | **Pantalla de bienvenida** | Al abrir la app por primera vez, se muestra el logo y la frase "Tu negocio, siempre a mano". El usuario debe aceptar los términos y la política de privacidad para continuar. |
| `02-register.png` | **Registro de negocio** | Formulario para crear la cuenta del negocio: nombre, categoría (ej. "Belleza y Estética"), teléfono, dirección y correo electrónico. El slug se genera automáticamente a partir del nombre (minúsculas, sin acentos). |
| `03-onboarding1.png` | **Onboarding paso 1** | Se solicitan datos del negocio: nombre, categoría, teléfono y dirección. El negocio queda registrado con plan Free. |
| `04-onboarding2.png` | **Onboarding paso 2** | Configuración del horario de trabajo: se eligen los días y franjas horarias (Lun 09:00–20:00, Mar–Vie 09:00–20:00, Dom cerrado, etc.). También se sube el logo del negocio. |
| `05-onboarding3.png` | **Onboarding paso 3** | Opcional: ingreso de código de activación para planes de pago. Si no se tiene, se continúa con la versión gratuita (Free). |
| `23-login.png` | **Login** | Acceso posterior: se ingresa el correo y contraseña (`demo.negocio@kronify.com` / `Kronify2026`). Si la credencial es correcta, se accede al dashboard principal. |

**Pasos para la tarea principal (login):**
1. Abrir la aplicación Kronify.
2. Ingresar el correo y la contraseña en los campos correspondientes.
3. Tocar el botón **"Iniciar Sesión"**.
4. Si las credenciales son correctas, se accede al calendario operativo con la agenda del negocio.

---

### Módulo 2: Agenda / Calendario

**Nombre y propósito:** El módulo de Agenda permite visualizar y gestionar las citas programadas. El dueño o empleado puede ver el calendario por día, semana o mes, filtrar por empleado o servicio y obtener detalles de cada cita.

| Pantalla (en orden de uso) | Nombre | Explicación |
| :--- | :--- | :--- |
| `06-dashboard.png` | **Dashboard principal** | Al iniciar sesión, se muestra la vista del calendario con el mes actual (Diciembre 2026). Las pestañas principales son: Agenda, Servicios, Horarios, Reseñas, Perfil. |
| `24-agenda-appt.png` | **Calendario con cita** | Visión del calendario donde ya aparece una cita agendada (11 de diciembre, 10:00, Laura). Se pueden cambiar de mes usando los controles laterales. |
| `25-agenda-day.png` | **Citas del día** | Al seleccionar un día concreto (Viernes 11 de diciembre de 2026), se lista el total de citas para ese día. En el ejemplo, 1 cita a las 10:00. |
| `26-agenda-detail.png` | **Detalle de cita** | Al tocar una cita, se muestra el detalle completo: cliente (Laura), servicio (Corte de cabello), profesional (Demo Negocio), fecha y hora, estado (PENDIENTE), y teléfono/correo. Desde aquí se puede Reprogramar o Cancelar. |

**Pasos para la tarea principal (ver y gestionar una cita):**
1. Desde el dashboard, ingresar al módulo **Agenda**.
2. Seleccionar el día deseado (navegar por el calendario).
3. Tocar la cita en la lista para ver su detalle.
4. Ver la información del cliente, servicio y profesional.
5. Elegir **Reprogramar** o **Cancelar** según sea necesario.

---

### Módulo 3: Servicios

**Nombre y propósito:** El módulo de Servicios permite al dueño crear, editar y administrar los servicios que ofrece el negocio (cortes de cabello, peinados, tratamientos, etc.). Cada servicio tiene nombre, descripción, precio, duración y está asociado a uno o más empleados.

| Pantalla (en orden de uso) | Nombre | Explicación |
| :--- | :--- | :--- |
| `07-services.png` | **Lista de servicios** | Vista del módulo Servicios. Muestra el título "TU NEGOCIO", la descripción y la lista de servicios existentes. Si no hay servicios, muestra "Aún no tienes servicios". |
| `08-service-form.png` | **Formulario crear servicio** | Al tocar el botón **Nuevo servicio**, se abre el formulario con los campos: Nombre, Descripción, Precio (en centavos), Duración (minutos) y Buffer entre citas. |
| `09-services-list.png` | **Lista de servicios actualizada** | Después de crear el servicio (ej. "Corte de cabello" a $45.000, 30 min), se guarda y aparece en la lista con sus detalles (precio, duración, botones Editar y Eliminar). |

**Pasos para la tarea principal (crear un servicio):**
1. Desde el menú inferior, tocar **Servicios**.
2. Presionar el botón **Nuevo servicio**.
3. Completar el campo **Nombre** (ej. "Corte de cabello").
4. Agregar una **Descripción** opcional.
5. Ingresar el **Precio** (45000 = $45.000 pesos).
6. Establecer la **Duración** en minutos (ej. 30).
7. Tocar **Crear servicio**.
8. El servicio queda listado y ya está disponible para agendar citas.

---

### Módulo 4: Horarios

**Nombre y propósito:** El módulo de Horarios (o Schedules) permite configurar la apertura del negocio, los horarios de cada empleado y los descansos o excepciones. Garantiza que las citas solo se agenden dentro del rango de disponibilidad configurado.

| Pantalla (en orden de uso) | Nombre | Explicación |
| :--- | :--- | :--- |
| `10-schedules.png` | **Configuración de horarios** | Al tocar **Horarios** desde el dashboard, se muestra el horario del negocio (Lun 09:00–20:00, Mar–Vie 09:00–20:00, Dom cerrado). También se ve el apartado de Empleados con su horario asignado. |
| `11-team.png` | **Configuración de empleados** | Dentro de Horarios, la pestaña **Empleados** muestra la lista de empleados, sus permisos (Autogestión) y sus horarios diarios. |

**Pasos para la tarea principal (configurar el horario del negocio):**
1. Desde el dashboard, tocar **Horarios**.
2. En la sección **Horario del negocio**, ajustar los días y franjas horarias (ej. Lun–Vie 09:00–20:00, Sáb 10:00–14:00, Dom cerrado).
3. Configurar los horarios de cada empleado según sea necesario.
4. Tocar **Guardar horario** para aplicar los cambios.

---

### Módulo 5: Equipo

**Nombre y propósito:** El módulo de Equipo permite al dueño administrar a los miembros de su negocio: crear invitaciones, ver quiénes están en el equipo, asignar servicios y gestionar permisos de autogestión de horarios.

| Pantalla (en orden de uso) | Nombre | Explicación |
| :--- | :--- | :--- |
| `14-team.png` | **Lista de equipo** | Al tocar **Equipo** desde el perfil o horarios, se muestra la lista de empleados. En el ejemplo, 1 de 3 plazas ocupadas. Muestra el botón **Invitar miembro**. |
| `15-team-invite.png` | **Invitar miembro** | Al tocar **Invitar miembro**, se abre un formulario para ingresar el correo del nuevo empleado. Se enviará una invitación por correo para que se una al equipo. |

**Pasos para la tarea principal (invitar un nuevo empleado):**
1. Desde el menú inferior o perfil, tocar **Equipo**.
2. Presionar el botón **Invitar miembro**.
3. Ingresar la dirección de correo del empleado a invit.
4. Tocar **Enviar invitación**.
5. El empleado recibirá un correo con enlace para aceptar la invitación y crear su cuenta.

---

### Módulo 6: Reseñas

**Nombre y propósito:** El módulo de Reseñas permite al dueño consultar las opiniones y valoraciones que han dejado los clientes sobre el negocio. Muestra la calificación general y el listado de reseñas verificadas.

| Pantalla (en orden de uso) | Nombre | Explicación |
| :--- | :--- | :--- |
| `19-help.png` | **Acceso a reseñas** | Desde el perfil, la opción **Reseñas** lleva a este módulo. Muestra el título "Reseñas" y el apartado "Lo que opinan tus clientes sobre tu negocio". |
| `22-reviews.png` | **Vista de reseñas** | En el ejemplo actual, no hay reseñas registradas (VALORACIÓN GENERAL — / 5, 0 reseñas). El mensaje indica "Aún no tienes reseñas". En un negocio con actividad, aquí aparecerían las valoraciones de 1 a 5 estrellas y el promedio. |

**Pasos para la tarea principal (consultar reseñas):**
1. Desde el menú inferior, tocar **Reseñas**.
2. Ver la valoración general (estrellas) y el número total de reseñas.
3. Si hay reseñas, revisar el listado con la opinión de cada cliente.
4. Nota: Para que aparezcan reseñas, los clientes deben haber dejado valoraciones a través de la página pública del negocio.

---

### Módulo 7: Plan

**Nombre y propósito:** El módulo de Plan muestra el plan de suscripción actual del negocio y los planes disponibles para upgrade. Permite gestionar el plan Free, Basic, Pro o Premium y los límites asociados (citas al mes, servicios, empleados).

| Pantalla (en orden de uso) | Nombre | Explicación |
| :--- | :--- | :--- |
| `16-plan.png` | **Plan y suscripción** | Al tocar **Plan y facturación** desde el perfil, se muestra el plan actual (Free) y los detalles: $0 / mes, 0 citas / mes, 1 servicio activo, 1 empleado. También se listan los planes disponibles (Basic, Pro, Premium) con sus precios y límites. |

**Pasos para la tarea principal (ver el plan actual):**
1. Desde el menú inferior, tocar **Perfil**.
2. Seleccionar **Plan y facturación**.
3. Revisar el plan actual (Free) y sus límites.
4. Ver los planes alternativos (Basic $29.000/mes, Pro $7.900.000/mes, Premium $14.900.000/mes) y sus características.
5. Si se requiere un cambio, gestionar la activación mediante código correspondiente.

---

### Módulo 8: Perfil

**Nombre y propósito:** El módulo de Perfil permite al usuario gestionar los datos de su cuenta, del negocio y de la configuración de seguridad. Incluye datos personales, datos del negocio, plan y seguridad (contraseña y métodos de acceso).

| Pantalla (en orden de uso) | Nombre | Explicación |
| :--- | :--- | :--- |
| `12-profile.png` | **Perfil (parte superior)** | Muestra el nombre del negocio (Estudio Kronify), categoría (Belleza y Estética), plan actual (Free) y estadísticas (0 citas este mes). |
| `13-profile-bottom.png` | **Perfil (menú lateral)** | Desplazando hacia abajo o tocando el menú ☰, se accede a las secciones: Datos del negocio, Equipo, Servicios y precios, Horarios, Plan y facturación, Seguridad, Notificaciones y Ayuda. |
| `20-business-data.png` | **Datos del negocio** | Muestra la información que ven los clientes en la página pública: nombre, categoría, email, teléfono, dirección y descripción. Permite editar estos datos. |
| `21-personal-data.png` | **Mis datos personales** | Permite actualizar el nombre, apellidos y teléfono. El correo electrónico no se puede cambiar desde la app (está vinculado al login). |
| `17-security.png` | **Seguridad** | Administra la contraseña y los métodos de acceso. Muestra la contraseña actual y la opción de **Cambiar contraseña** (ingresar la contraseña actual y la nueva). También muestra el método de acceso por defecto (contraseña). |
| `18-notifications.png` | **Notificaciones** | Configura las notificaciones push del teléfono. Permite activar/desactivar avisos de nuevas citas, recordatorios (24h antes), cambios de cita y confirmaciones. |
| `19-help.png` | **Ayuda** | Muestra Preguntas Frecuentes, correo de soporte (noreply.kronify@gmail.com) y el sitio web de Kronify. |

**Pasos para la tarea principal (actualizar los datos del negocio):**
1. Desde el dashboard, tocar **Perfil**.
2. Desplegar el menú lateral (☰) o deslizar hacia abajo.
3. Tocar **Datos del negocio**.
4. Modificar los campos necesarios (nombre, categoría, dirección, teléfono, email, descripción).
5. Tocinar el checkmark o botón de guardar para persistir los cambios.

---

### Módulo 9: Seguridad

**Nombre y propósito:** Dentro del perfil, el módulo de Seguridad permite al usuario cambiar su contraseña y revisar los métodos de acceso a su cuenta. Está diseñado para proteger la cuenta contra accesos no autorizados.

| Pantalla (en orden de uso) | Nombre | Explicación |
| :--- | :--- | :--- |
| `17-security.png` | **Configuración de seguridad** | Al tocar **Seguridad** en el perfil, se muestra la sección "Administra tu contraseña y revisa cómo inicias sesión". Incluye los campos para cambiar la contraseña (actual, nueva, confirmar) y el botón Actualizar contraseña. También lista los métodos de acceso disponibles (en el ejemplo: Contraseña). |

**Pasos para la tarea principal (cambiar la contraseña):**
1. Desde el perfil, tocar **Seguridad**.
2. Ingresar la **Contraseña actual**.
3. Ingresar la **Nueva contraseña** y confirmarla.
4. Tocar **Actualizar contraseña**.
5. La contraseña se guarda y será necesaria para el próximo login.

---

### Módulo 10: Notificaciones

**Nombre y propósito:** El módulo de Notificaciones configura las alertas push que el teléfono mostrará al usuario relacionadas con su agenda de citas. El usuario puede activar o desactivar cada tipo de aviso de forma independiente.

| Pantalla (en orden de uso) | Nombre | Explicación |
| :--- | :--- | :--- |
| `18-notifications.png` | **Configuración de notificaciones** | Al tocar **Notificaciones** en el perfil, se muestra: "Recibe avisos en tu teléfono cuando algo cambie en tu agenda". Lista los tipos de notificaciones: Nueva cita, Recordatorio (24h antes), Cambios, Confirmaciones. Cada una tiene un interruptor activado/desactivado. |

**Pasos para la tarea principal (activar notificaciones de nuevas citas):**
1. Desde el perfil, tocar **Notificaciones**.
2. Ver la lista de tipos de aviso.
3. Asegurarse de que **Nueva cita** esté activada (interruptor encendido).
4. Las notificaciones aparecerán en el teléfono cuando se programe o modifique una cita.

---

### Módulo 11: Ayuda

**Nombre y propósito:** El módulo de Ayuda brinda soporte rápido y acceso directo al equipo de Kronify. Incluye respuestas a preguntas frecuentes y un canal de contacto por correo.

| Pantalla (en orden de uso) | Nombre | Explicación |
| :--- | :--- | :--- |
| `19-help.png` | **Pantalla de Ayuda** | Al tocar **Ayuda** en el perfil, se muestra: una sección de Preguntas Frecuentes (cómo crear una cita, configurar horarios, invitar al equipo, cambiar de plan, cambiar la contraseña, habilitar autogestión), los datos de contacto (noreply.kronify@gmail.com) y el enlace al sitio web (kronify.page.gd). |

**Pasos para la tarea principal (consultar las FAQ):**
1. Desde el perfil, tocar **Ayuda**.
2. Desplazarse por las preguntas frecuentes.
3. Si no se encuentra la respuesta, escribir un correo a **noreply.kronify@gmail.com** o visitar el sitio web kronify.page.gd.

---

## pasos para completar la tarea principal del módulo (flujo completo de onboarding y primera cita)

A continuación se describe un flujo completo desde que el usuario instala la aplicación hasta agendar su primera cita:

1. **Instalación y primer inicio:** Se instala el APK debug y se abre la app. Se muestra la pantalla de bienvenida (`01-intro.png`). El usuario toca "Aceptar" en los términos.
2. **Registro del negocio:** Se ingresa el nombre del negocio, categoría, teléfono y dirección (`02-register.png` → `03-onboarding1.png` → `04-onboarding2.png` → `05-onboarding3.png`). El slug se genera automáticamente y el correo de contacto es `{slug}@kronify.app`.
3. **Login:** Con el registro completo, se accede al login (`23-login.png`). Se ingresan las credenciales (`demo.negocio@kronify.com` / `Kronify2026`) y se entra al dashboard.
4. **Configurar horarios:** Desde el dashboard, tocar **Horarios** y configurar la apertura del negocio y los empleados (`10-schedules.png` → `11-team.png`).
5. **Crear un servicio:** Tocar **Servicios** → **Nuevo servicio** y registrar el servicio (ej. "Corte de cabello", $45.000, 30 min) (`07-services.png` → `08-service-form.png` → `09-services-list.png`).
6. **Invitar al equipo (opcional):** Tocar **Equipo** → **Invitar miembro** y enviar la invitación por correo.
7. **Agendar la primera cita:** Desde la agenda (`24-agenda-appt.png`), seleccionar un día, ver las citas del día (`25-agenda-day.png`) y el detalle de una cita (`26-agenda-detail.png`). En el backend, se creó la cita mediante `POST /appointments/` con businessId=5, serviceId=5, employeeId=10 y los datos del cliente.

---

## Datos de cuenta de prueba

| Rol | Correo | Contraseña |
| :--- | :--- | :--- |
| **Dueño / Negocio** | `demo.negocio@kronify.com` | `Kronify2026` |
| **Empleado** | Cualquier empleado creado bajo el negocio dueño | La misma contraseña o la que se establezca al crear el empleado |
| **Cliente** | `laura.gomez@example.com` (usado en el ejemplo de cita) | No requiere contraseña para citas públicas |

---

## Endpoints del backend (referencia rápida)

El backend (`kronify-apis`) está construido con **Kotlin + Spring Boot 4.1** y expone las siguientes rutas principales (todos bajo `https://kronify-apis.duckdns.org/`):

| Ruta | Método | Descripción |
| :--- | :--- | :--- |
| `/auth/register` | POST | Registrar nuevo usuario |
| `/auth/login` | POST | Iniciar sesión (retorna JWT) |
| `/business/appointments/agenda` | GET | Obtener agenda del negocio (requiere token) |
| `/appointments/` | POST | Crear cita (público o con token) |
| `/public/businesses/{slug}` | GET | Datos públicos del negocio |
| `/public/businesses/{slug}/availability` | GET | Disponibilidad de horarios para un servicio y fecha |
| `/public/businesses/{slug}/reviews` | GET | Reseñas públicas del negocio |
| `/business/employees` | GET/POST/PATCH | Gestión de empleados del negocio |
| `/plan` | GET | Plan actual y disponibles |

---

## Tecnologías utilizadas

- **Aplicación móvil:** Kotlin, Jetpack Compose, MVVM, Retrofit, Hilt, WorkManager.
- **Backend:** Kotlin, Spring Boot 4.1, JPA/Hibernate, MySQL, Flyway (migraciones de BD).
- **Arquitectura:** API REST, controladores, servicios, repositorios, DTOs, excepciones global.
- **Base de datos:** MySQL con datos de prueba insertados (usuarios, negocios, servicios, citas, empleados).

---

## Notas finales

- La aplicación tiene **12 módulos funcionales** (Autenticación, Onboarding, Agenda, Servicios, Horarios, Equipo, Reseñas, Plan, Perfil, Seguridad, Notificaciones, Ayuda), superando ampliamente el requisito de al menos 7 módulos.
- El backend es **Kotlin/Spring Boot**, no Python/FastAPI (el informe parcial describía erroneamente stack tecnológico ajeno).
- Todas las operaciones de guardado de datos pasan por el backend y la base de datos MySQL, incluyendo: registro, login, creación de servicios, agendamiento de citas, actualización de horarios y gestión de empleados.
- Las credenciales de prueba aquí presentadas son `demo.negocio@kronify.com` / `Kronify2026` y funcionan sobre el backend desplegado en `https://kronify-apis.duckdns.org/`.
- El manual debe subirse a la carpeta `docs/manual/` del repositorio y los screenshots a `docs/manual/capturas/`.