# Checklist de validación previa a producción (AVS.04.02.01)

Marca cada punto antes de pasar de pruebas internas a producción. Las filas con (app) se
pueden comprobar en la pantalla **Validación previa a producción** de cada app.

| # | Criterio | Android (Google Play) | iOS (App Store) | LogiRuta Cliente | LogiRuta Conductor |
|---|---|---|---|---|---|
| 1 | Uso de API (app) | API objetivo 36, sin API obsoletas | SDK vigente de Xcode, sin API privadas | ☐ | ☐ |
| 2 | Diseño adaptativo | Teléfono y tableta; recorte de pantalla | Varios iPhone/iPad; áreas seguras | ☐ | ☐ |
| 3 | Rendimiento | Arranque rápido, sin ANR | Arranque rápido, sin cierres | ☐ | ☐ |
| 4 | Seguridad | TLS, sin llaves en el código | TLS (ATS), Keychain, sin llaves en el código | ☐ | ☐ |
| 5 | Permisos (app) | Declaración de ubicación y divulgación destacada | Textos de propósito claros | ☐ | ☐ |
| 6 | Privacidad (app) | Seguridad de datos y política publicada | Etiquetas de privacidad y política publicada | ☐ | ☐ |
| 7 | Firma y paquete (app) | AAB/APK firmado, versión incrementada | IPA firmado con perfil correcto | ☐ | ☐ |
| 8 | Accesibilidad | TalkBack, contraste, texto escalable | VoiceOver, contraste, Dynamic Type | ☐ | ☐ |
| 9 | Canal correcto | Pública (Cliente) | Pública (Cliente) | ☐ | — |
| 10 | Canal correcto | App privada de la organización | App personalizada (Apple Business Manager) | — | ☐ |

## Pruebas manuales mínimas

- Instalar el APK/AAB firmado en un teléfono de gama baja y uno de gama alta.
- Negar cada permiso y comprobar que la app no se cierra.
- Cliente: confirmar que **no** pide ubicación en segundo plano.
- Conductor: confirmar la divulgación destacada antes del permiso de segundo plano y la
  notificación persistente mientras la ruta está activa.
- Modo claro/oscuro, rotación y fuente grande.
