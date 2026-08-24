package com.tp.playwright.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/**
 * FASE 3 - Page Object Model.
 *
 * QUE ES EL PATRON
 * Cada pantalla de la aplicacion se representa con una clase que concentra
 * DOS cosas: donde estan sus elementos (los locators) y que se puede hacer en
 * ella (los metodos). El test entonces se escribe en lenguaje de negocio
 * ("hacer login") en vez de en lenguaje de HTML ("llenar #username").
 *
 * PARA QUE SIRVE
 * Si manana el desarrollador renombra el id "username" a "user", hay que
 * corregir UNA linea en esta clase. Sin el patron habria que buscar y corregir
 * ese selector en cada test que haga login.
 */
public class LoginPage {

    private static final String URL = "https://the-internet.herokuapp.com/login";

    private final Page page;

    // --- Locators como atributos de clase (lo pide la consigna) ---
    // Un Locator NO busca el elemento al crearse: es una "receta" de como
    // encontrarlo. La busqueda real ocurre recien al usarlo (fill, click...).
    // Por eso se pueden declarar aca aunque la pagina todavia no este cargada.
    private final Locator campoUsuario;
    private final Locator campoPassword;
    private final Locator botonIngresar;
    private final Locator mensajeFlash;

    public LoginPage(Page page) {
        this.page = page;
        this.campoUsuario = page.locator("#username");
        this.campoPassword = page.locator("#password");
        this.botonIngresar = page.locator("button[type='submit']");
        this.mensajeFlash = page.locator("#flash");
    }

    /** Abre la pantalla de login. */
    public void navegar() {
        page.navigate(URL);
    }

    /**
     * Completa el formulario y lo envia.
     *
     * No hace falta ningun sleep ni espera manual: Playwright aplica
     * "auto-waiting", o sea que antes de cada accion espera solo a que el
     * elemento exista, sea visible y este habilitado. Es la diferencia mas
     * grande con Selenium, donde estas esperas hay que escribirlas a mano.
     */
    public void login(String usuario, String password) {
        campoUsuario.fill(usuario);
        campoPassword.fill(password);
        botonIngresar.click();
    }

    /** Texto del cartel verde o rojo que aparece arriba. */
    public String textoDelMensaje() {
        return mensajeFlash.innerText().trim();
    }

    public String urlActual() {
        return page.url();
    }

    public String titulo() {
        return page.title();
    }
}
