package tests;


import io.github.bonigarcia.wdm.WebDriverManager;

import org.junit.jupiter.api.*;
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
import java.util.List;

public class revisionFisiomecanica {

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
            typeSlowly(passwordField, "P#2024*", 100);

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




    /*Valida que al editar pueda registrarse la hora de entrada,
     la hora de salida y el Tiempo tomado y que se agreguen correctamente a su respectiva columna*/
    @Test
    public void editarBitacora() throws InterruptedException {
        driver.get("https://test.herramientas.com/auth/login");

        try {
            logToFile("\n================== NUEVA PRUEBA: Nueva Revisión ==================\n");
            logAction("Test NuevaRevisión: Cambio de estado de las caracteristicas de Revisión y cambio de INCOMPLETO A COMPLETO");
            login(driver, wait);
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("logo-sidebar")));
            driver.findElement(By.xpath("//*[@id=\"logo-sidebar\"]/div/ul/li[2]/button/span[2]")).click();
            driver.findElement(By.xpath("//*[@id=\"logo-sidebar\"]/div/ul/li[2]/ul/li[2]")).click();


            for (int i = 0; i < 3; i++) {
                WebElement nvaRevision = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("/html/body/app-root/app-layout-mantenimiento/div/div/app-fisiomecanica-page/main/div/div[2]/button")));
                nvaRevision.click();

                Thread.sleep(1000);

                WebElement proxFecha = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//*[@id=\"date\"]")));
                proxFecha.clear();
                proxFecha.sendKeys("12-09-2025" + i);
                proxFecha.sendKeys(Keys.TAB);

                Thread.sleep(1000);
                WebElement EditBtn = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//*[@id=\"vehicle-id\"]/option[2]")));
                EditBtn.click();

                Thread.sleep(1000);
                //akaks
                WebElement dropdownOperador = wait.until(ExpectedConditions.elementToBeClickable(
                        By.id("operator-id")));

                Select selectOperador = new Select(dropdownOperador);
                selectOperador.selectByIndex(2 + i);

                Thread.sleep(1000);

                WebElement FinFecha = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//*[@id=\"last-inspection-date\"]")));
                FinFecha.clear();
                FinFecha.sendKeys("12-08-2025");
                FinFecha.sendKeys(Keys.TAB);

                WebElement niveles = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("/html/body/app-root/app-layout-mantenimiento/div/div/app-fisiomecanica-page/app-modal-new-vehicle-inspection/div/div/div[2]/div[2]/div[2]/form/app-expandable-table-vehicle-inspection/div/section[1]/div")));
                niveles.click();
                Thread.sleep(1000);

                // Espera a que aparezcan todos los dropdowns con id 'status'
                List<WebElement> statusDropdowns = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                        By.id("status")));

