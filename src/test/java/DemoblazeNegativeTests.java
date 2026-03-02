import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class DemoblazeNegativeTests {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    public void setUp() {
        // Configura la ruta de tu driver si es necesario
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        driver.get("https://www.demoblaze.com");
    }

    @Test
    @Order(1)
    @DisplayName("PN: Enviar formulario de contacto vacío")
    public void testEmptyContactForm() {
        driver.findElement(By.linkText("Contact")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("exampleModal")));

        // Hacer clic en "Send message" sin llenar nada
        driver.findElement(By.xpath("//button[text()='Send message']")).click();

        // Validación: El sistema suele mostrar una alerta o simplemente cerrar el modal.
        // En Demoblaze, se dispara un alert de JS diciendo "Thanks for the message!!"
        // (lo cual es un comportamiento cuestionable, ideal para un reporte negativo).
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String alertText = alert.getText();
        alert.accept();

        assertNotNull(alertText, "La alerta debería aparecer confirmando el envío (falla de validación de campos)");
    }

    @Test
    @Order(2)
    @DisplayName("PN: Capturar alerta sin acción previa")
    public void testAlertWithoutAction() {
        // Intentamos capturar una alerta sin haber hecho clic en nada
        assertThrows(TimeoutException.class, () -> {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(2));
            shortWait.until(ExpectedConditions.alertIsPresent());
        }, "No debería existir ninguna alerta sin haber interactuado con 'Add to cart'");
    }

    @Test
    @Order(3)
    @DisplayName("PN: Intentar eliminar producto inexistente en carrito")
    public void testDeleteNonExistentProduct() {
        driver.findElement(By.id("cartur")).click();
        wait.until(ExpectedConditions.urlContains("cart.html"));

        // Intentar buscar el link "Delete" cuando el carrito está vacío
        boolean isDeletePresent = driver.findElements(By.linkText("Delete")).size() > 0;

        assertFalse(isDeletePresent, "El botón 'Delete' no debería ser visible si no hay productos.");
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}