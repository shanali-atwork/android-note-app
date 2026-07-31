# Notes — Android App

Modern single-module Compose Notes app with Clean Architecture (`data` / `domain` / `presentation`), MVI, Hilt, Ktor (ReqRes auth), Room (local notes), and DataStore (session).

## Demo credentials (required)

Auth uses the [ReqRes](https://reqres.in) mock API. **You must use these credentials** — ReqRes only accepts its predefined demo users. Any other email returns `400` (`Only defined users succeed registration` / login failure).

### Login

| Field    | Value                 |
|----------|-----------------------|
| Email    | `eve.holt@reqres.in`  |
| Password | `cityslicka`          |

### Register

| Field    | Value                          |
|----------|--------------------------------|
| Name     | Any name (stored locally only) |
| Email    | `eve.holt@reqres.in`           |
| Password | Any password with 6+ characters (e.g. `pistol` or `cityslicka`) |

> **Important:** Always use `eve.holt@reqres.in` for both login and register. Other emails will not work with the ReqRes demo API.

### API key

Requests send this header (configured in `HttpClientFactory`):

```
x-api-key: free_user_3HH1Rdu14ujvYU4Pbal3sFGfZaY
```

## Run

1. Open the project in Android Studio.
2. Sync Gradle and run the `:app` module on an emulator or device with internet access.
3. On Login / Register, enter the credentials above.

## Result & API status codes

`Result` carries an optional HTTP `statusCode` for debugging:

- `Result.Success(data, statusCode = 200)` — set by `AuthApi` on success
- `Result.Error(error, statusCode = 400)` — set from ReqRes / network responses
- `AppError.statusCode` mirrors the same value; `AppError.displayMessage()` appends `(HTTP 400)` when present

Local validation / Room errors leave `statusCode` as `null`.

## Architecture (short)

- **Auth:** Ktor → `POST https://reqres.in/api/login` and `POST https://reqres.in/api/register`
- **Session:** DataStore (token, email, name)
- **Notes:** Room CRUD, scoped by logged-in user email
- **UI:** Compose + Navigation + Material3 drawer shell
