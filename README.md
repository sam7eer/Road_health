# Namma-Raste Health

Namma-Raste Health is a native Android prototype for rural road maintenance tracking. It gives every PMGSY road a digital life-book with contractor details, warranty status, citizen damage reports, and a data-driven health score.

## Prototype Scope

- Room database with seeded roads, contractors, warranties, and maintenance logs.
- Dashboard for Taluka road health, urgent roads, active reports, warranty risk, and best maintained road.
- Road directory with search by road, village, or contractor.
- Damage reporting with camera intent, GPS capture, timestamp, issue type, notes, and simulated AI severity.
- Road health computation based on open reports clustered inside a 1 km stretch.
- Canvas map showing road segments as green, amber, or red health lines without requiring a map API key.
- Success view ranking the best maintained roads in the Taluka.

## Run

Open this folder in Android Studio, let Gradle sync, then run the `app` configuration on an emulator or Android device.

The local execution environment used to create this project did not include Java, Gradle, or the Android SDK, so the project was prepared as source code and inspected statically rather than compiled here.
