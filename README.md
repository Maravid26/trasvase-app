# Trasvase

Gestiona tu móvil Android desde el navegador del PC, por tu wifi y sin cuentas.

Trasvase es una **versión modificada de [PlainApp](https://github.com/plainhub/plain-app)**, de iSmartCoding y sus colaboradores, iniciada el 27 de diciembre de 2026 a partir de la versión 4.0.17. No está afiliada a PlainApp ni respaldada por ese proyecto.

## Compilar

Hacen falta JDK 17 y 21, el SDK y el NDK de Android, y Rust con rustup.

```bash
./gradlew :app:assembleGithubDebug
```

El APK queda en `app/build/outputs/apk/github/debug/`. Para comprobar los cambios: `bash scripts/check-ci.sh`.

## Incorporar cambios de PlainApp

```bash
git remote add upstream https://github.com/plainhub/plain-app.git
git fetch upstream && git merge upstream/main
```

Los paquetes de Kotlin conservan el nombre `com.ismartcoding.plain` para que estas mezclas sean sencillas.

## Licencia

[GNU AGPL v3](LICENSE), igual que PlainApp. Si distribuyes Trasvase o una versión modificada, debes ofrecer su código con la misma licencia.
