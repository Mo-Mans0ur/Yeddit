# Yeddit - Mockoon Authentication API

## Overview

Yeddit uses Mockoon as a simulated REST API backend for
authentication during development and testing.

The API supports:

- Email and password login
- Account registration
- Duplicate account prevention
- Yeditepe student email validation
- Simulated Google authentication
- Simulated password recovery

All API endpoints, response rules and data buckets are
included in the `Yeddit-API.json` configuration file.

You do not need to recreate the backend manually.

## 1. Requirements

- Android Studio
- Android Emulator
- Mockoon Desktop
- Access to the Yeddit GitHub repository
- Latest authentication code from `feature/login`,
  or the branch into which it has been merged

Download Mockoon:

https://mockoon.com/download/

## 2. Configure Mockoon

1. Open Mockoon Desktop.
2. Select File > Open environment.
3. Navigate to the Yeddit project folder.
4. Open `mockoon/Yeddit-API.json`.
5. Start the environment using the green play button.

The API should now be running at:

`http://localhost:3000`

Keep Mockoon running while using the Yeddit application.

## 3. Connect the Android Emulator

Start your Android emulator through Android Studio.

Open the Android Studio PowerShell terminal and run:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:3000 tcp:3000
```

This forwards port 3000 from the Android emulator to
the Mockoon server running on your computer.

The Android application connects to:

`http://127.0.0.1:3000/`

No changes to the Retrofit configuration should be
necessary when using this setup.

You may need to run the port forwarding command again
after restarting your emulator.

## 4. Verify the API Connection

Run the following command in PowerShell:

```powershell
Invoke-RestMethod -Uri "http://localhost:3000/debug/users"
```

Expected response for a freshly initialized environment:

```text
totalUsers
----------
         1
```

If a response is returned, the Mockoon server is
running and responding to requests from your computer.

## 5. Run the Application

1. Ensure Mockoon is running.
2. Ensure the Android emulator is running.
3. Execute the port forwarding command.
4. Run Yeddit from Android Studio.
5. Select Sign in.

## 6. Demo Account

Use the following test credentials:

| Field | Value |
|---|---|
| Email | demo@std.yeditepe.edu.tr |
| Password | yeddit123 |

These credentials are for development and testing only.

## 7. API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | /auth/login | Authenticate an existing user |
| POST | /auth/register | Register a new student account |
| POST | /auth/forgot-password | Simulate a password reset request |
| POST | /auth/google | Simulate Google authentication |
| GET | /debug/users | Return the number of registered users |

## 8. Example API Requests

### Login

POST `/auth/login`

```json
{
  "email": "demo@std.yeditepe.edu.tr",
  "password": "yeddit123"
}
```

### Registration

POST `/auth/register`

```json
{
  "fullName": "Test Student",
  "email": "test@std.yeditepe.edu.tr",
  "password": "test123"
}
```

### Password Recovery

POST `/auth/forgot-password`

```json
{
  "email": "demo@std.yeditepe.edu.tr"
}
```

### Google Authentication

POST `/auth/google`

```json
{
  "email": "demo@std.yeditepe.edu.tr"
}
```

## 9. Student Email Restriction

Only email addresses ending with the following domain
are accepted for authentication:

`@std.yeditepe.edu.tr`

Examples:

| Email | Expected Result |
|---|---|
| demo@std.yeditepe.edu.tr | Accepted |
| test@std.yeditepe.edu.tr | Accepted |
| student@gmail.com | Rejected |
| student@hotmail.com | Rejected |

A valid email domain does not guarantee successful
login. Regular login also requires an existing account
and the correct password.

## 10. User Data and Storage

Mockoon uses a data bucket to simulate a user database.

Each developer runs an independent local copy of the
backend.

This means:

- Developers do not share registered accounts.
- Accounts created on one computer are not automatically
  available on another computer.
- Runtime user data may reset when Mockoon is restarted.
- The default demo account is included in the environment.
- User sessions are stored locally by the Android app.

No shared production database is currently configured.

## 11. Troubleshooting

### Unable to connect to the server

Check that:

- Mockoon is running.
- The correct environment is open.
- Mockoon is using port 3000.
- The Android emulator is running.
- The ADB reverse command has been executed.

Run:

```powershell
Invoke-RestMethod -Uri "http://localhost:3000/debug/users"
```

If the server responds but the application cannot connect,
run the port forwarding command again:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:3000 tcp:3000
```

### ADB cannot find the emulator

Run:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" devices
```

Make sure your emulator appears in the device list.

If ADB cannot be found, check the Android SDK location
in Android Studio and adjust the command accordingly.

### Port 3000 is already in use

Check whether another application is using port 3000:

```powershell
Get-NetTCPConnection -LocalPort 3000 -ErrorAction SilentlyContinue
```

Stop the conflicting application before starting Mockoon.

### VPN connection issues

A VPN may interfere with local network connections.
Try temporarily disconnecting the VPN if the application
cannot reach the backend.

### Account already exists

Use a different Yeditepe student email address when
testing registration.

### Invalid email or password

Make sure you are using the correct credentials and
that the account exists in your local Mockoon environment.

## 12. Automated Testing

The authentication module includes automated tests for:

- Input validation
- Demo authentication repository
- Remote authentication repository
- Login ViewModel
- Registration ViewModel
- Forgot Password ViewModel
- Session management
- Error message translations

Run all unit tests from the project root:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Open the generated test report:

```powershell
Start-Process ".\app\build\reports\tests\testDebugUnitTest\index.html"
```

The authentication development checkpoint achieved:

- 124 tests
- 0 failures
- 0 skipped tests
- 100% success rate

Mockoon does not need to be running for these unit tests.

## 13. Development Limitations

This backend is intended for educational purposes and
local development.

- Google authentication is simulated.
- No real Google accounts are accessed.
- Password recovery is simulated.
- No actual password reset emails are sent.
- User data is not stored in a production database.
- Demo credentials must not be used in production.
- Production authentication and security mechanisms
  are not implemented.

