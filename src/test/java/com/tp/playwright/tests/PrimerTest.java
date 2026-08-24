package com.tp.playwright.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.tp.playwright.base.BaseTest;

/**
 * FASE 2 - Primer test.
 *
 * Sirve como prueba de humo: si este test pasa, quiere decir que el proyecto
 * compila, que Playwright encontro el navegador y que hay salida a internet.
 * Cuando algo se rompe en el entorno, conviene correr este primero para saber
 * si el problema es del setup o del test que se esta escribiendo.
 *
 * Todavia no usa Page Objects a proposito: eso llega en la Fase 3.
 */
class PrimerTest extends BaseTest {

    @Test
    @DisplayName("La pagina de login carga y su titulo es 'The Internet'")
    void test_tituloDeLaPaginaDeLogin() {
        page.navigate("https://the-internet.herokuapp.com/login");

        assertEquals("The Internet", page.title(),
                "El titulo de la pagina no es el esperado");
    }
}
