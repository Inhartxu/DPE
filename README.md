# DPE

App Android que se actualiza sola al abrirse, descargando la última versión publicada en [GitHub Releases](../../releases).

## Cómo funciona la actualización

1. Al abrir la app, consulta la última release de este repositorio.
2. Compara su versión con la instalada.
3. Si hay una versión nueva, descarga el APK y pide confirmación para instalarla.

Android no permite instalar actualizaciones en silencio: el usuario siempre confirma la instalación.

## Requisitos para instalar actualizaciones sin desinstalar

Todas las versiones deben firmarse con la **misma clave**. La clave nunca se sube al repositorio: se guarda en los *GitHub Secrets*.

## Publicar una versión

1. Sube el número de versión en `app/build.gradle.kts` (`versionCode` y `versionName`).
2. Crea una etiqueta con el formato `vX.Y.Z`, por ejemplo `v1.0.1`.
3. GitHub Actions compila el APK firmado y lo publica como release.

## Estado

Proyecto en desarrollo.

## Copyright

© 2026 Inhartxu. Todos los derechos reservados. La aplicación no puede comercializarse ni venderse. Consulta el archivo [LICENSE](LICENSE).
