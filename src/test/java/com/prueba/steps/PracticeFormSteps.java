package com.prueba.steps;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PracticeFormSteps {

    private WebDriver driver;
    private WebDriverWait wait;

    private static final By MODAL_TITLE_LOCATOR = By.id("example-modal-title");
    private static final By SUBMIT_BUTTON_LOCATOR = By.id("submit");


    @Before
    public void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        // Aumentado a 20 segundos por seguridad
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    @After
    public void teardown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Given("que el usuario esta en la pagina de registro {string}")
    public void elUsuarioEstaEnLaPaginaDeRegistro(String url) {
        driver.get(url);
    }

    @When("el usuario ingresa sus datos obligatorios")
    public void elUsuarioIngresaSusDatosObligatorios(List<Map<String, String>> dataTable) {
        Map<String, String> data = dataTable.get(0);
        ingresarDatos(data);
    }

    @When("el usuario ingresa sus datos completos")
    public void elUsuarioIngresaSusDatosCompletos(List<Map<String, String>> dataTable) {
        Map<String, String> data = dataTable.get(0);
        ingresarDatos(data);
    }

    private void ingresarDatos(Map<String, String> data) {
        escribirTexto(By.id("firstName"), data.get("firstName"));
        escribirTexto(By.id("lastName"), data.get("lastName"));

        if (data.containsKey("email")) {
            escribirTexto(By.id("userEmail"), data.get("email"));
        }

        if (data.containsKey("gender")) {
            seleccionarGenero(data.get("gender"));
        }

        if (data.containsKey("mobileNumber")) {
            escribirTexto(By.id("userNumber"), data.get("mobileNumber"));
        }

        if (data.containsKey("hobbies")) {
            seleccionarHobby(data.get("hobbies"));
        }

        if (data.containsKey("currentAddress")) {
            escribirTexto(By.id("currentAddress"), data.get("currentAddress"));
        }
    }

    private void escribirTexto(By locator, String texto) {

        if (texto != null && !texto.isEmpty()) {
            WebElement element = driver.findElement(locator);

            // **REFORZADO:** Hacemos scroll al elemento antes de escribir
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);

            element.clear();
            element.sendKeys(texto);
        }
    }

    private void seleccionarGenero(String genero) {
        String selector = "";
        switch (genero.toLowerCase()) {
            case "male":
                selector = "label[for='gender-radio-1']";
                break;
            case "female":
                selector = "label[for='gender-radio-2']";
                break;
            case "other":
                selector = "label[for='gender-radio-3']";
                break;
            default:
                throw new IllegalArgumentException("Género no válido: " + genero);
        }

        // **REFORZADO:** Espera explícita para que la etiqueta sea clickeable
        WebElement genderLabel = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector(selector))
        );

        // Clic con JavaScript para asegurar la interacción en la UI
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", genderLabel);
    }

    private void seleccionarHobby(String hobby) {
        String selector = "";
        switch (hobby.toLowerCase()) {
            case "sports":
                selector = "label[for='hobbies-checkbox-1']";
                break;
            case "reading":
                selector = "label[for='hobbies-checkbox-2']";
                break;
            case "music":
                selector = "label[for='hobbies-checkbox-3']";
                break;
            default:
                throw new IllegalArgumentException("Hobby no válido: " + hobby);
        }
        WebElement hobbyLabel = driver.findElement(By.cssSelector(selector));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", hobbyLabel);
    }

    @When("el usuario ingresa unicamente el campo {string} con valor {string}")
    public void elUsuarioIngresaUnicamenteElCampo(String campo, String valor) {
        switch (campo.toLowerCase()) {
            case "first name":
                escribirTexto(By.id("firstName"), valor);
                break;
            case "last name":
                escribirTexto(By.id("lastName"), valor);
                break;
            case "email":
                escribirTexto(By.id("userEmail"), valor);
                break;
            case "mobile number":
                escribirTexto(By.id("userNumber"), valor);
                break;
            default:
                break;
        }
    }

    @And("el usuario hace click en el boton Submit")
    public void elUsuarioHaceClickEnElBotonSubmit() {
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // **REFORZADO:** Limpieza Agresiva de la UI
        js.executeScript("document.getElementsByTagName('footer')[0].remove();");
        // Comprobamos si 'fixedban' existe antes de intentar eliminarlo
        if (driver.findElements(By.id("fixedban")).size() > 0) {
            js.executeScript("document.getElementById('fixedban').remove();");
        }

        WebElement submitButton = driver.findElement(SUBMIT_BUTTON_LOCATOR);

        // **REFORZADO:** Doble Scroll para centrar el botón
        js.executeScript("arguments[0].scrollIntoView(true);", submitButton);
        js.executeScript("window.scrollBy(0, 100);");

        // Clic Forzado
        js.executeScript("arguments[0].click();", submitButton);
    }

    @Then("el registro debe mostrar la ventana de confirmacion con el mensaje {string}")
    public void elRegistroDebeMostrarLaVentanaDeConfirmacionConElMensaje(String expectedTitle) {
        // Espera explícita a que el título sea visible
        WebElement modalTitleElement = wait.until(
                ExpectedConditions.visibilityOfElementLocated(MODAL_TITLE_LOCATOR)
        );

        String actualTitle = modalTitleElement.getText();

        assertEquals(expectedTitle, actualTitle, "El título del modal no coincide.");
    }

    @And("los datos de {string} deben ser validados en la tabla de confirmacion")
    public void losDatosDeDebenSerValidadosEnLaTablaDeConfirmacion(String nombreCompletoEsperado) {
        WebElement modalTable = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("table-responsive")));

        List<WebElement> rows = modalTable.findElements(By.tagName("tr"));
        boolean found = false;
        for (WebElement row : rows) {
            if (row.getText().contains("Student Name")) {
                String studentNameActual = row.findElements(By.tagName("td")).get(1).getText();
                assertEquals(nombreCompletoEsperado, studentNameActual, "El nombre completo en el modal no coincide.");
                found = true;
                break;
            }
        }
        assertTrue(found, "No se encontró la fila 'Student Name' en el modal de confirmación.");

        wait.until(ExpectedConditions.elementToBeClickable(By.id("closeLargeModal"))).click();
    }

    @Then("el formulario debe permanecer visible")
    public void elFormularioDebePermanecerVisible() {
        assertTrue(driver.findElement(SUBMIT_BUTTON_LOCATOR).isDisplayed(), "El botón Submit ya no está visible.");
    }

    @And("el campo {string} debe mostrar un borde de error \\(rojo)")
    public void elCampoDebeMostrarUnBordeDeErrorRojo(String fieldName) {
        By locator = switch (fieldName.toLowerCase()) {
            case "first name" -> By.id("firstName");
            case "last name" -> By.id("lastName");
            case "mobile number" -> By.id("userNumber");
            default -> throw new IllegalArgumentException("Campo de validación no mapeado: " + fieldName);
        };
        WebElement requiredField = driver.findElement(locator);
        String borderColor = requiredField.getCssValue("border-color");
        assertTrue(borderColor.contains("rgb(220, 53, 69)") || borderColor.contains("220, 53, 69"),
                "El borde del campo " + fieldName + " no es rojo. Color actual: " + borderColor);
    }
}