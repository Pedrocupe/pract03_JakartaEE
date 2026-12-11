package es.unican.ps.uchoteles.integracion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Map;

import javax.naming.Context;
import javax.naming.InitialContext;

import org.glassfish.embeddable.BootstrapProperties;
import org.glassfish.embeddable.CommandRunner;
import org.glassfish.embeddable.GlassFish;
import org.glassfish.embeddable.GlassFishProperties;
import org.glassfish.embeddable.GlassFishRuntime;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import es.unican.ps.uchoteles.dominio.Habitacion;
import es.unican.ps.uchoteles.dominio.TipoHabitacion;
import es.unican.ps.uchoteles.excepciones.FechasInvalidasException;
import es.unican.ps.uchoteles.negocio.IGestionReservasUsuario;

/**
 * Prueba de integracion de consultarDisponibilidad (casos I1-01 a I1-05 del plan de pruebas).
 * Despliega el EAR en un Glassfish embebido y usa los DAO reales con la base de datos de prueba.
 */
public class GestionReservasIT {

	private static final String URL_BD = "jdbc:mysql://localhost:3306/uchoteles_test?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
	private static final String USUARIO_BD = "uchoteles";
	private static final String PASSWORD_BD = "uchoteles";

	private static final String NOMBRE_JNDI = "java:global/UCHotelesEAR/es.unican.ps-UCHotelesBusiness-1.0-SNAPSHOT/"
			+ "GestionReservasBean!es.unican.ps.uchoteles.negocio.IGestionReservasUsuario";

	private static GlassFish glassfish;
	private static IGestionReservasUsuario sut;

	@BeforeAll
	public static void arrancaYDespliega() throws Exception {
		glassfish = GlassFishRuntime.bootstrap(new BootstrapProperties()).newGlassFish(new GlassFishProperties());
		glassfish.start();
		CommandRunner comandos = glassfish.getCommandRunner();

		// Otros puertos IIOP, para que no choque con el Glassfish normal si esta arrancado
		String iiop = "configs.config.server-config.iiop-service.iiop-listener.";
		comandos.run("set", iiop + "orb-listener-1.port=13700");
		comandos.run("set", iiop + "SSL.port=13820");
		comandos.run("set", iiop + "SSL_MUTUALAUTH.port=13920");

		// Fuente de datos jdbc/uchoteles apuntando a la base de datos de prueba
		comandos.run("create-jdbc-connection-pool",
				"--datasourceclassname=com.mysql.cj.jdbc.MysqlDataSource",
				"--restype=javax.sql.DataSource",
				"--property=serverName=localhost:portNumber=3306:databaseName=uchoteles_test:user=" + USUARIO_BD
						+ ":password=" + PASSWORD_BD + ":useSSL=false:allowPublicKeyRetrieval=true:serverTimezone=UTC",
				"UCHotelesTestPool");
		comandos.run("create-jdbc-resource", "--connectionpoolid=UCHotelesTestPool", "jdbc/uchoteles");

		File ear = new File("../UCHotelesEAR/target/UCHotelesEAR-1.0-SNAPSHOT.ear");
		glassfish.getDeployer().deploy(ear, "--name=UCHotelesEAR", "--force=true");

		cargaDatos();

		Context contexto = new InitialContext();
		sut = (IGestionReservasUsuario) contexto.lookup(NOMBRE_JNDI);
	}

	@AfterAll
	public static void paraYLimpia() throws Exception {
		glassfish.getDeployer().undeploy("UCHotelesEAR");
		glassfish.stop();
		glassfish.dispose();
	}

