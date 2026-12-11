package es.unican.ps.uchoteles.daos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;

import es.unican.ps.uchoteles.dominio.Categoria;
import es.unican.ps.uchoteles.dominio.DatosCliente;
import es.unican.ps.uchoteles.dominio.DatosPago;
import es.unican.ps.uchoteles.dominio.Habitacion;
import es.unican.ps.uchoteles.dominio.Hotel;
import es.unican.ps.uchoteles.dominio.Reserva;
import es.unican.ps.uchoteles.dominio.ReservaTipoHabitacion;
import es.unican.ps.uchoteles.dominio.TipoHabitacion;
import es.unican.ps.uchoteles.dominio.TipoTarjeta;
import es.unican.ps.uchoteles.excepciones.ErrorAccesoDatosException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import jakarta.persistence.PersistenceException;

/**
 * Prueba unitaria de DAOReservaBean.buscarPorHotel (casos D1-01 a D1-04 del plan de pruebas).
 * Se ejecuta en Java SE contra una base de datos MySQL de prueba (uchoteles_test) que se
 * rellena con los datos del Anexo del plan de pruebas.
 */
public class DAOReservaBeanTest {

	private static EntityManagerFactory emf;

	private EntityManager em;
	private DAOReservaBean sut;

	/** Crea las tablas (vacias) y carga los datos del Anexo: 3 hoteles y 4 reservas, en ese orden. */
	@BeforeAll
	public static void cargaDatos() {
		emf = Persistence.createEntityManagerFactory("uchotelesTestPU");
		EntityManager carga = emf.createEntityManager();
		EntityTransaction tx = carga.getTransaction();
		tx.begin();

		// Hotel 1: Hotel Sardinero
		Hotel sardinero = new Hotel(null, "Hotel Sardinero", "Paseo Marítimo 1", "Santander", Categoria.STARS_4,
				new ArrayList<Habitacion>());
		Habitacion individual = new Habitacion(null, TipoHabitacion.INDIVIDUAL, 60, 5);
		Habitacion doble = new Habitacion(null, TipoHabitacion.DOBLE, 90, 10);
		Habitacion suite = new Habitacion(null, TipoHabitacion.SUITE, 200, 2);
		sardinero.getHabitaciones().add(individual);
		sardinero.getHabitaciones().add(doble);
		sardinero.getHabitaciones().add(suite);
		carga.persist(sardinero);
		carga.flush();

		// Hotel 2: Hotel Centro
		Hotel centro = new Hotel(null, "Hotel Centro", "Calle Mayor 5", "Madrid", Categoria.STARS_3,
				new ArrayList<Habitacion>());
		Habitacion dobleCentro = new Habitacion(null, TipoHabitacion.DOBLE, 80, 3);
		centro.getHabitaciones().add(dobleCentro);
		carga.persist(centro);
		carga.flush();

		// Hotel 3: Hotel Laredo Playa (sin reservas)
		Hotel laredo = new Hotel(null, "Hotel Laredo Playa", "Avenida del Mar 3", "Laredo", Categoria.STARS_3,
				new ArrayList<Habitacion>());
		Habitacion dobleLaredo = new Habitacion(null, TipoHabitacion.DOBLE, 70, 8);
		laredo.getHabitaciones().add(dobleLaredo);
		carga.persist(laredo);
		carga.flush();

		// Clientes
		DatosCliente cliente1 = new DatosCliente("11111111H", "Ana", "Lopez", "Perez", "ana@correo.es");
		DatosCliente cliente2 = new DatosCliente("22222222J", "Luis", "Gomez", "Ruiz", "luis@correo.es");
		DatosCliente cliente3 = new DatosCliente("33333333P", "Marta", "Diaz", "Sanz", "marta@correo.es");
		DatosCliente cliente4 = new DatosCliente("44444444A", "Pablo", "Mora", "Vega", "pablo@correo.es");
		carga.persist(cliente1);
		carga.persist(cliente2);
		carga.persist(cliente3);
		carga.persist(cliente4);

		// Reserva 1: Sardinero, 2027-03-20 a 2027-03-22, INDIVIDUAL x 5
		Reserva reserva1 = nuevaReserva(sardinero, cliente1, LocalDate.of(2027, 3, 20), LocalDate.of(2027, 3, 22), 600);
		reserva1.getLineas().add(new ReservaTipoHabitacion(5, individual));
		carga.persist(reserva1);
		carga.flush();

		// Reserva 2: Sardinero, 2027-03-10 a 2027-03-14, DOBLE x 4 y SUITE x 2
		Reserva reserva2 = nuevaReserva(sardinero, cliente2, LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 14), 3040);
		reserva2.getLineas().add(new ReservaTipoHabitacion(4, doble));
		reserva2.getLineas().add(new ReservaTipoHabitacion(2, suite));
		carga.persist(reserva2);
		carga.flush();

