# Trasvase: base y marca. Plan de implementación

> **For agentic workers:** REQUIRED SUB-SKILL: superpowers:executing-plans. Los pasos usan casillas.

**Goal:** que la app compile como Trasvase, con su nombre, logo e identificador, sin enlaces ni actualizaciones de PlainApp.

**Architecture:** copia de plain-app con cambios acotados. Los paquetes Kotlin (`com.ismartcoding.plain`) y los nombres internos no se tocan, para poder incorporar cambios del original.

**Tech Stack:** Kotlin, Compose Multiplatform, Rust (plain-core), Gradle.

**Spec:** https://claude.ai/artifact/CAzn8e17b2jDVCVsA9RN99

## Global Constraints

- `applicationId`: `app.trasvase.android` (`.debug` en depuración). Android 9 o posterior.
- Se conservan LICENSE (AGPL-3.0) y los avisos de copyright; la app y el README dicen que es una versión modificada de PlainApp.
- Colores: `#0B4442`, `#7FD6C2`, `#F2B36B` (cruce del logo).
- Textos nuevos en español e inglés.

## Review Focus

- PlainApp y Trasvase instaladas a la vez: identificador, autoridades y acciones no deben chocar.
- Aviso de actualización: nunca debe ofrecer el APK de PlainApp.
- Cualquier idioma: ningún texto visible debe decir PlainApp, salvo la atribución.
- Icono monocromo y de notificación: silueta legible sin color.
- Dispositivos con PlainApp original: la vinculación usa `_plainapp._tcp` hasta que se cambie el núcleo.

### Task 1: Identidad

**Files:** `app/build.gradle.kts`, `app/src/main/res/**`, `plain-common/.../app_logo.xml`, `strings*.xml`

- [ ] Test `tests/ci/brand.sh`: falla si `composeResources` o `res` contienen «PlainApp» fuera de `based_on_plainapp`, o si el código abre `plainapp.app`, `ko-fi.com`, `discord.gg` o `plainhub`.
- [ ] Cambiar `plainApplicationId`, versión `1.0.0`, nombre, iconos y textos.
- [ ] `bash tests/ci/brand.sh` termina con 0.

### Task 2: Enlaces, soporte y actualizaciones

**Files:** `SettingsPage.kt`, `UrlHelper.kt`, `Constants.kt`, `AppLogHelper.kt`, `UpdateBanner.kt`, `SystemProperties.android.kt`, `HowToUsePage.kt`, `ApiTokenTipsPage.kt`, `MdAccessoryItems.kt`

- [ ] Quitar donaciones, redes y banner; dejar «Código fuente» y la atribución.
- [ ] Desactivar las actualizaciones automáticas hasta tener firma propia: el núcleo solo acepta la firma de PlainApp.
- [ ] Privacidad y condiciones propias en el repositorio.

### Task 3: Verificación

- [ ] `./gradlew :app:assembleGithubDebug` genera un APK cuyo `aapt2 dump badging` da `app.trasvase.android.debug` y «Trasvase».
- [ ] `./gradlew :plain-common:testAndroidHostTest :shared:testAndroidHostTest` y `bash scripts/check-ui.sh` sin fallos nuevos respecto al original.

## Planes siguientes

Diseño «Enlace»; bloqueo e historial; copias automáticas y Windows; publicación en Google Play.
