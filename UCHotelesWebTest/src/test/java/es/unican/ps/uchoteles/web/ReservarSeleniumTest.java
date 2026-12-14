package es.unican.ps.uchoteles.web;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Pruebas de aceptacion automatizadas con Selenium (casos A1-01 y A1-07 del plan de pruebas).
 * Necesitan la aplicacion desplegada en Glassfish y los datos del Anexo cargados
 * (sql/datos-anexo.sql). Hay que volver a cargar los datos antes de repetir A1-01.
 */
public class ReservarSeleniumTest {

	private static final String URL = "http://localhost:8080/uchoteles/buscar.xhtml";

	private WebDriver driver;

	@BeforeEach
	public void setUp() {
		driver = new ChromeDriver();
	}

	@AfterEach
	public void tearDown() {
		driver.quit();
	}

	/** Espera (hasta 10 segundos) a que aparezca el elemento, porque la pagina nueva tarda en cargar. */
	private WebElement esperar(String id) {
		WebDriverWait espera = new WebDriverWait(driver, Duration.ofSeconds(10));
		return espera.until(ExpectedConditions.visibilityOfElementLocated(By.id(id)));
	}

	/** A1-01: reserva buscando por nombre. */
	@Test
	public void testReservaBuscandoPorNombre() {
		driver.get(URL);
		driver.findElement(By.id("formBusqueda:nombre")).sendKeys("Hotel Sardinero");
		driver.findElement(By.id("formBusqueda:botonNombre")).click();

		esperar("formHoteles:entrada").sendKeys("2027-03-01");
		driver.findElement(By.id("formHoteles:salida")).sendKeys("2027-03-04");
		driver.findElement(By.id("formHoteles:tabla:0:consultar")).click();

		String tabla = esperar("formDisponibilidad:tabla").getText();
		assertTrue(tabla.contains("INDIVIDUAL"));
		assertTrue(tabla.contains("DOBLE"));
		assertTrue(tabla.contains("SUITE"));

		driver.findElement(By.id("formDisponibilidad:tabla:0:num")).sendKeys("2");
		driver.findElement(By.id("formDisponibilidad:tabla:1:num")).sendKeys("1");
		driver.findElement(By.id("formDisponibilidad:reservar")).click();

		assertTrue(esperar("importe").getText().contains("630"));

		esperar("formCliente:nombre").sendKeys("Pedro");
		driver.findElement(By.id("formCliente:apellido1")).sendKeys("Cuesta");
		driver.findElement(By.id("formCliente:apellido2")).sendKeys("Pedrosa");
		driver.findElement(By.id("formCliente:dni")).sendKeys("55555555K");
		driver.findElement(By.id("formCliente:email")).sendKeys("pedro@correo.es");
		driver.findElement(By.id("formCliente:numTarjeta")).sendKeys("4111111111111111");
		driver.findElement(By.id("formCliente:cvc")).sendKeys("123");
		driver.findElement(By.id("formCliente:mes")).sendKeys("12");
		driver.findElement(By.id("formCliente:anho")).sendKeys("2030");
		driver.findElement(By.id("formCliente:enviar")).click();

		String idReserva = esperar("idReserva").getText();
		assertFalse(idReserva.isEmpty());
	}

	/** A1-07: fechas no validas (entrada igual que salida). */
	@Test
	public void testFechasNoValidas() {
		driver.get(URL);
		driver.findElement(By.id("formBusqueda:nombre")).sendKeys("Hotel Sardinero");
		driver.findElement(By.id("formBusqueda:botonNombre")).click();

		esperar("formHoteles:entrada").sendKeys("2027-03-05");
		driver.findElement(By.id("formHoteles:salida")).sendKeys("2027-03-05");
		driver.findElement(By.id("formHoteles:tabla:0:consultar")).click();

		assertTrue(esperar("mensajes").getText().contains("Fechas no válidas"));
	}
}
