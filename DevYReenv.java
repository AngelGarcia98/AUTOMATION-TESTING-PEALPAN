package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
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
import java.util.List;

public class DevYReenv {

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
        String logFile = "DevYReenv_test_log.txt";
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
    public void NuevoReenvio() throws InterruptedException{

        driver.get("https://test.herramienta.com/auth/login");

        logToFile("\n================== NUEVA PRUEBA: Nuevo Reenvio con fecha posterior al reenvio ==================\n");
        logAction("Al crear un nuevo reenvio con fecha nota posterior al reenvio, no debe poder guardarse");
        login(driver, wait);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("logo-sidebar")));
        driver.findElement(By.xpath("//*[@id=\"logo-sidebar\"]/div/ul/li[1]/button/span[2]")).click();
        Thread.sleep(1000);
        driver.findElement(By.xpath("//*[@id=\"logo-sidebar\"]/div/ul/li[1]/ul/li[3]")).click();
        Thread.sleep(10000);

        driver.findElement(By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-devoluciones-reenvios-page/main/div[1]/div[2]/div[2]/button")).click();
        Thread.sleep(3000);

        WebElement facturaField = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-devoluciones-reenvios-page/app-generic-modal-form/div/form/div/div[2]/div[1]/div[2]/div/input")));
        facturaField.clear();
        typeSlowly(facturaField,"1051197",200);
        logAction("Factura: 1051198 ");

        Thread.sleep(4000);

        WebElement buscarBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-devoluciones-reenvios-page/app-generic-modal-form/div/form/div/div[2]/div[1]/div[2]/div/button")));
        buscarBtn.click();
        Thread.sleep(6000);

        List<WebElement> statusDropdowns = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-devoluciones-reenvios-page/app-generic-modal-form/div/form/div/div[2]/div[1]/div[7]/select")));
        Select select1 = new Select(statusDropdowns.get(0));
        select1.selectByIndex(2);
        logAction("Ruta: Matehuala ");

        Select pSolicita = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-devoluciones-reenvios-page/app-generic-modal-form/div/form/div/div[2]/div[1]/div[8]/select"))));
        pSolicita.selectByIndex(1);
        logAction("Persona que lo solicita: Dulce Loredo Carrera ");


        Select pResp = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-devoluciones-reenvios-page/app-generic-modal-form/div/form/div/div[2]/div[1]/div[9]/select"))));
        pResp.selectByIndex(1);
        logAction("Persona Encargada: Manuel Estrada Lluviano ");


        Select motivo = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-devoluciones-reenvios-page/app-generic-modal-form/div/form/div/div[2]/div[1]/div[10]/select"))));
        motivo.selectByIndex(1);
        logAction("Motivo: Reefacturación por datos ");

        WebElement folioNota = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-devoluciones-reenvios-page/app-generic-modal-form/div/form/div/div[2]/div[1]/div[11]/div/input")));
        folioNota.clear();
        typeSlowly(folioNota,"501",200);
        logAction("Folio de la Nota: 501 ");

        WebElement FechaNota = (WebElement)this.wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-devoluciones-reenvios-page/app-generic-modal-form/div/form/div/div[2]/div[1]/div[13]/input")));
        FechaNota.clear();
        FechaNota.sendKeys(new CharSequence[]{"31-07-2025"});
        logAction("Fecha nota: 31-07-202 ");

        WebElement FechaReenvio = (WebElement)this.wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-devoluciones-reenvios-page/app-generic-modal-form/div/form/div/div[2]/div[1]/div[14]/input")));
        FechaReenvio.clear();
        FechaReenvio.sendKeys(new CharSequence[]{"24-07-2025"});
        logAction("Fecha reenvio: 24-07-2025 ");

       WebElement guardarBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-devoluciones-reenvios-page/app-generic-modal-form/div/form/div/div[2]/div[2]/button[2]")));
        guardarBtn.click();

        logAction(" Se guardó exitosamente ");

    }

    @Test
    public void NuevoReenvio2() throws InterruptedException{

        driver.get("https://test-logistica.herramientaspealpan.com/auth/login");

        logToFile("\n================== NUEVA PRUEBA: Nuevo Reenvio con fecha  ==================\n");
        logAction("Test NuevaReenvio: Crea un nuevo reenvio");
        login(driver, wait);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("logo-sidebar")));
        driver.findElement(By.xpath("//*[@id=\"logo-sidebar\"]/div/ul/li[1]/button/span[2]")).click();
        Thread.sleep(1000);
        driver.findElement(By.xpath("//*[@id=\"logo-sidebar\"]/div/ul/li[1]/ul/li[3]")).click();
        Thread.sleep(10000);


        driver.findElement(By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-devoluciones-reenvios-page/main/div[1]/div[2]/div[1]/button")).click();
        Thread.sleep(3000);

        WebElement facturaField = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-devoluciones-reenvios-page/app-generic-modal-form/div/form/div/div[2]/div[1]/div[2]/div/input")));
        facturaField.clear();
        typeSlowly(facturaField,"1051197",200);
        logAction("Factura: 1051197 ");

        Thread.sleep(4000);

        WebElement buscarBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-devoluciones-reenvios-page/app-generic-modal-form/div/form/div/div[2]/div[1]/div[2]/div/button")));
        buscarBtn.click();
        Thread.sleep(6000);

        List<WebElement> statusDropdowns = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                By.xpath("//*[@id=\"ad27f1138a57-1\"]/span")));
        Select select1 = new Select(statusDropdowns.get(0));
        select1.selectByIndex(2);
        logAction("Ruta: Matehuala ");

        Select pSolicita = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-devoluciones-reenvios-page/app-generic-modal-form/div/form/div/div[2]/div[1]/div[8]/select"))));
        pSolicita.selectByIndex(1);
        logAction("Persona que lo solicita: Dulce Loredo Carrera ");

        Select pResp = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-devoluciones-reenvios-page/app-generic-modal-form/div/form/div/div[2]/div[1]/div[9]/select"))));
        pResp.selectByIndex(1);
        logAction("Persona Encargada: Manuel Estrada Lluviano ");

        Select motivo = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-devoluciones-reenvios-page/app-generic-modal-form/div/form/div/div[2]/div[1]/div[10]/select"))));
        motivo.selectByIndex(1);
        logAction("Motivo: Reefacturación por datos ");

        WebElement folioNota = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-devoluciones-reenvios-page/app-generic-modal-form/div/form/div/div[2]/div[1]/div[11]/div/input")));
        folioNota.clear();
        typeSlowly(folioNota,"502",200);
        logAction("Folio de la nota: 502 ");

        WebElement Fechanota = (WebElement)this.wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-devoluciones-reenvios-page/app-generic-modal-form/div/form/div/div[2]/div[1]/div[13]/input")));
        Fechanota.clear();
        Fechanota.sendKeys(new CharSequence[]{"24-07-2025"});
        logAction("Fecha nota: 24-07-2025 ");

        WebElement FechaReenvio = (WebElement)this.wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-devoluciones-reenvios-page/app-generic-modal-form/div/form/div/div[2]/div[1]/div[14]/input")));
        FechaReenvio.clear();
        FechaReenvio.sendKeys(new CharSequence[]{"24-07-2025"});
        logAction("Fecha reenvío: 31-07-2025 ");

         WebElement guardarBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-devoluciones-reenvios-page/app-generic-modal-form/div/form/div/div[2]/div[2]/button[2]")));
        guardarBtn.click();

    }


}
