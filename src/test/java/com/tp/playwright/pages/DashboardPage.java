package com.tp.playwright.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/**
 * FASE 3 - Pantalla posterior al login exitoso (/secure).
 *
 * La consigna pide extraer esta clase "si accede a pantalla post-login".
 * Se separa de LoginPage porque es otra pantalla, con otros elementos y otras
 * acciones posibles: mezclarlas en una sola clase haria que LoginPage tuviera
 * metodos que no aplican cuando el login todavia no ocurrio.
 */
public class DashboardPage {

    private final Page page;

    // --- Locators como atributos de clase ---
    private final Locator mensajeFlash;
    private final Locator encabezado;
    private final Locator botonSalir;

    public DashboardPage(Page page) {
        this.page = page;
        this.mensajeFlash = page.locator("#flash");
        this.encabezado = page.locator("h2");
        this.botonSalir = page.locator("a.button");
    }

    /** Texto del cartel de confirmacion. */
    public String textoDelMensaje() {
        return mensajeFlash.innerText().trim();
    }

    /** Titulo grande de la pantalla; en /secure dice "Secure Area". */
    public String encabezado() {
        return encabezado.innerText().trim();
    }

    public String urlActual() {
        return page.url();
    }

    /** true si realmente estamos dentro del area segura. */
    public boolean estaVisible() {
        return botonSalir.isVisible();
    }

    /** Cierra la sesion y vuelve al login. */
    public void salir() {
        botonSalir.click();
    }
}
