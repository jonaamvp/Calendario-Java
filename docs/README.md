# Calendar App (Java Swing)

## Overview
This is a Java Swing calendar application with:
- User registration and login (passwords hashed with PBKDF2).
- Monthly calendar view, add/edit/delete events.
- Events and users persisted locally via serialized files (`data/users.dat`, `data/events.dat`).
- MVC-style organization: model, view (ui), controller, storage, security utilities.
- No external dependencies; runs with JDK 8+

## Build & Run
1. Compile:
```
javac -d out src/com/calendarapp/*.java src/com/calendarapp/*/*.java
```
2. Run:
```
java -cp out com.calendarapp.Main
```

Alternatively you can import `src` into your IDE (IntelliJ/Eclipse) as a Java project.

## Files & Structure
- `src/com/calendarapp` - Main application
- `src/com/calendarapp/model` - User and Event models
- `src/com/calendarapp/security` - PBKDF2 password utilities
- `src/com/calendarapp/storage` - Simple file storage
- `src/com/calendarapp/ui` - Swing UI (Login and Calendar)
- `src/com/calendarapp/controller` - App logic and operations

## Security notes
- Passwords are hashed with PBKDF2WithHmacSHA256 (salted) and compared in constant-time.
- Storage uses Java serialization for simplicity — for production, use a database (SQLite/MySQL) and stronger storage controls.

## Next steps / Improvements
- Replace file serialization with SQLite for concurrency and reliability.
- Add input validation, better error handling and unit tests.
- Improve UI/UX (JavaFX or better Swing styling).
