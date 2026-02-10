package tests;


import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;


import java.time.Duration;

public class Bitacora {

    WebDriver driver;
    WebDriverWait wait;

    @BeforeEach
    public void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(3));
    }

    public static void typeSlowly(WebElement element, String text, int delayMillis) throws InterruptedException {
        for (char c : text.toCharArray()) {
            element.sendKeys(Character.toString(c));
            Thread.sleep(delayMillis);
        }
    }

    public static void login(WebDriver driver, WebDriverWait wait) throws InterruptedException {
        try {
            WebElement emailField = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("/html/body/app-root/app-layout-auth/app-login-page/main/div/div/form/div[1]/input")));
            typeSlowly(emailField, "torre@techo.com", 100);

            WebElement passwordField = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("/html/body/app-root/app-layout-auth/app-login-page/main/div/div/form/div[2]/input")));
            typeSlowly(passwordField, "P#2043*", 100);

            driver.findElement(By.xpath("//button[contains(text(),'Iniciar sesión') or @type='submit']")).click();

            wait.until(ExpectedConditions.urlContains("configuraciones/users"));
            logAction("Inicio de sesión exitoso");
        } catch (Exception e) {
            logAction("Error durante el login: " + e.getMessage());
        }
    }

    public static void logAction(String message) {
        logToFile(message);
        System.out.println(message);
    }

    public static void logToFile(String message) {
        String logFile = "bitacora_test_log.txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile, true))) {
            String timestamp = LocalDateTime.now().toString();
            writer.write("[" + timestamp + "] " + message + "\n");
        } catch (IOException e) {
            System.err.println("Error al escribir en el archivo de log: " + e.getMessage());
        }
    }



    /*Valida que al editar pueda registrarse la hora de entrada,
     la hora de salida y el Tiempo tomado y que se agreguen correctamente a su respectiva columna*/
    @Test
    public void editarBitacora() throws InterruptedException {
        driver.get("https://test.herramientas.com/auth/login");

        try {
            logToFile("\n================== NUEVA PRUEBA ==================\n");
            logAction("Test editaeBitacora: valida que se pueda editar y guardar la bitacora correctamente");
            login(driver, wait);
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("logo-sidebar")));
            driver.findElement(By.xpath("//*[@id=\"logo-sidebar\"]/div/ul/li[1]/button/span[2]")).click();
            driver.findElement(By.xpath("//*[@id=\"logo-sidebar\"]/div/ul/li[1]/ul/li[4]")).click();

            WebElement inicioFecha = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-bitacora-seguimiento-page/main/form/div[1]/input")));
            inicioFecha.clear();
            inicioFecha.sendKeys("01-09-2025");
            inicioFecha.sendKeys(Keys.TAB);
            logAction("✔️Fecha: 01-09-2025");

            Thread.sleep(1000);

            WebElement FinFecha = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-bitacora-seguimiento-page/main/form/div[2]/input")));
            FinFecha.clear();
            FinFecha.sendKeys("30-09-2025");
            FinFecha.sendKeys(Keys.TAB);

            Thread.sleep(1000);

            WebElement BuscarBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-bitacora-seguimiento-page/main/form/div[6]/button")));
            BuscarBtn.click();

            Thread.sleep(1000);

            WebElement DisplayBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-bitacora-seguimiento-page/main/app-expandable-table/div/table/tbody/tr[1]/td[1]/span")));
            DisplayBtn.click();
            Thread.sleep(1000);
            WebElement EditBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-bitacora-seguimiento-page/main/app-expandable-table/div/table/tbody/tr[2]/td[14]/button")));
            EditBtn.click();

            Thread.sleep(1000);

            WebElement time = driver.findElement(By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-bitacora-seguimiento-page/main/app-modal-add-item-log/div/form/div/div[2]/div[2]/div/form/div[3]/div[1]/input"));
            time.clear();
            Thread.sleep(300);
            time.sendKeys("08:00am");
            Thread.sleep(300);
            logAction("✔️Hora Inicio: 8:20am");
            Thread.sleep(8000);
            WebElement endtime = driver.findElement(By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-bitacora-seguimiento-page/main/app-modal-add-item-log/div/form/div/div[2]/div[2]/div/form/div[3]/div[2]/input"));
            endtime.clear();
            Thread.sleep(300);
            endtime.sendKeys("08:20am");
            Thread.sleep(300);
            logAction("✔️Hora Fin: 8:20am");

            WebElement tiempoMaximo = driver.findElement(By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-bitacora-seguimiento-page/main/app-modal-add-item-log/div/form/div/div[2]/div[2]/div/form/div[4]/div[1]/input"));
            String valorTiempoMaximo = tiempoMaximo.getAttribute("value");

            if ("00:20".equals(valorTiempoMaximo)) {
                logAction("✔️ Tiempo máximo correcto: " + valorTiempoMaximo);
            } else {
                logAction("❌ Tiempo máximo incorrecto: " + valorTiempoMaximo);
            }

            WebElement Observaciones = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-bitacora-seguimiento-page/main/app-modal-add-item-log/div/form/div/div[2]/div[2]/div/form/div[6]/textarea")));
            Observaciones.clear();
            typeSlowly(Observaciones, "Tecnolika ", 50);
            logAction("✔️Observaciones: Tecnolika");

            WebElement GuardarBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-bitacora-seguimiento-page/main/app-modal-add-item-log/div/form/div/div[2]/div[3]/button[1]")));
            GuardarBtn.click();

            Thread.sleep(1000);

            WebElement Display1Btn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-bitacora-seguimiento-page/main/app-expandable-table/div/table/tbody/tr[1]/td[1]/span")));
            Display1Btn.click();

            WebElement entrada = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//td[contains(text(),'08:00:00')]")));
            WebElement salida = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//td[contains(text(),'08:20:00')]")));
            WebElement tiempo = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//td[contains(text(),'00:20:00')]")));
            WebElement maximo = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//td[contains(text(),'00:20:00')]")));

            System.out.println(" Hora de entrada: " + entrada.getText());
            System.out.println(" Hora de salida: " + salida.getText());
            System.out.println(" Tiempo registrado: " + tiempo.getText());
            System.out.println(" Máximo permitido: " + maximo.getText());

            // ✅ Éxito: log al archivo
            logAction("✔️ Test editarBitacora PASÓ correctamente.");

        } catch (Exception e) {
            logAction("❌ Test editarBitacora FALLO: " + e.getMessage());
            e.printStackTrace();
        }
    }

}
