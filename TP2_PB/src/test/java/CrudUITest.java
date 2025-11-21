import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CrudUITest {

    private static WebDriver driver;

    @BeforeAll
    static void setupClass() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
    }

    @AfterAll
    static void teardown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @Order(1)
    void testCriarItem() {

        driver.get("http://localhost:7000/create.html");

        WebElement nomeInput = driver.findElement(By.id("nome"));
        String nome = "ItemTest_" + System.currentTimeMillis();
        nomeInput.sendKeys(nome);

        driver.findElement(By.tagName("button")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.urlContains("index.html"));

        Assertions.assertTrue(driver.getCurrentUrl().contains("index.html"),
                "Deveria ter sido redirecionado para index.html");

        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//*[contains(text(), '" + nome + "')]")
        ));

        Assertions.assertNotNull(
                driver.findElement(By.xpath("//*[contains(text(), '" + nome + "')]")),
                "O item deveria aparecer na tabela"
        );
    }

    @Test
    @Order(2)
    void testListarItens() {
        driver.get("http://localhost:7000/index.html");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("table")));

        Assertions.assertTrue(
                driver.findElements(By.cssSelector("table tbody tr")).size() > 0,
                "A lista deveria ter ao menos um item"
        );
    }

    @Test
    @Order(3)
    void testEditarItem() {

        driver.get("http://localhost:7000/index.html");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

        WebElement editarBotao = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.xpath("//a[contains(text(), 'Editar')]"))
        );
        editarBotao.click();

        wait.until(ExpectedConditions.urlContains("edit.html"));

        WebElement input = driver.findElement(By.id("nome"));
        input.clear();
        String novoNome = "ItemEditado_" + System.currentTimeMillis();
        input.sendKeys(novoNome);

        driver.findElement(By.tagName("button")).click();

        wait.until(ExpectedConditions.urlContains("index.html"));

        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//*[contains(text(), '" + novoNome + "')]")
        ));
    }

    @Test
    @Order(4)
    void testVisualizarItem() {

        driver.get("http://localhost:7000/index.html");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

        WebElement verBotao = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.xpath("//a[contains(text(), 'Ver')]"))
        );

        verBotao.click();

        wait.until(ExpectedConditions.urlContains("view.html"));

        WebElement nomeSpan = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.id("nome"))
        );

        Assertions.assertFalse(nomeSpan.getText().isEmpty());
    }

    @Test
    @Order(5)
    void testExcluirItem() {

        driver.get("http://localhost:7000/index.html");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

        WebElement linha = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.cssSelector("table tbody tr"))
        );

        String textoLinha = linha.getText();

        WebElement botaoExcluir = linha.findElement(By.xpath(".//button[contains(., 'Excluir')]"));

        botaoExcluir.click();

        wait.until(ExpectedConditions.stalenessOf(linha));

        boolean linhaAindaExiste = !driver.findElements(
                By.xpath("//table/tbody/tr[normalize-space(.)='" + textoLinha + "']")
        ).isEmpty();

        Assertions.assertFalse(linhaAindaExiste, "A linha deveria ter sido removida: " + textoLinha);
    }

    @Test
    @Order(6)
    void testCriarItemNomeVazio() {
        driver.get("http://localhost:7000/create.html");

        WebElement nomeInput = driver.findElement(By.id("nome"));
        nomeInput.sendKeys("");

        driver.findElement(By.tagName("button")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());

        Assertions.assertTrue(alert.getText().toLowerCase().contains("nome"));
        alert.accept();
    }

    @Test
    @Order(7)
    void testCriarJsonInvalido() {
        driver.get("http://localhost:7000/create.html");

        JavascriptExecutor js = (JavascriptExecutor) driver;

        Object status = js.executeAsyncScript(
                "let done = arguments[0];" +
                        "fetch('/items', {" +
                        "method: 'POST'," +
                        "headers: { 'Content-Type': 'application/json'}," +
                        "body: 'INVALID_JSON'" +
                        "}).then(r => done(r.status));"
        );

        int codigo = ((Long) status).intValue();

        Assertions.assertTrue(codigo >= 400,
                "O backend deveria retornar erro (400 ou 500)");
    }

    @Test
    @Order(8)
    void testEditarItemInexistente() {
        driver.get("http://localhost:7000/edit.html?id=9999");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());

        Assertions.assertTrue(
                alert.getText().toLowerCase().contains("erro")
        );

        alert.accept();
    }

    @Test
    @Order(9)
    void testVisualizarItemInexistente() {
        driver.get("http://localhost:7000/view.html?id=9999");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());

        Assertions.assertTrue(alert.getText().contains("Erro"));
        alert.accept();
    }

    @Test
    @Order(10)
    void testExcluirItemInexistente() {
        JavascriptExecutor js = (JavascriptExecutor) driver;

        Object status = js.executeAsyncScript(
                "let done = arguments[0];" +
                        "fetch('/items/99999', { method: 'DELETE' })" +
                        "  .then(r => done(r.status));"
        );

        Assertions.assertNotNull(status);
        Assertions.assertEquals(404, ((Long) status).intValue());
    }

    @Test
    @Order(11)
    void testListarSemItens() {
        driver.get("http://localhost:7000/index.html");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("table")));

        int linhas = driver.findElements(By.cssSelector("table tbody tr")).size();

        Assertions.assertEquals(0, linhas,
                "A tabela deveria estar vazia quando não há itens");
    }
}
