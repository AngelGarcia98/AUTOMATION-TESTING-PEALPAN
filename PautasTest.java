package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;




import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class PautasTest {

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



    public static void logAction(String message) {
        System.out.println(message);
    }

    public static void login(WebDriver driver, WebDriverWait wait) {
        try {
            WebElement emailField = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("/html/body/app-root/app-layout-auth/app-login-page/main/div/div/form/div[1]/input")));
            typeSlowly(emailField, "torre@tecno.com", 100);

            WebElement passwordField = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("/html/body/app-root/app-layout-auth/app-login-page/main/div/div/form/div[2]/input")));
            typeSlowly(passwordField, "Pa#2023*", 100);

            driver.findElement(By.xpath("//button[contains(text(),'Iniciar sesión') or @type='submit']")).click();

            wait.until(ExpectedConditions.urlContains("catalog/clients"));
            logAction("Inicio de sesión exitoso");
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt(); // Restaurar estado de interrupción
            logAction("Hilo interrumpido durante login: " + ie.getMessage());
        } catch (Exception e) {
            logAction("Error durante el login: " + e.getMessage());
        }
    }

    //Test crear nueva Pauta
    //Agregar la ubicación (SLP, Querétaro.Rioverde) a la pauta (además de fecha inicio, fecha fin y día de inicio).
    @Test
    public void crearVariasPautas() throws InterruptedException {
        driver.get("https://testa.herramientas.com/auth/login");
        login(driver, wait);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("logo-sidebar")));
        driver.findElement(By.xpath("//*[@id=\"logo-sidebar\"]/div/ul/li[1]/button/span[2]")).click();
        driver.findElement(By.xpath("//*[@id=\"logo-sidebar\"]/div/ul/li[1]/ul/li[1]")).click();

        for (int i = 0; i < 3; i++) {
            WebElement nuevaPautaBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-pautas-page/main/div/div/button")));
            nuevaPautaBtn.click();

            // Nombre
            WebElement NombrePauta = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-pautas-page/app-modal-new-pauta/div/form/div/div[2]/div[2]/div/form/div[1]/input")));
            try {
                typeSlowly(NombrePauta, "Tecnolika Pauta " + (i == 0 ? "" : i), 50);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }


            Select DiaInicioSemana = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-pautas-page/app-modal-new-pauta/div/form/div/div[2]/div[2]/div/form/div[4]/select"))));
            DiaInicioSemana.selectByIndex((i + 1) % 7);

            Select Ubicacion = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-pautas-page/app-modal-new-pauta/div/form/div/div[2]/div[2]/div/form/div[5]/select"))));
            Ubicacion.selectByIndex((i + 1) % 5);

            Select Mes = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-pautas-page/app-modal-new-pauta/div/form/div/div[2]/div[2]/div/form/div[6]/select"))));
            Mes.selectByIndex((8 + i) % 12);

            Select ano = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-pautas-page/app-modal-new-pauta/div/form/div/div[2]/div[2]/div/form/div[7]/select"))));
            ano.selectByIndex(i % 3);

            WebElement GuardarBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-pautas-page/app-modal-new-pauta/div/form/div/div[2]/div[3]/button[1]")));
            GuardarBtn.click();

            // Espera a que se cierre el modal o se recargue la lista
             // opcional: ajusta según el comportamiento real
        }
    }


    //Editar Pauta (no guarda si repite nombres de Pautas)
    @Test
    public void EditarPautas() throws InterruptedException {
        logAction("Inicio del caso de prueba: EditarPautas");

        driver.get("https://test.herramientas.com/auth/login");
        logAction("Se accede a la URL de login");

        login(driver, wait);
        logAction("Inicio de sesión exitoso");

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("logo-sidebar")));
        driver.findElement(By.xpath("//*[@id=\"logo-sidebar\"]/div/ul/li[1]/button/span[2]")).click();
        driver.findElement(By.xpath("//*[@id=\"logo-sidebar\"]/div/ul/li[1]/ul/li[1]")).click();
        logAction("Se navega al módulo de Pautas");

        for (int i = 0; i < 3; i++) {
            WebElement EditPautaBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//tr[4]/td[7]//button[@title='Editar']")));
            EditPautaBtn.click();
            logAction("Click en botón Editar Pauta");

            WebElement EditNombrePauta = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-pautas-page/app-modal-edit-pauta/div/form/div/div[2]/div[2]/div/form/div[1]/input")));
            EditNombrePauta.clear();
            String nombre = "Test Pauta Edit " + (i + 1);
            try {
                typeSlowly(EditNombrePauta, nombre, 50);
            } catch (InterruptedException e) {
                logAction("Error al escribir el nombre de la pauta: " + e.getMessage());
                throw new RuntimeException(e);
            }
            logAction("Nombre de pauta actualizado: " + nombre);

            Select MesEdit = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-pautas-page/app-modal-edit-pauta/div/form/div/div[2]/div[2]/div/form/div[4]/select"))));
            MesEdit.selectByIndex((10+ i));
            logAction("Mes seleccionado");

            Select Editano = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-pautas-page/app-modal-edit-pauta/div/form/div/div[2]/div[2]/div/form/div[5]/select"))));
            Editano.selectByIndex(2 + i);
            logAction("Año seleccionado");

            Select DiaInicioSemanaEdit = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-pautas-page/app-modal-edit-pauta/div/form/div/div[2]/div[2]/div/form/div[6]/select"))));
            DiaInicioSemanaEdit.selectByIndex(2);
            logAction("Día de inicio de semana seleccionado");

            Select UbicacionEdit = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-pautas-page/app-modal-edit-pauta/div/form/div/div[2]/div[2]/div/form/div[7]/select"))));
            UbicacionEdit.selectByIndex(3 + i);
            logAction("Ubicación seleccionada");

            WebElement GuardarBtnEdit = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-pautas-page/app-modal-edit-pauta/div/form/div/div[2]/div[3]/button[1]")));
            GuardarBtnEdit.click();
            logAction("Se hizo clic en el botón Guardar para la pauta editada");

            Thread.sleep(1000);
        }

        logAction("Fin del caso de prueba: EditarPautas");
    }


    @Test
    public void AsignarRuta(){
        //Login
        driver.get("https://test.herramientas.com/auth/login");
        login(driver, wait);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("logo-sidebar")));
        driver.findElement(By.xpath("//*[@id=\"logo-sidebar\"]/div/ul/li[1]/button/span[2]")).click();
        driver.findElement(By.xpath("//*[@id=\"logo-sidebar\"]/div/ul/li[1]/ul/li[1]")).click();

        //Click rutas en lista
        WebElement RutaBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[@id=\"cdk-drop-list-1\"]/tr[4]/td[6]/button")));
        RutaBtn.click();

        //Click Asignar Rutas
        WebElement AsignarRutasBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-rutas-page/main/div[1]/div/button")));
        AsignarRutasBtn.click();

        //Escribe en el placeholder para buscar ruta
        WebElement NombreRuta = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-rutas-page/app-modal-new-ruta/div/div/div[2]/div[2]/div/div[2]/input")));
        try {
            typeSlowly(NombreRuta, "AGUASCALIENTES ", 50);

        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        WebElement SelectBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-rutas-page/app-modal-new-ruta/div/div/div[2]/div[2]/div/div[3]/ul/li[1]/div")));
        SelectBtn.click();

        //Click en el boton para Asignar Rutas

        WebElement AsignarBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("/html/body/app-root/app-layout-entrega-cliente/div/div/app-rutas-page/app-modal-new-ruta/div/div/div[2]/div[3]/button[1]")));
        AsignarBtn.click();



    }


}



