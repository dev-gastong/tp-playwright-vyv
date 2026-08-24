package com.tp.playwright.base;

import java.lang.reflect.Method;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.RegisterExtension;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;

/**
 * FASE 2 y FASE 4 de la consigna.
 *
 * Clase base de la que heredan todos los tests. Se encarga de abrir el
 * navegador antes de cada test y de cerrarlo despues, para que cada test
 * escriba solo lo suyo.
 *
 * POR QUE UN NAVEGADOR NUEVO POR CADA TEST
 * Los objetos se crean en @BeforeEach y no una sola vez para toda la clase.
 * Asi cada test arranca con cookies, sesion y almacenamiento vacios: si un
 * test deja sesion iniciada, no contamina al siguiente. Es mas lento, pero
 * evita el peor problema de los tests de UI, que es que el resultado dependa
 * del orden en que corrieron.
 *
 * LAS CUATRO CAPAS DE PLAYWRIGHT
 *   Playwright      -> el motor; abre el proceso que maneja los navegadores
 *   Browser         -> el navegador en si (Chromium, Firefox o WebKit)
 *   BrowserContext  -> una sesion aislada, equivale a una ventana de incognito
 *   Page            -> una pestana concreta, donde se navega y se hace clic
 */
public abstract class BaseTest {

    /** Donde quedan los screenshots y los traces. */
    private static final Path CARPETA_REPORTES = Paths.get("build", "playwright");

    protected Playwright playwright;
    protected Browser browser;
    protected BrowserContext context;
    protected Page page;

    /** Se pone en true si el test fallo; lo usa tearDown para decidir el screenshot. */
    private boolean fallo;

    /**
     * FASE 4 - Deteccion de fallos.
     *
     * @AfterEach no recibe informacion sobre si el test paso o fallo. Esta
     * extension si: AfterTestExecutionCallback corre JUSTO DESPUES del metodo
     * de test y JUSTO ANTES de @AfterEach, y puede consultar si quedo una
     * excepcion pendiente. De ahi sale el dato para sacar screenshot solo
     * cuando algo se rompio.
     *
     * No puede ser private: JUnit exige que los campos @RegisterExtension de
     * instancia sean accesibles.
     */
    @RegisterExtension
    final AfterTestExecutionCallback detectorDeFallos =
            contexto -> this.fallo = contexto.getExecutionException().isPresent();

    @BeforeEach
    void setUp() {
        playwright = Playwright.create();

        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(esHeadless()));

        context = browser.newContext();

        // FASE 4 - Tracing. Graba cada paso del test con capturas y el DOM.
        // Si un test falla en el CI, el .zip permite reproducir exactamente lo
        // que vio el navegador, sin tener que adivinar. Se abre en
        // https://trace.playwright.dev  (o con: npx playwright show-trace archivo.zip)
        context.tracing().start(new Tracing.StartOptions()
                .setScreenshots(true)
                .setSnapshots(true)
                .setSources(true));

        page = context.newPage();
    }

    @AfterEach
    void tearDown(TestInfo info) {
        String nombreArchivo = nombreDeArchivo(info);

        // FASE 4 - Screenshot SOLO si el test fallo.
        // Va antes de cerrar el context: despues la pagina ya no existe.
        if (fallo && page != null) {
            page.screenshot(new Page.ScreenshotOptions()
                    .setPath(CARPETA_REPORTES.resolve(nombreArchivo + ".png"))
                    .setFullPage(true));
        }

        if (context != null) {
            // El trace se guarda siempre, pase o falle el test.
            context.tracing().stop(new Tracing.StopOptions()
                    .setPath(CARPETA_REPORTES.resolve(nombreArchivo + ".zip")));
            context.close();
        }
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            // Cierra el proceso del navegador. Sin esto quedan procesos
            // colgados consumiendo memoria despues de correr la suite.
            playwright.close();
        }
    }

    /**
     * Headless = sin ventana visible. Es obligatorio en el CI, que no tiene
     * pantalla. En local se puede ver el navegador con:
     *   ./gradlew test -Pheadless=false
     */
    private boolean esHeadless() {
        return !"false".equalsIgnoreCase(System.getProperty("headless"));
    }

    /** Nombre de archivo a partir del test, sin caracteres problematicos. */
    private String nombreDeArchivo(TestInfo info) {
        String metodo = info.getTestMethod().map(Method::getName).orElse("test");
        String clase = info.getTestClass().map(Class::getSimpleName).orElse("Test");
        return (clase + "_" + metodo).replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
