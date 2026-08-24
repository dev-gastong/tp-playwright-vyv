package com.tp.playwright.tests;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.tp.playwright.base.BaseTest;
import com.tp.playwright.pages.DashboardPage;
import com.tp.playwright.pages.LoginPage;

/**
 * FASE 3 - Tests de login usando Page Object Model.
 *
 * Comparado con PrimerTest, aca no aparece ni un selector CSS: todo el
 * conocimiento del HTML quedo encerrado en LoginPage y DashboardPage. El test
 * describe QUE se prueba, no COMO se encuentra cada campo.
 */
class LoginTest extends BaseTest {

    // Credenciales publicas que provee the-internet.herokuapp.com para practicar.
    private static final String USUARIO_VALIDO = "tomsmith";
    private static final String PASSWORD_VALIDA = "SuperSecretPassword!";

    private LoginPage loginPage;

    /**
     * Corre DESPUES del @BeforeEach de BaseTest.
     *
     * JUnit garantiza ese orden: primero los @BeforeEach heredados de la clase
     * padre, despues los de la clase hija. Por eso aca "page" ya existe.
     */
    @BeforeEach
    void abrirPantallaDeLogin() {
        loginPage = new LoginPage(page);
        loginPage.navegar();
    }

    @Test
    @DisplayName("Login exitoso: con credenciales validas entra al area segura")
    void test_loginExitoso() {
        loginPage.login(USUARIO_VALIDO, PASSWORD_VALIDA);

        DashboardPage dashboard = new DashboardPage(page);

        // assertAll evalua TODAS las condiciones aunque alguna falle, y despues
        // informa juntas las que fallaron. Con asserts sueltos, el primero que
        // falla corta el test y oculta el estado de los demas.
        assertAll("El login deberia haber llevado al area segura",
                () -> assertTrue(dashboard.urlActual().endsWith("/secure"),
                        "No redirigio a /secure, quedo en: " + dashboard.urlActual()),
                () -> assertTrue(dashboard.textoDelMensaje().contains("You logged into a secure area!"),
                        "No aparecio el mensaje de exito"),
                () -> assertEquals("Secure Area", dashboard.encabezado(),
                        "El encabezado de la pantalla no es el esperado"));
    }

    @Test
    @DisplayName("Login fallido: con credenciales invalidas muestra el error y no entra")
    void test_loginFallido() {
        loginPage.login("usuario_inexistente", "clave_incorrecta");

        assertAll("El login deberia haber sido rechazado",
                () -> assertTrue(loginPage.urlActual().endsWith("/login"),
                        "No deberia haber salido del login, pero fue a: " + loginPage.urlActual()),
                () -> assertTrue(loginPage.textoDelMensaje().contains("Your username is invalid!"),
                        "No aparecio el mensaje de error esperado"));
    }
}
