# Documentación técnica — API 4

**Materia:** Programación Mobile  
**Actividad:** 4 — Cloud, seguridad, calidad y distribución  
**Proyecto:** RecordatoriosApp  
**Versión:** 1.0  
**VersionCode:** 1  
**Variante:** release  
**Plataforma:** Android — Kotlin y Jetpack Compose  
**Fecha de generación:** 18/11/2026

---

## 1. Objetivo

La Actividad 4 tiene como objetivo completar la aplicación Android de recordatorios mediante la integración de Firebase, la autenticación de usuarios, la sincronización de datos con Cloud Firestore y la generación de una versión release firmada.

Se conserva la arquitectura desarrollada en las actividades anteriores, manteniendo Room como fuente de persistencia local y utilizando un repositorio para coordinar las operaciones locales y remotas.

## 2. Arquitectura de la aplicación

La aplicación utiliza una arquitectura organizada en capas, con separación entre presentación, lógica de aplicación y acceso a datos.

### Esquema de funcionamiento

```text
Usuario
   |
   v
Interfaz Jetpack Compose
   |
   v
ViewModel
   |
   v
Repositorio
   |
   +-------------------+
   |                   |
   v                   v
Room              Cloud Firestore
(Base local)      (Base remota)
                       |
                       v
                Firebase Authentication
                (Identidad del usuario)
```

### Responsabilidades

- **Jetpack Compose:** presenta la interfaz y recibe las interacciones del usuario.
- **ViewModel:** administra el estado de presentación y coordina las acciones solicitadas.
- **Repositorio:** centraliza el acceso a los datos y coordina las operaciones locales y remotas.
- **Room:** conserva los recordatorios localmente, permitiendo su consulta sin conexión.
- **Cloud Firestore:** mantiene una copia remota de los recordatorios asociados con cada usuario.
- **Firebase Authentication:** gestiona el registro, el inicio de sesión y la identidad autenticada.

Las funciones `@Composable` no realizan directamente operaciones contra Firebase.

## 3. Integración con Firebase

Se configuró Firebase como servicio Backend as a Service (BaaS), incorporando Firebase Authentication y Cloud Firestore.

Los recordatorios se organizan en Firestore mediante una estructura asociada al identificador del usuario:

```text
users/{uid}/reminders/{reminderId}
```

Cada recordatorio conserva un identificador estable, utilizado tanto en la persistencia local como en la remota. Esto permite actualizar documentos existentes y evita generar duplicados durante los reintentos de sincronización.

Room continúa funcionando como fuente local de información.

## 4. Sincronización de recordatorios

Se realizaron pruebas manuales para verificar la coordinación entre Room y Cloud Firestore.

| Escenario | Comportamiento en Room | Comportamiento en Firestore | Resultado observado |
|---|---|---|---|
| Creación con conexión | Se guarda el recordatorio localmente. | Se crea un documento asociado al usuario. | El recordatorio aparece en la aplicación y en Firestore. |
| Modificación con conexión | Se actualiza el registro local. | Se actualiza el documento existente, conservando su identificador. | Los cambios se reflejan sin duplicar el recordatorio. |
| Creación sin conexión | Se conserva el nuevo recordatorio localmente. | No puede completarse inmediatamente la sincronización. | El recordatorio permanece disponible en el dispositivo. |
| Recuperación de conectividad | Se conserva el registro local pendiente. | Se sincroniza el recordatorio cuando vuelve la conexión. | El documento aparece en Firestore sin requerir una nueva creación manual. |

También se comprobó la eliminación de un recordatorio con conexión y su correspondiente eliminación en Firestore.

**Alcance de las pruebas:** se verificó la sincronización en el dispositivo físico utilizado durante el desarrollo. No se realizó una prueba independiente de recuperación de datos en un segundo dispositivo.

## 5. Autenticación y seguridad

Se implementó autenticación mediante Firebase Authentication.

### Funcionalidades verificadas

- Registro de una cuenta nueva.
- Inicio de sesión mediante correo electrónico y contraseña.
- Cierre de sesión.
- Inicio de sesión posterior al cierre.
- Persistencia de la sesión al cerrar y volver a abrir la aplicación.
- Separación de los recordatorios correspondientes a diferentes cuentas.

