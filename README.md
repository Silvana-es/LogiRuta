# LogiRuta — AVS.04.02.01 Plataformas y canales de distribución

Proyecto de **Android Studio** (Kotlin + una clase en Java) con las dos aplicaciones del
caso práctico, más la automatización de despliegue descrita en el reporte.

| Módulo | applicationId | Canal de distribución |
|---|---|---|
| `apps/cliente` — LogiRuta Cliente | `mx.logiruta.cliente` | Pública: Google Play y App Store (AAB) |
| `apps/conductor` — LogiRuta Conductor | `mx.logiruta.conductor` | Privada: Google Play administrado / App personalizada, Firebase App Distribution (APK) |
| `core` | — | Biblioteca común: modelos, repositorio de datos de ejemplo y `ValidadorPublicacion` (Java) |

## Cómo abrirlo

1. Android Studio (Narwhal o más reciente) → **Open** → carpeta `LogiRuta`.
2. Espera la sincronización de Gradle (usa JDK 17 o 21; Android Studio ya lo incluye) e
   instala el SDK 36 si lo pide.
3. Elige la configuración de ejecución `apps.cliente` o `apps.conductor` y un emulador
   (Pixel, API 36), y pulsa **Run**.

## Qué hace cada app (demo académica, sin servidor real)

**Cliente:** rastreo por código (`LR-1001` a `LR-1004`), programar entrega, notificaciones de
estado (permiso pedido en contexto), ubicación **aproximada y solo en primer plano**
(opcional), política de privacidad y pantalla de *Validación previa a producción*.
No declara ubicación en segundo plano (minimización de datos).

**Conductor:** acceso con correo `@logiruta.mx` y código MFA de 6 dígitos (solo valida el
formato; en producción iría SSO + MFA real), ruta del día, **divulgación destacada** antes
de pedir la ubicación en segundo plano, servicio en primer plano de tipo ubicación con
notificación persistente, evidencia de entrega con foto y su propia validación previa.

Los datos son de ejemplo (`RepositorioEnvios`); la ubicación del Conductor se muestra en
pantalla y no se envía a ningún servidor.

## Pruebas

```bash
./gradlew :core:testDebugUnitTest
```

Cubren el `ValidadorPublicacion` (API objetivo, versión semántica, ubicación en segundo
plano, política de privacidad) y el repositorio.

## Paquetes firmados

Ver `docs/guia-despliegue.md`. Sin variables de entorno de firma, `assembleRelease` /
`bundleRelease` generan el paquete **sin firmar**; los secretos nunca están en el código.

## Estructura (reporte, sección 7)

```
apps/cliente, apps/conductor   código de cada app
core/                          módulo común
fastlane/                      Fastfile, Appfile, Matchfile
.github/workflows/             ci.yml, release-android.yml, release-ios.yml
docs/                          política de privacidad, checklist, guía, lista de capturas
```

## Notas importantes

- La política de privacidad debe publicarse (por ejemplo GitHub Pages desde `/docs`) y su
  URL ponerse en `gradle.properties` (`logiruta.politicaUrl`); mientras diga `TU-USUARIO`,
  la validación del Cliente marcará ese punto como pendiente.
- Los *lanes* y el workflow de **iOS son plantillas**: necesitan proyectos de Xcode que no
  forman parte de este proyecto de Android Studio.
- Los requisitos de las tiendas cambian cada año; confírmalos en la documentación oficial.
