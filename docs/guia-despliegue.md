# Guía de despliegue (AVS.04.02.01)

## 1. Generar el paquete firmado

```bash
export KEYSTORE_PATH=$PWD/upload.jks      # la llave NO se sube al repositorio
export KEYSTORE_PASSWORD=...   KEY_ALIAS=...   KEY_PASSWORD=...
export BUILD_NUMBER=1

./gradlew :apps:cliente:bundleRelease      # AAB -> apps/cliente/build/outputs/bundle/release/
./gradlew :apps:conductor:assembleRelease  # APK -> apps/conductor/build/outputs/apk/release/
```

Crear la llave de carga (una sola vez):

```bash
keytool -genkeypair -v -keystore upload.jks -alias logiruta-upload \
        -keyalg RSA -keysize 2048 -validity 10000
```

En Android Studio también: **Build > Generate Signed App Bundle / APK**.

## 2. Publicar con etiquetas de versión

```bash
git checkout -b release/1.0.0 develop
# subir versionName en apps/*/build.gradle.kts
git checkout main && git merge --no-ff release/1.0.0
git tag -a v1.0.0 -m "LogiRuta 1.0.0"
git push origin main --tags     # dispara .github/workflows/release-android.yml
```

## 3. Secretos de GitHub necesarios

| Secreto | Uso |
|---|---|
| KEYSTORE_BASE64 | Llave de carga codificada (`base64 -w0 upload.jks`) |
| KEYSTORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD | Firma del paquete |
| FIREBASE_TOKEN, FIREBASE_APP_ID_CONDUCTOR | Firebase App Distribution |
| PLAY_JSON_KEY | Cuenta de servicio de Google Play (permiso mínimo) |
| MATCH_GIT_URL, MATCH_PASSWORD | Certificados de iOS (plantilla) |
| APP_STORE_CONNECT_KEY_ID, _ISSUER_ID, _KEY_CONTENT | Llave de API de App Store Connect (plantilla) |

Configura en GitHub: *Settings > Environments > production* con **revisores obligatorios**
(doble aprobación) y protege las ramas `main` y `develop`.

## 4. Canales

- **Cliente:** pruebas internas → cerradas → producción escalonada (10 % → 50 % → 100 %).
- **Conductor:** app privada de la organización en Google Play administrado y App
  personalizada en Apple Business Manager; Firebase App Distribution / TestFlight para el piloto.
