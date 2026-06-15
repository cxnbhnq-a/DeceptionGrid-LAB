# AGENTS.md

This repository contains two independent projects:

- **DeceptionGrid LAB** (root, `secure/`, `vulnerable/`): a PHP + MySQL/MariaDB web security teaching lab. See `README.md`.
- **TaskMate** (`TaskMate/`): an Android app (Kotlin, Jetpack Compose, MVVM, Firebase). See `TaskMate/README_TASKMATE.md`.

## Cursor Cloud specific instructions

### TaskMate (Android)
- Toolchain is provided by the VM image, not by the repo: **JDK 17** at `/usr/lib/jvm/java-17-openjdk-amd64` and the **Android SDK** at `~/android-sdk`. The default `java` on PATH is JDK 21; prefer JDK 17 for Gradle/AGP 8.5 (e.g. `export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64`).
- Gradle needs to find the SDK. It is **not** committed: either export `ANDROID_HOME=~/android-sdk` or create `TaskMate/local.properties` with `sdk.dir=/home/ubuntu/android-sdk` (this file is gitignored and not persisted by git).
- Build/lint commands (run from `TaskMate/`): `./gradlew assembleDebug` and `./gradlew lintDebug`. Standard usage is in `TaskMate/README_TASKMATE.md`.
- **`google-services.json` is required and gitignored.** Without it, the `processDebugGoogleServices` task fails. For build-only verification you can copy `TaskMate/app/google-services.json.example` to `TaskMate/app/google-services.json` (a placeholder is enough to compile, but real auth/Firestore needs a real file from a Firebase project).
- **No KVM** is available in the cloud VM, so a hardware-accelerated Android emulator cannot run here. To produce UI screenshots without a device, render Compose on the JVM with Paparazzi (add the `app.cash.paparazzi` plugin + a snapshot test temporarily, then revert).

### DeceptionGrid LAB (PHP)
- No package manager/build step. Needs a PHP web server (e.g. `php -S 0.0.0.0:8000` from the repo root) and MySQL/MariaDB seeded from `database.sql.example`.
- DB credentials are placeholders in `secure/config.php` and `vulnerable/config.php` and must be filled to point at a local database before the apps can connect.