### Aislamiento entre usuarios

Se realizaron pruebas utilizando dos cuentas diferentes en un mismo dispositivo.

Se comprobó que los recordatorios de una cuenta no aparecieran automáticamente al iniciar sesión con otra, y que cada usuario pudiera crear y consultar sus propios registros.

La estructura de Firestore utiliza el `uid` del usuario autenticado para organizar los documentos.

Se configuraron reglas de seguridad en Cloud Firestore para restringir el acceso a los datos correspondientes a cada identidad autenticada.

**Limitación de la evidencia:** se verificó el aislamiento desde la aplicación. No se documentó una prueba directa de una solicitud no autorizada contra Firestore desde una cuenta diferente.

### Diferencias entre mecanismos de seguridad

- **Autenticación:** permite identificar al usuario mediante Firebase Authentication.
- **Autorización:** restringe el acceso a los registros según la identidad autenticada y las reglas de Firestore.
- **Protección local:** requiere evitar el almacenamiento innecesario de contraseñas, secretos y tokens en preferencias comunes.

La aplicación utiliza el mecanismo de autenticación administrado por Firebase.

## 6. Pruebas automatizadas

Se incorporaron pruebas unitarias y de interfaz.

### Pruebas unitarias

**Archivo:** `CreacionViewModelTest.kt`

Se verificaron los siguientes escenarios:

1. Un título vacío impide guardar un recordatorio.
2. Un título válido habilita el formulario.

**Resultado:** pruebas aprobadas mediante `testDebugUnitTest`.

### Prueba instrumentada de interfaz

**Archivo:** `PantallaCrearTest.kt`

Se comprobó que:

1. El botón «Guardar recordatorio» comienza deshabilitado.
2. Al ingresar un título válido, el botón queda habilitado.

**Resultado:** prueba aprobada en un dispositivo Motorola Edge 50 Pro.

## 7. Compilación y distribución

Se configuró una variante release firmada digitalmente.

### Identificación de la versión

| Propiedad | Valor |
|---|---|
| Aplicación | RecordatoriosApp |
| Application ID | `com.example.recordatoriosapp` |
| VersionCode | `1` |
| VersionName | `1.0` |
| Build Type | `release` |
| Fecha | 18/11/2026 |
| Dispositivo de prueba | Motorola Edge 50 Pro |

### Artefactos generados

- APK release firmado e instalable.
- Android App Bundle (AAB) firmado.

Ambos artefactos finales se generaron utilizando el mismo almacén de claves.

La clave de firma y sus contraseñas se conservaron fuera del repositorio compartido.

### Incidencia detectada y resolución

Durante la primera validación del APK release, la aplicación se cerraba inmediatamente después de iniciarse.

El análisis mediante Logcat permitió identificar una excepción `IllegalAccessError` relacionada con clases de Kotlin y Coroutines durante la inicialización de Jetpack Compose.

Se desactivó la configuración de optimización específica de la variante release y se generó nuevamente el artefacto.

La nueva compilación permitió iniciar correctamente la aplicación.

Posteriormente, se generaron los artefactos definitivos con un nuevo almacén de claves de firma y se comprobó el funcionamiento del APK final.

### Validación del APK definitivo

Se instaló la versión release final en un Motorola Edge 50 Pro.

Se verificó:

- Instalación correcta del APK.
- Apertura de la aplicación.
- Inicio de sesión con una cuenta existente.
- Creación de un recordatorio.
- Sincronización del recordatorio con Cloud Firestore.
- Reapertura de la aplicación y conservación de la sesión y los datos.

**Resultado:** validación funcional satisfactoria de la versión release definitiva.

## 8. Conclusión

La Actividad 4 permitió evolucionar la aplicación de recordatorios hacia una versión Android integrada con servicios cloud y preparada para distribución controlada.

Se mantuvo la persistencia local mediante Room, se incorporaron Firebase Authentication y Cloud Firestore, se verificaron escenarios de sincronización y aislamiento de usuarios y se generaron los artefactos firmados APK y AAB.

Las pruebas automatizadas y la instalación de la versión release en un dispositivo físico aportaron evidencia sobre el funcionamiento de la aplicación.