	/** Borra los datos que hubiera y carga los datos del Anexo del plan de pruebas. */
	private static void cargaDatos() throws Exception {
		try (Connection conexion = DriverManager.getConnection(URL_BD, USUARIO_BD, PASSWORD_BD);
				Statement sentencia = conexion.createStatement()) {

			sentencia.executeUpdate("SET FOREIGN_KEY_CHECKS = 0");
			sentencia.executeUpdate("TRUNCATE TABLE LINEAS");
			sentencia.executeUpdate("TRUNCATE TABLE RESERVAS");
			sentencia.executeUpdate("TRUNCATE TABLE HABITACIONES");
			sentencia.executeUpdate("TRUNCATE TABLE HOTELES");
			sentencia.executeUpdate("TRUNCATE TABLE CLIENTES");
			sentencia.executeUpdate("SET FOREIGN_KEY_CHECKS = 1");

			sentencia.executeUpdate("INSERT INTO HOTELES (ID, NOMBRE, DIREC, LOCALID, CATEG) VALUES "
					+ "(1, 'Hotel Sardinero', 'Paseo Maritimo 1', 'Santander', 'STARS_4'), "
					+ "(2, 'Hotel Centro', 'Calle Mayor 5', 'Madrid', 'STARS_3'), "
					+ "(3, 'Hotel Laredo Playa', 'Avenida del Mar 3', 'Laredo', 'STARS_3')");

			sentencia.executeUpdate("INSERT INTO HABITACIONES (ID, TIPO, PRECIO, DISPONIB, Hotel_FK) VALUES "
					+ "(1, 'INDIVIDUAL', 60, 5, 1), "
					+ "(2, 'DOBLE', 90, 10, 1), "
					+ "(3, 'SUITE', 200, 2, 1), "
					+ "(4, 'DOBLE', 80, 3, 2), "
					+ "(5, 'DOBLE', 70, 8, 3)");

			sentencia.executeUpdate("INSERT INTO CLIENTES (DNI, NOMBRE, APE1, APE2, EMAIL) VALUES "
					+ "('11111111H', 'Ana', 'Lopez', 'Perez', 'ana@correo.es'), "
					+ "('22222222J', 'Luis', 'Gomez', 'Ruiz', 'luis@correo.es'), "
					+ "('33333333P', 'Marta', 'Diaz', 'Sanz', 'marta@correo.es'), "
					+ "('44444444A', 'Pablo', 'Mora', 'Vega', 'pablo@correo.es')");

			sentencia.executeUpdate("INSERT INTO RESERVAS (ID, FENTRADA, FSALIDA, IMPORTE, Hotel_FK, Cliente_FK, "
					+ "NUMTARJ, CVC, MESCAD, ANHOCAD, TIPOTARJ) VALUES "
					+ "(1, '2027-03-20', '2027-03-22', 600, 1, '11111111H', '4111111111111111', '123', 12, 2030, 'VISA'), "
					+ "(2, '2027-03-10', '2027-03-14', 3040, 1, '22222222J', '4111111111111111', '123', 12, 2030, 'VISA'), "
					+ "(3, '2027-03-12', '2027-03-16', 1080, 1, '33333333P', '4111111111111111', '123', 12, 2030, 'VISA'), "
					+ "(4, '2027-03-05', '2027-03-08', 720, 2, '44444444A', '4111111111111111', '123', 12, 2030, 'VISA')");

			sentencia.executeUpdate("INSERT INTO LINEAS (ID, NUMHAB, Habitacion_FK, Reserva_FK) VALUES "
					+ "(1, 5, 1, 1), "
					+ "(2, 4, 2, 2), "
					+ "(3, 2, 3, 2), "
					+ "(4, 3, 2, 3), "
					+ "(5, 3, 4, 4)");
		}
	}

	/** Habitaciones libres de un tipo (0 si el tipo no aparece en el resultado). */
	private int libres(Map<Habitacion, Integer> disponibilidad, TipoHabitacion tipo) {
		for (Habitacion h : disponibilidad.keySet()) {
			if (h.getTipo() == tipo) {
				return disponibilidad.get(h);
			}
		}
		return 0;
	}

	/** I1-01: ninguna reserva se solapa. */
	@Test
	public void testSinSolapes() throws Exception {
		Map<Habitacion, Integer> disponibilidad = sut.consultarDisponibilidad(1L, LocalDate.of(2027, 3, 1),
				LocalDate.of(2027, 3, 4));

		assertEquals(3, disponibilidad.size());
		assertEquals(5, libres(disponibilidad, TipoHabitacion.INDIVIDUAL));
		assertEquals(10, libres(disponibilidad, TipoHabitacion.DOBLE));
		assertEquals(2, libres(disponibilidad, TipoHabitacion.SUITE));
	}

	/** I1-02: se solapan las reservas 2 y 3, y SUITE no aparece. */
	@Test
	public void testConSolapes() throws Exception {
		Map<Habitacion, Integer> disponibilidad = sut.consultarDisponibilidad(1L, LocalDate.of(2027, 3, 11),
				LocalDate.of(2027, 3, 13));

		assertEquals(2, disponibilidad.size());
		assertEquals(5, libres(disponibilidad, TipoHabitacion.INDIVIDUAL));
		assertEquals(3, libres(disponibilidad, TipoHabitacion.DOBLE));
		assertEquals(0, libres(disponibilidad, TipoHabitacion.SUITE));
	}

	/** I1-03: la entrada coincide con la salida de la reserva 2, que no se solapa. La reserva 3 si. */
	@Test
	public void testLimiteEntradaIgualSalida() throws Exception {
		Map<Habitacion, Integer> disponibilidad = sut.consultarDisponibilidad(1L, LocalDate.of(2027, 3, 14),
				LocalDate.of(2027, 3, 16));

		assertEquals(3, disponibilidad.size());
		assertEquals(5, libres(disponibilidad, TipoHabitacion.INDIVIDUAL));
		assertEquals(7, libres(disponibilidad, TipoHabitacion.DOBLE));
		assertEquals(2, libres(disponibilidad, TipoHabitacion.SUITE));
	}

	/** I1-04: el hotel Centro no tiene habitaciones libres. */
	@Test
	public void testSinDisponibilidad() throws Exception {
		Map<Habitacion, Integer> disponibilidad = sut.consultarDisponibilidad(2L, LocalDate.of(2027, 3, 6),
				LocalDate.of(2027, 3, 7));

		assertEquals(0, disponibilidad.size());
	}

	/** I1-05: la salida no es posterior a la entrada. */
	@Test
	public void testFechasNoValidas() {
		assertThrows(FechasInvalidasException.class, () -> sut.consultarDisponibilidad(1L,
				LocalDate.of(2027, 3, 5), LocalDate.of(2027, 3, 5)));
	}
}
