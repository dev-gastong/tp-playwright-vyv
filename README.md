# TP — Playwright + Java + Gradle

Automatización de un flujo de login sobre <https://the-internet.herokuapp.com>.

**Materia:** Validación y Verificación de Programas — Tercer Año

---

## Stack

| Herramienta | Versión |
|---|---|
| Java | 17 (Temurin) |
| Gradle | 9.5.1 (vía wrapper) |
| Playwright Java | 1.49.0 |
| JUnit | 5.11.4 |

---

## Cómo correrlo

Primero, una sola vez, descargar los navegadores:

```bash
./gradlew installPlaywright
```

Después, correr la suite:

```bash
./gradlew test
```

Correr un solo test:

```bash
./gradlew test --tests "PrimerTest"
```

Ver el navegador en pantalla mientras corre (por defecto va oculto):

```bash
./gradlew test -Pheadless=false
```

---

## Estructura

```
src/test/java/com/tp/playwright/
├── base/
│   └── BaseTest.java        Abre y cierra el navegador; tracing y screenshots
├── pages/
│   ├── LoginPage.java       Page Object de /login
│   └── DashboardPage.java   Page Object de /secure
└── tests/
    ├── PrimerTest.java      Prueba de humo: la página carga
    └── LoginTest.java       Login exitoso y login fallido
```

---

## Los tests

| Test | Qué verifica |
|---|---|
| `test_tituloDeLaPaginaDeLogin` | La página carga y el título es "The Internet" |
| `test_loginExitoso` | Con `tomsmith` / `SuperSecretPassword!` redirige a `/secure` y muestra el mensaje de éxito |
| `test_loginFallido` | Con credenciales inválidas se queda en `/login` y muestra "Your username is invalid!" |

Las credenciales son las públicas que el sitio provee para practicar.

---

## Evidencias

Después de correr los tests quedan en `build/`:

| Ruta | Contenido |
|---|---|
| `build/reports/tests/test/index.html` | Reporte HTML de JUnit |
| `build/playwright/*.zip` | Trace de cada test (siempre) |
| `build/playwright/*.png` | Screenshot **solo de los tests que fallaron** |

Para abrir un trace: subirlo a <https://trace.playwright.dev> o ejecutar

```bash
npx playwright show-trace build/playwright/LoginTest_test_loginExitoso.zip
```

El trace permite ver paso a paso qué hizo el navegador: cada acción, el DOM en
ese momento y una captura. Es lo que evita tener que adivinar por qué falló un
test en el servidor de CI, donde no se puede mirar la pantalla.

---

## Integración continua

El workflow `.github/workflows/playwright-tests.yml` corre la suite en GitHub
Actions con cada push a `main`. Sube el reporte, los traces y los screenshots
como artefactos descargables, incluso cuando los tests fallan.
