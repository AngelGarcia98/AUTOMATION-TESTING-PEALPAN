package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import org.openqa.selenium.support.ui.Select;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;



public class reporteCaducidades{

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
            typeSlowly(emailField, "torre@tecno.com", 100);

            WebElement passwordField = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("/html/body/app-root/app-layout-auth/app-login-page/main/div/div/form/div[2]/input")));
            typeSlowly(passwordField, "Pa#2023*", 100);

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
        String logFile = "RevisionFisio_test_log.txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile, true))) {
            String timestamp = LocalDateTime.now().toString();
            writer.write("[" + timestamp + "] " + message + "\n");
        } catch (IOException e) {
            System.err.println("Error al escribir en el archivo de log: " + e.getMessage());
        }
    }

    public void seleccionarConDelay(WebElement dropdown, int index, int delayMs) throws InterruptedException {
        Select select = new Select(dropdown);
        select.selectByIndex(index);
        Thread.sleep(delayMs);
    }

    @Test
    public void columnas()throws InterruptedException{

        driver.get("https://test.herramientas.com/auth/login");

        logToFile("\n================== NUEVA PRUEBA: Nombres de columnas  ==================\n");
        logAction("Test NuevaRevisión: Cambio de estado de las caracteristicas de Revisión y cambio de INCOMPLETO A COMPLETO");
        login(driver, wait);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("logo-sidebar")));
        driver.findElement(By.xpath("//*[@id=\"logo-sidebar\"]/div/ul/li[2]/button/span[2]")).click();
        Thread.sleep(1000);
        driver.findElement(By.xpath("//*[@id=\"logo-sidebar\"]/div/ul/li[3]/button/span[2]")).click();
        Thread.sleep(1000);
        driver.findElement(By.xpath("//*[@id=\"logo-sidebar\"]/div/ul/li[3]/ul/li[2]")).click();
        Thread.sleep(1000);
        WebElement tabla = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("/html/body/app-root/app-layout-reportes/div/div/app-reporte-caducidad-page/main/app-table-server-side-pagination/div/table/thead")));
        List<WebElement> encabezados = tabla.findElements(By.tagName("th"));

        List<String> nombresColumnas = new ArrayList<>();
        for (WebElement encabezado : encabezados) {
            nombresColumnas.add(encabezado.getText().trim());
        }

        List<String> columnasEsperadas = Arrays.asList("Id Articulo", "Descripción", "Almacén", "Cantidad por caducar", "UM Conteo", "Fecha de conteo", "Fecha de caducidad");

        for (String columna : columnasEsperadas) {
            if (!nombresColumnas.contains(columna)) {
                logAction("Falta la columna esperada: " + columna);
                throw new AssertionError("No se encontró la columna: " + columna);
            } else {
                logAction("Columna encontrada: " + columna);
            }

        }

    }

    @Test
    public void botónExportar() throws InterruptedException {
        driver.get("https://test.herramienta.com/auth/login");

        logToFile("\n================== NUEVA PRUEBA: Botón buscar ==================\n");
        logAction("Test NuevaRevisión: Cambio de estado de las caracteristicas de Revisión y cambio de INCOMPLETO A COMPLETO");
        login(driver, wait);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("logo-sidebar")));
        driver.findElement(By.xpath("//*[@id=\"logo-sidebar\"]/div/ul/li[2]/button/span[2]")).click();
        Thread.sleep(1000);
        driver.findElement(By.xpath("//*[@id=\"logo-sidebar\"]/div/ul/li[3]/button/span[2]")).click();
        Thread.sleep(1000);
        driver.findElement(By.xpath("//*[@id=\"logo-sidebar\"]/div/ul/li[3]/ul/li[2]")).click();
        Thread.sleep(1000);
        try {
            WebElement botonExportar = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//button[normalize-space(text())='Exportar']")));
            logAction("El botón 'Exportar' está visible.");
            botonExportar.click();
            System.out.println("Texto del botón: " + botonExportar.getText());

        } catch (Exception e) {
            logAction("❌  No se encontró el botón 'Exportar'.");
        }
    }
}




