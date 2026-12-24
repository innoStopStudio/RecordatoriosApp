<div align="center">

# RecordatoriosApp

**Native Android · Local-first persistence · Cloud synchronization**

*From a static list to a cloud-connected Android application.*

Academic project · Mobile Development · TECLAB

</div>

> **Project status:** academic Android application (v1.0). The final coursework documents a signed release tested on a physical device. This is not a production service or a Play Store release.

## The problem

Managing reminders for routine tasks requires more than displaying a list: information should remain available without an internet connection, changes should be preserved, and records should be associated with the right account.

This project explored those needs progressively, from an in-memory model to local persistence and cloud synchronization.

## What the application does

- Register, sign in and sign out with Firebase Authentication.
- Create, view, edit and delete reminders with a title, description, category, priority and status.
- Store reminders locally with Room and keep pending changes when offline.
- Synchronize data with Cloud Firestore when connectivity returns.
- Observe synchronization state and retry from the interface.
- Filter completed reminders, change sorting and persist light/dark preferences.

Optional date and location fields are stored as data; scheduled notifications and automatic geolocation are not implemented as part of the documented scope.

## Screenshots

Real screenshots from the final APK installed on a Motorola Edge 50 Pro (December 2026). The interface is in Spanish.

<div align="center">
  <img src="docs/screenshots/reminders-list.webp" width="230" alt="Reminder list with synchronization status">
  <img src="docs/screenshots/create-top.webp" width="230" alt="Creation form with title, description, category and priority">
  <img src="docs/screenshots/detail-dark.webp" width="230" alt="Reminder detail in dark mode">
</div>

<p align="center">Reminder list · Creation form · Detail in dark mode</p>

<details>
<summary>More screens: form continuation and light/dark preferences</summary>

<div align="center">
  <img src="docs/screenshots/create-bottom.webp" width="230" alt="Continuation of creation form with location, save and cancel">
  <img src="docs/screenshots/detail-light.webp" width="230" alt="Reminder detail in light mode">
</div>
<div align="center">
  <img src="docs/screenshots/preferences-light.webp" width="230" alt="Preferences in light mode">
  <img src="docs/screenshots/preferences-dark.webp" width="230" alt="Preferences in dark mode">
</div>

</details>

## How it works

```mermaid
flowchart TD
    U[Android user] --> C[Jetpack Compose]
    C --> V[ViewModels and StateFlow]
    V --> R[Reminder repository]
    R <--> L[(Room / SQLite)]
    R --> S[Sync coordinator]
    S <--> F[(Cloud Firestore)]
    A[Firebase Authentication] --> S
    A --> R
    P[DataStore Preferences] --> V
```

The UI observes data from Room through ViewModels and the repository. Local changes are recorded with an operation state and a version. The synchronization coordinator attempts remote writes, checks the active session and incorporates remote records. Stable reminder IDs are used to update existing documents instead of creating new ones on every retry.

## Technologies

| Area | Tools |
| --- | --- |
| Language and UI | Kotlin, Jetpack Compose, Material 3, Navigation Compose |
| State and concurrency | ViewModel, Coroutines, Flow/StateFlow |
| Local storage | Room, SQLite, DataStore Preferences |
| Cloud (final stage) | Firebase Authentication, Cloud Firestore |
| Cloud (previous stage) | Supabase Auth, PostgreSQL, Retrofit, OkHttp, Gson |
| Build and test | Android Studio, Gradle Kotlin DSL, KSP, JUnit, Compose UI tests |

## Development journey

| Stage | What changed |
| --- | --- |
| [API 1](https://github.com/innoStopStudio/RecordatoriosApp/tree/master) | Kotlin fundamentals, domain model, sample data and list UI. |
| [API 2](https://github.com/innoStopStudio/RecordatoriosApp/tree/api-2) | Navigation, forms, ViewModels and an in-memory repository. |
| [API 3](https://github.com/innoStopStudio/RecordatoriosApp/tree/api-3) | Room, DataStore, Supabase authentication and offline synchronization. |
| [API 4](https://github.com/innoStopStudio/RecordatoriosApp/tree/api-4) | Firebase Authentication, Firestore, additional tests and a signed academic release. |

The stages are preserved as evidence of learning, not separate products. API 4 replaces the active Supabase integration with Firebase; some earlier source and configuration remain as technical debt.

## Technical decisions and lessons

- **Local-first:** keep the UI responsive and retain changes in Room instead of depending on network availability for every action.
- **Separation of responsibilities:** keep persistence and synchronization out of the UI using repositories and ViewModels.
- **Stable identifiers:** associate updates and deletes with a reminder and its owner.
- **Incremental evolution:** replace the remote implementation while retaining the local architecture.
- **Validation:** combine focused automated tests with hands-on testing and investigate release-only failures using Logcat.

## Testing and distribution

The API 4 coursework documents successful checks of registration, sign-in, local persistence, synchronization after connectivity returns, account separation on one device and the final signed APK. The source includes unit tests for form validation and a Compose instrumented test for the save button. The original documentation reports signed APK and AAB generation; no APK or AAB is currently attached to a public GitHub release.

These are reported academic results, not a fresh independent test run. Multi-device deletion/conflict reconciliation, direct unauthorized Firestore requests, backup/privacy policies and broader automated coverage remain to be verified.

See [API 4 technical documentation](https://github.com/innoStopStudio/RecordatoriosApp/blob/api-4/DOCUMENTACION_API4.md).

## Run locally

1. Clone the repository and select the main branch, based on the final academic delivery (api-4).
2. Open the project in Android Studio. The project declares Android SDK 37 for compilation and API 26 as the minimum.
3. Create your own Firebase development project; register an Android app with the application ID declared in Gradle, enable email/password authentication and configure Cloud Firestore.
4. Use your own Firebase Android configuration; do not use the original academic backend. Configure and test access rules for each authenticated user's records before entering data.
5. Sync Gradle and run the debug variant on a device or emulator.
6. To run unit tests: `./gradlew testDebugUnitTest` (on Windows, `gradlew.bat testDebugUnitTest`). Instrumented tests require an Android device or emulator: `./gradlew connectedDebugAndroidTest`.

## Next steps

- Remove obsolete Supabase configuration from the final implementation while preserving the API 3 historical branch.
- Verify Firestore rules and multi-device synchronization, including conflicts and remote deletion.
- Improve synchronization status reporting and review local data retention and backups.
- Extend automated coverage and improve release reproducibility.

## Sobre el proyecto (ES)

RecordatoriosApp es una aplicación Android desarrollada durante las actividades integradoras de Programación Mobile de la Tecnicatura en Programación de TECLAB. Evolucionó desde un listado con datos simulados hasta una aplicación con persistencia local, autenticación y sincronización cloud. El principal aprendizaje fue separar responsabilidades, preservar datos sin conexión y administrar el estado de las operaciones de sincronización.

**Leona Dewkass** · [LinkedIn](https://www.linkedin.com/in/leonadewkass/)