		// Reserva 3: Sardinero, 2027-03-12 a 2027-03-16, DOBLE x 3
		Reserva reserva3 = nuevaReserva(sardinero, cliente3, LocalDate.of(2027, 3, 12), LocalDate.of(2027, 3, 16), 1080);
		reserva3.getLineas().add(new ReservaTipoHabitacion(3, doble));
		carga.persist(reserva3);
		carga.flush();

		// Reserva 4: Centro, 2027-03-05 a 2027-03-08, DOBLE x 3
		Reserva reserva4 = nuevaReserva(centro, cliente4, LocalDate.of(2027, 3, 5), LocalDate.of(2027, 3, 8), 720);
		reserva4.getLineas().add(new ReservaTipoHabitacion(3, dobleCentro));
		carga.persist(reserva4);
		carga.flush();

		tx.commit();
		carga.close();
	}

	private static Reserva nuevaReserva(Hotel hotel, DatosCliente cliente, LocalDate entrada, LocalDate salida,
			double importe) {
		DatosPago pago = new DatosPago("4111111111111111", "123", 12, 2030, TipoTarjeta.VISA);
		return new Reserva(null, entrada, salida, importe, hotel, new ArrayList<ReservaTipoHabitacion>(), cliente, pago);
	}

	@AfterAll
	public static void cierra() {
		emf.close();
	}

	@BeforeEach
	public void inicializa() {
		em = emf.createEntityManager();
		sut = new DAOReservaBean();
		sut.setEntityManager(em);
	}

	@AfterEach
	public void termina() {
		em.close();
	}

	/** D1-01: hotel Sardinero. Devuelve [reserva 2, reserva 3, reserva 1], ordenadas por fechaEntrada. */
	@Test
	public void testBuscarPorHotelSardinero() throws ErrorAccesoDatosException {
		Hotel hotel = em.find(Hotel.class, 1L);
		assertNotNull(hotel);

		List<Reserva> reservas = sut.buscarPorHotel(hotel);

		assertEquals(3, reservas.size());
		assertEquals(2L, reservas.get(0).getId().longValue());
		assertEquals(3L, reservas.get(1).getId().longValue());
		assertEquals(1L, reservas.get(2).getId().longValue());
	}

	/** D1-02: hotel Centro. Devuelve solo la reserva 4, sin reservas de otros hoteles. */
	@Test
	public void testBuscarPorHotelCentro() throws ErrorAccesoDatosException {
		Hotel hotel = em.find(Hotel.class, 2L);
		assertNotNull(hotel);

		List<Reserva> reservas = sut.buscarPorHotel(hotel);

		assertEquals(1, reservas.size());
		assertEquals(4L, reservas.get(0).getId().longValue());
	}

	/** D1-03: hotel Laredo Playa, sin reservas. Devuelve una lista vacia, no null. */
	@Test
	public void testBuscarPorHotelSinReservas() throws ErrorAccesoDatosException {
		Hotel hotel = em.find(Hotel.class, 3L);
		assertNotNull(hotel);

		List<Reserva> reservas = sut.buscarPorHotel(hotel);

		assertNotNull(reservas);
		assertEquals(0, reservas.size());
	}

	/** D1-04: la base de datos no esta accesible. Se simula con un EntityManager que lanza PersistenceException. */
	@Test
	public void testBuscarPorHotelBaseDeDatosNoAccesible() {
		Hotel hotel = em.find(Hotel.class, 1L);
		EntityManager emFalso = mock(EntityManager.class);
		when(emFalso.createQuery(ArgumentMatchers.anyString())).thenThrow(new PersistenceException());
		sut.setEntityManager(emFalso);

		assertThrows(ErrorAccesoDatosException.class, () -> sut.buscarPorHotel(hotel));
	}
}