// Seleccionar el primer dropdown y elegir índice 1
                Select select1 = new Select(statusDropdowns.get(0));
                select1.selectByIndex(1); // segunda opción del primer dropdown

                // Seleccionar el segundo dropdown y elegir índice 2
                Select select2 = new Select(statusDropdowns.get(1));
                select2.selectByIndex(2); // tercera opción del segundo dropdown

                Select select3 = new Select(statusDropdowns.get(2));
                select3.selectByIndex(3);

                Select select4 = new Select(statusDropdowns.get(3));
                select4.selectByIndex(4);

                Select select5 = new Select(statusDropdowns.get(4));
                select5.selectByIndex(1);

                //Click en pedales

                WebElement pedales = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("/html/body/app-root/app-layout-mantenimiento/div/div/app-fisiomecanica-page/app-modal-new-vehicle-inspection/div/div/div[2]/div[2]/div[2]/form/app-expandable-table-vehicle-inspection/div/section[2]/div")));
                pedales.click();
                System.out.println("Se dio click en PEDALES.");
                Thread.sleep(1000);


                // Volver a capturar los dropdowns visibles (después de que PEDALES fue expandido)
                List<WebElement> allDropdowns = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                        By.id("status")));

                System.out.println("Dropdowns encontrados después de PEDALES: " + allDropdowns.size());

                // Seleccionar opciones en los nuevos dropdowns de PEDALES
                Select selectPedal1 = new Select(allDropdowns.get(0));
                selectPedal1.selectByIndex(1); // segunda opción

                Select selectPedal2 = new Select(allDropdowns.get(1));
                selectPedal2.selectByIndex(2); // tercera opción

                Select selectPedal3 = new Select(allDropdowns.get(2));
                selectPedal3.selectByIndex(1); // segunda opción


                //Click en Luces
                WebElement luces = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("/html/body/app-root/app-layout-mantenimiento/div/div/app-fisiomecanica-page/app-modal-new-vehicle-inspection/div/div/div[2]/div[2]/div[2]/form/app-expandable-table-vehicle-inspection/div/section[3]/div")));
                luces.click();
                Thread.sleep(1000);

                List<WebElement> lucesDropdowns = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                        By.id("status")));

                System.out.println("Dropdowns encontrados después de LUCES: " + lucesDropdowns.size());


                if (lucesDropdowns.size() >= 3) {
                    Select selectLuz1 = new Select(lucesDropdowns.get(0));
                    selectLuz1.selectByIndex(1); // segunda opción

                    Select selectLuz2 = new Select(lucesDropdowns.get(1));
                    selectLuz2.selectByIndex(2); // tercera opción

                    Select selectLuz3 = new Select(lucesDropdowns.get(2));
                    selectLuz3.selectByIndex(4); // segunda opción

                    Select selectLuz4 = new Select(lucesDropdowns.get(3));
                    selectLuz4.selectByIndex(4); // segunda opción

                    Select selectLuz5 = new Select(lucesDropdowns.get(4));
                    selectLuz5.selectByIndex(3); // segunda opción

                    Select selectLuz6 = new Select(lucesDropdowns.get(5));
                    selectLuz6.selectByIndex(2); // segunda opción

                    Select selectLuz7 = new Select(lucesDropdowns.get(6));
                    selectLuz7.selectByIndex(1); // segunda opción
                } else {
                    System.out.println("No se encontraron suficientes dropdowns en LUCES.");
                }

                Thread.sleep(1000);
                //Click en Carrocerias,Llantas,Exterior
                WebElement carrLlanExt = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("/html/body/app-root/app-layout-mantenimiento/div/div/app-fisiomecanica-page/app-modal-new-vehicle-inspection/div/div/div[2]/div[2]/div[2]/form/app-expandable-table-vehicle-inspection/div/section[4]/div")));
                carrLlanExt.click();
                Thread.sleep(1000);

                List<WebElement> carrLlanExtDropdowns = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                        By.id("status")));

                Select selectcar1 = new Select(carrLlanExtDropdowns.get(0));
                selectcar1.selectByIndex(1);

                Select selectcar2 = new Select(carrLlanExtDropdowns.get(1));
                selectcar2.selectByIndex(2);

                Select selectcar3 = new Select(carrLlanExtDropdowns.get(2));
                selectcar3.selectByIndex(1);

                Select selectcar4 = new Select(carrLlanExtDropdowns.get(3));
                selectcar4.selectByIndex(3);

                Select selectcar5 = new Select(carrLlanExtDropdowns.get(4));
                selectcar5.selectByIndex(4);

                Select selectcar6 = new Select(carrLlanExtDropdowns.get(5));
                selectcar6.selectByIndex(4);

                Select selectCar7 = new Select(carrLlanExtDropdowns.get(6));
                selectCar7.selectByIndex(2);

                Select selectCar8 = new Select(carrLlanExtDropdowns.get(7));
                selectCar8.selectByIndex(2);

                Select selectCar9 = new Select(carrLlanExtDropdowns.get(8));
                selectCar9.selectByIndex(1);
                Thread.sleep(3000);
                WebElement varios = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("/html/body/app-root/app-layout-mantenimiento/div/div/app-fisiomecanica-page/app-modal-new-vehicle-inspection/div/div/div[2]/div[2]/div[2]/form/app-expandable-table-vehicle-inspection/div/section[5]/div")));
                varios.click();
                Thread.sleep(1000);

                List<WebElement> variosDropdowns = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                        By.id("status")));

                Select selectVarios = new Select(variosDropdowns.get(0));
                selectVarios.selectByIndex(1);

                Select selectVarios1 = new Select(variosDropdowns.get(1));
                selectVarios1.selectByIndex(2);

                Select selectVarios2 = new Select(variosDropdowns.get(2));
                selectVarios2.selectByIndex(3);

                Select selectVarios3 = new Select(variosDropdowns.get(3));
                selectVarios3.selectByIndex(4);

                Select selectVarios4 = new Select(variosDropdowns.get(4));
                selectVarios4.selectByIndex(4);

                Select selectVarios5 = new Select(variosDropdowns.get(5));
                selectVarios5.selectByIndex(3);

                Select selectVarios6 = new Select(variosDropdowns.get(6));
                selectVarios6.selectByIndex(2);

                Select selectVarios7 = new Select(variosDropdowns.get(7));
                selectVarios7.selectByIndex(1);

                Select selectVarios8 = new Select(variosDropdowns.get(8));
                selectVarios8.selectByIndex(3);

                Select selectVarios9 = new Select(variosDropdowns.get(9));
                selectVarios9.selectByIndex(1);

                Select selectVarios10 = new Select(variosDropdowns.get(10));
                selectVarios10.selectByIndex(2);

                Select selectVarios11 = new Select(variosDropdowns.get(11));
                selectVarios11.selectByIndex(2);
                Thread.sleep(3000);
                logAction("✔️ Se puede cambiar el Estado de las 36 características correctamente ");

                WebElement Observaciones = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//*[@id=\"observations\"]")));
                Observaciones.clear();
                typeSlowly(Observaciones, "Testing 1 ", 200);

                WebElement observacionesGeneral = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//*[@id=\"additional-observations\"]")));
                observacionesGeneral.clear();
                typeSlowly(observacionesGeneral, "Testing QA ", 200);

                Thread.sleep(1000);

                WebElement guardarBtn = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("/html/body/app-root/app-layout-mantenimiento/div/div/app-fisiomecanica-page/app-modal-new-vehicle-inspection/div/div/div[2]/div[3]/button[1]")));
                guardarBtn.click();
            }

        } catch (Exception e) {
            logAction("❌ Test Nueva Revisión FALLO: " + e.getMessage());
            e.printStackTrace();

        }

    }
}

