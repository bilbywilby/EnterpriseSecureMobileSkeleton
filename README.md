# Enterprise Secure Mobile Skeleton

Zero-trust reference architecture for Android apps in regulated environments
(finance, healthcare, defense). Modules: `app`, `core:common`, `core:domain`
(pure Kotlin/JVM), `core:data`, `core:database`, `core:security`.

## Getting Started
1. Install JDK 17 and Android SDK platform 35.
2. Generate the Gradle wrapper once (it is not generated offline):
   `gradle wrapper --gradle-version 8.9` and commit `gradlew`, `gradlew.bat`, `gradle/wrapper/`.
3. Run the architecture tests: `./gradlew :app:testReleaseUnitTest --tests "*ArchitectureTest"`
4. Assemble a debug build: `./gradlew assembleDebug`

See `SECURITY.md` for what is implemented vs. planned.
