# Modern Scalable Android Notes App — Complete Plan

## Decisions locked
- **Structure:** Single `:app` module with `data` / `domain` / `presentation` packages
- **Auth API:** Ktor → [ReqRes](https://reqres.in) (`POST /api/login`, `POST /api/register`)
- **Notes:** Local-only via Room (CRUD offline)
- **Session cache:** DataStore (token, user name, email)
- **DI:** Hilt
- **UI pattern:** MVI (UiState / UiEvent / UiEffect) + domain UseCases
- **Docs:** Persist this plan as [`plan.md`](plan.md) at project root for ongoing context

Starting point: existing Compose template (`com.example.template`, AGP 8.13, Kotlin 2.0, Compose BOM).

---

## High-level architecture

```mermaid
flowchart TB
  subgraph presentation [Presentation]
    Screens[Compose Screens]
    VMs[ViewModels MVI]
    Nav[NavHost Graph]
  end
  subgraph domain [Domain]
    Models[Entities]
    RepoIfaces[Repository Interfaces]
    UseCases[UseCases]
  end
  subgraph data [Data]
    RepoImpl[Repository Impls]
    Ktor[Ktor AuthApi]
    RoomDB[Room Notes]
    DS[DataStore Session]
  end
  Screens --> VMs
  Nav --> Screens
  VMs --> UseCases
  UseCases --> RepoIfaces
  RepoImpl --> RepoIfaces
  RepoImpl --> Ktor
  RepoImpl --> RoomDB
  RepoImpl --> DS
```

**SOLID mapping**
- **S:** One UseCase / Repository / ViewModel responsibility
- **O:** New features via new UseCases/screens without changing core contracts
- **L:** Repository impls substitutable (fakes in tests)
- **I:** Narrow repos (`AuthRepository`, `NotesRepository`, `SessionRepository`)
- **D:** Domain depends on interfaces; Hilt binds impls in `data`

---

## Package structure

```
app/src/main/java/com/example/template/
├── TemplateApplication.kt
├── MainActivity.kt
├── di/                          # Hilt modules
├── core/
│   ├── common/                  # Result, AppError, Constants
│   ├── validation/              # Email/password/name validators
│   └── ui/                      # Shared composables, theme extensions
├── domain/
│   ├── model/                   # User, Note, Session
│   ├── repository/              # AuthRepository, NotesRepository, SessionRepository
│   └── usecase/
│       ├── auth/                # Login, Register, Logout, ObserveSession
│       └── notes/               # GetNotes, AddNote, UpdateNote, DeleteNote, GetNoteById
├── data/
│   ├── remote/
│   │   ├── dto/                 # LoginRequest/Response, RegisterRequest/Response
│   │   ├── api/                 # AuthApi (Ktor)
│   │   └── client/              # HttpClient factory + interceptors
│   ├── local/
│   │   ├── db/                  # AppDatabase, NoteEntity, NoteDao
│   │   └── datastore/           # SessionDataStore
│   ├── mapper/                  # DTO/Entity ↔ Domain
│   └── repository/              # *RepositoryImpl
└── presentation/
    ├── navigation/              # Routes, NavGraph, Auth vs Main graphs
    ├── splash/
    ├── auth/                    # Login, Register
    ├── main/                    # Scaffold + ModalNavigationDrawer
    ├── dashboard/
    ├── notes/                   # List + Add/Edit
    └── profile/
```

Mirror under `test/` and `androidTest/` for unit / integration / UI tests.

---

## Dependencies ([`gradle/libs.versions.toml`](gradle/libs.versions.toml) + [`app/build.gradle.kts`](app/build.gradle.kts))

| Concern | Libraries |
|--------|-----------|
| DI | Hilt + `ksp` |
| Nav | Navigation Compose |
| Network | Ktor Client (OkHttp/CIO), ContentNegotiation, Logging, Kotlinx Serialization |
| Local | Room (+ KSP), DataStore Preferences |
| Async | Coroutines, Lifecycle ViewModel Compose |
| UI | Material3, Lottie **or** Compose Animation (splash) |
| Test | MockK, Turbine, Coroutines Test, Room in-memory, Hilt testing, Compose UI Test, Espresso |

Plugins: `hilt`, `ksp`, `kotlin-serialization`, existing Compose plugins.

Manifest: `INTERNET` permission; `TemplateApplication` with `@HiltAndroidApp`.

---

## Feature flows

### 1. Splash (animated)
- Destination: `splash`
- Cool animation: Lottie logo + fade/scale, or pure Compose (animated gradient + morphing logo)
- On finish: read session via `ObserveSessionUseCase`
  - Valid token → `dashboard` (clear splash from back stack)
  - Else → `login`

### 2. Login / Register (Ktor + DataStore)
- **Login:** email + password → Ktor `POST https://reqres.in/api/login` → store `token` + display name (from email local-part or cached register name) in DataStore
- **Register:** name + email + password (+ confirm) → Ktor `POST https://reqres.in/api/register` → persist session; save `userName` in DataStore (ReqRes does not return name)
- **ReqRes note:** Document demo credentials in UI helper text (`eve.holt@reqres.in` / `cityslicka`) and accept any email format that passes local validation; map HTTP errors to domain `AppError`
- Navigate to dashboard; clear auth back stack

### 3. Validations (domain/core, shared by UI + tests)
- Email: non-empty, valid pattern
- Password: min 6 chars (ReqRes-friendly)
- Name: non-empty, min 2
- Confirm password: must match
- Note title: required; body optional
- Surface field errors in `UiState` before API call

### 4. Dashboard
- Top bar + drawer hamburger
- “Welcome, {userName}”
- Shortcut / section entry to Notes

### 5. Notes (Room)
- List: observe `Flow<List<Note>>` from Room; swipe/icon delete; tap → edit
- FAB → Add Note screen
- Add/Edit screen: title + content; Save (upsert); back
- Notes scoped by `userEmail` (or userId) so multi-account local data does not leak

### 6. Side menu (ModalNavigationDrawer)
- Header: avatar placeholder + name/email
- Items: **Profile**, **Notes**, **Logout** (Logout is always visible in the drawer)
- Profile screen: read-only session info (name, email)

### 7. Logout with confirmation dialog
- Tapping **Logout** in the side menu does **not** log out immediately
- Show a Material3 `AlertDialog`:
  - Title: e.g. “Logout”
  - Message: e.g. “Are you sure you want to logout?”
  - **Yes** (confirm): run `LogoutUseCase` → clear DataStore session (token, email, name, logged-in flag); optionally clear that user’s local notes → navigate to Login and pop the entire main graph so back cannot return to authenticated screens
  - **No** (dismiss): close the dialog only; stay on current screen; drawer can close or remain as designed (prefer close drawer + dismiss dialog)
- MVI handling (Main / drawer host ViewModel):
  - `UiState.showLogoutDialog: Boolean`
  - Events: `LogoutClicked` → show dialog; `ConfirmLogout` → invoke use case + emit navigate effect; `DismissLogoutDialog` → hide dialog
- No separate “logout screen” — confirmation is an overlay dialog from the side menu

```mermaid
stateDiagram-v2
  [*] --> Splash
  Splash --> Login: noSession
  Splash --> Dashboard: hasSession
  Login --> Dashboard: success
  Login --> Register: navigate
  Register --> Dashboard: success
  Dashboard --> NotesList
  NotesList --> NoteEditor: addOrEdit
  NoteEditor --> NotesList: savedOrBack
  Dashboard --> Profile
  Dashboard --> LogoutDialog: sideMenuLogout
  LogoutDialog --> Dashboard: noDismiss
  LogoutDialog --> Login: yesConfirm
```

---

## Navigation graph

```
Root NavHost
├── splash
├── login
├── register
└── main (nested graph, drawer host)
    ├── dashboard
    ├── notes_list
    ├── note_editor?noteId={id}
    └── profile
```

- Auth routes outside drawer; main routes inside `MainScaffold` with drawer
- Type-safe routes via sealed class / Navigation typed routes

---

## Data layer details

**Ktor `AuthApi`**
- Base URL: `https://reqres.in/api/`
- Endpoints: `login`, `register`
- Serialization DTOs; timeout + logging (debug)
- Map `ClientRequestException` / network failures → `Result.Error`

**DataStore `SessionPreferences`**
- Keys: `auth_token`, `user_email`, `user_name`, `is_logged_in`
- Flows for reactive splash/auth gating

**Room**
- `NoteEntity(id, userEmail, title, content, updatedAt)`
- DAO: `observeNotes(userEmail)`, `getById`, `upsert`, `delete`
- Database version 1; Hilt `@Provides` singleton

**Repositories**
- `AuthRepositoryImpl`: API + write session
- `SessionRepositoryImpl`: DataStore read/clear
- `NotesRepositoryImpl`: Room only

---

## Presentation (MVI contract)

Each feature ViewModel:
```kotlin
data class UiState(...)
sealed interface UiEvent { ... }
sealed interface UiEffect { Navigate...; ShowSnackbar... }
```
- Collect state with `collectAsStateWithLifecycle`
- One-shot effects via `Channel` / `SharedFlow`
- Screens stay dumb: emit events only

---

## Testing strategy (meaningful coverage)

### Unit (`test/`)
- Validators (email, password, match, note title)
- UseCases with MockK repos (login success/fail, logout clears, note CRUD)
- ViewModels with Turbine: state transitions + effects (MockK use cases)
- Mappers DTO/Entity ↔ domain

### Integration (`test/` JVM where possible + `androidTest/` for Room)
- Room DAO with in-memory DB: insert/update/delete/observe
- DataStore with `PreferenceDataStoreFactory` + temp file: write/read/clear session
- Repository impls with fake Ktor `MockEngine` + in-memory Room/DataStore

### UI / Instrumentation (`androidTest/`)
- Hilt test application + `createAndroidComposeRule`
- Login validation errors shown without network
- Login success → dashboard welcome text (MockEngine / fake module)
- Add note → appears in list; edit; delete
- Drawer opens Profile
- Side menu Logout → confirmation dialog appears
- Dialog **No** → dialog dismissed; user remains logged in on current screen
- Dialog **Yes** → session cleared; lands on Login; back stack does not restore main

**Coverage goal:** Meaningful paths for auth, session, notes, navigation — not empty placeholder tests. Wire Jacoco (optional) in Gradle if you want a report target later.

---

## Implementation phases

1. **Foundation** — `plan.md`, Gradle/libs (Hilt, Ktor, Room, DataStore, Nav, MockK, etc.), `Application`, DI skeleton, `core` Result/validation, theme polish
2. **Domain** — models, repository interfaces, all UseCases
3. **Data** — Ktor client + AuthApi, DataStore, Room, mappers, repository impls, Hilt binds
4. **Navigation shell** — routes, NavHost, Main drawer scaffold
5. **Splash + Auth UI** — animation, login/register MVI + validations
6. **Dashboard + Profile + side-menu Logout + confirmation dialog**
7. **Notes list + editor**
8. **Tests** — unit → integration → UI (including logout Yes/No); fix gaps
9. **Polish** — error/empty/loading states, strings, proguard keep rules for serialization if minify later

---

## Key files to add/change

- [`plan.md`](plan.md) — this plan (project context)
- [`gradle/libs.versions.toml`](gradle/libs.versions.toml) — version catalog
- [`app/build.gradle.kts`](app/build.gradle.kts) — deps + KSP/Hilt
- [`build.gradle.kts`](build.gradle.kts) — plugin aliases
- [`app/src/main/AndroidManifest.xml`](app/src/main/AndroidManifest.xml) — Application + INTERNET
- New packages under `com.example.template` as above
- Replace Hello World [`MainActivity.kt`](app/src/main/java/com/example/template/MainActivity.kt) with `TemplateNavHost`

---

## Out of scope (unless requested later)
- Multi-module split
- Syncing notes to a remote API
- Biometric / OAuth
- Offline request queue for auth
