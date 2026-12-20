package es.unican.ps.uchoteles.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.unican.ps.uchoteles.daos.DAOCliente;
import es.unican.ps.uchoteles.daos.DAOHotel;
import es.unican.ps.uchoteles.daos.DAOReserva;
import es.unican.ps.uchoteles.dominio.Categoria;
import es.unican.ps.uchoteles.dominio.Habitacion;
import es.unican.ps.uchoteles.dominio.Hotel;
import es.unican.ps.uchoteles.dominio.Reserva;
import es.unican.ps.uchoteles.dominio.ReservaTipoHabitacion;
import es.unican.ps.uchoteles.dominio.TipoHabitacion;
import es.unican.ps.uchoteles.excepciones.ErrorAccesoDatosException;
import es.unican.ps.uchoteles.excepciones.FechasInvalidasException;

/**
 * Pruebas unitarias de GestionReservasBean.consultarDisponibilidad (plan de pruebas, apartado 3.2,
 * casos U1-01 a U1-11). Los DAO se simulan con Mockito; los datos son los del Anexo del plan.
 */
public class GestionReservasBeanTest {

	private DAOHotel mockDaoHotel;
	private DAOReserva mockDaoReserva;
	private DAOCliente mockDaoCliente;
	private GestionReservasBean sut;

	// Datos del Anexo
	private Habitacion individual, doble, suite, dobleCentro, dobleLaredo;
	private Hotel sardinero, centro, laredo;
	private Reserva reserva1, reserva2, reserva3, reserva4;

	@BeforeEach
	public void inicializa() throws ErrorAccesoDatosException {
		mockDaoHotel = mock(DAOHotel.class);
		mockDaoReserva = mock(DAOReserva.class);
		mockDaoCliente = mock(DAOCliente.class);
		sut = new GestionReservasBean();
		sut.setDaoHotel(mockDaoHotel);
		sut.setDaoReserva(mockDaoReserva);
		sut.setDaoCliente(mockDaoCliente);

		individual = new Habitacion(1L, TipoHabitacion.INDIVIDUAL, 60, 5);
		doble = new Habitacion(2L, TipoHabitacion.DOBLE, 90, 10);
		suite = new Habitacion(3L, TipoHabitacion.SUITE, 200, 2);
		dobleCentro = new Habitacion(4L, TipoHabitacion.DOBLE, 80, 3);
		dobleLaredo = new Habitacion(5L, TipoHabitacion.DOBLE, 70, 8);
		sardinero = new Hotel(1L, "Hotel Sardinero", "Paseo Marítimo 1", "Santander", Categoria.STARS_4,
				lista(individual, doble, suite));
		centro = new Hotel(2L, "Hotel Centro", "Calle Mayor 5", "Madrid", Categoria.STARS_3,
				lista(dobleCentro));
		laredo = new Hotel(3L, "Hotel Laredo Playa", "Avenida del Mar 3", "Laredo", Categoria.STARS_3,
				lista(dobleLaredo));

		reserva1 = reserva(1L, sardinero, "2027-03-20", "2027-03-22", linea(5, individual));
		reserva2 = reserva(2L, sardinero, "2027-03-10", "2027-03-14", linea(4, doble), linea(2, suite));
		reserva3 = reserva(3L, sardinero, "2027-03-12", "2027-03-16", linea(3, doble));
		reserva4 = reserva(4L, centro, "2027-03-05", "2027-03-08", linea(3, dobleCentro));

		when(mockDaoHotel.buscarPorId(1L)).thenReturn(sardinero);
		when(mockDaoHotel.buscarPorId(2L)).thenReturn(centro);
		when(mockDaoHotel.buscarPorId(3L)).thenReturn(laredo);
		// buscarPorHotel devuelve las reservas ordenadas por fecha de entrada
		when(mockDaoReserva.buscarPorHotel(sardinero)).thenReturn(listaReservas(reserva2, reserva3, reserva1));
		when(mockDaoReserva.buscarPorHotel(centro)).thenReturn(listaReservas(reserva4));
		when(mockDaoReserva.buscarPorHotel(laredo)).thenReturn(new ArrayList<>());
	}

	private static ReservaTipoHabitacion linea(int numHabitaciones, Habitacion habitacion) {
		return new ReservaTipoHabitacion(numHabitaciones, habitacion);
	}

	private static List<Habitacion> lista(Habitacion... habitaciones) {
		List<Habitacion> resultado = new ArrayList<>();
		for (Habitacion h : habitaciones) {
			resultado.add(h);
		}
		return resultado;
	}

	private static List<Reserva> listaReservas(Reserva... reservas) {
		List<Reserva> resultado = new ArrayList<>();
		for (Reserva r : reservas) {
			resultado.add(r);
		}
		return resultado;
	}

	private static Reserva reserva(Long id, Hotel hotel, String entrada, String salida,
			ReservaTipoHabitacion... lineas) {
		List<ReservaTipoHabitacion> listaLineas = new ArrayList<>();
		for (ReservaTipoHabitacion l : lineas) {
			listaLineas.add(l);
		}
		return new Reserva(id, LocalDate.parse(entrada), LocalDate.parse(salida), 0, hotel, listaLineas, null,
				null);
	}

	@Test
	public void testU101SinSolapamiento() throws Exception {
		Map<Habitacion, Integer> esperado = new HashMap<>();
		esperado.put(individual, 5);
		esperado.put(doble, 10);
		esperado.put(suite, 2);
		assertEquals(esperado,
				sut.consultarDisponibilidad(1L, LocalDate.parse("2027-03-01"), LocalDate.parse("2027-03-04")));
	}

	@Test
	public void testU102ReservasSolapadas() throws Exception {
		// Se solapan las reservas 2 y 3; SUITE queda con 0 libres y no aparece
		Map<Habitacion, Integer> esperado = new HashMap<>();
		esperado.put(individual, 5);
		esperado.put(doble, 3);
		assertEquals(esperado,
				sut.consultarDisponibilidad(1L, LocalDate.parse("2027-03-11"), LocalDate.parse("2027-03-13")));
	}

	@Test
	public void testU103LimiteSalidaIgualEntradaDeReserva() throws Exception {
		Map<Habitacion, Integer> esperado = new HashMap<>();
		esperado.put(individual, 5);
		esperado.put(doble, 10);
		esperado.put(suite, 2);
		assertEquals(esperado,
				sut.consultarDisponibilidad(1L, LocalDate.parse("2027-03-08"), LocalDate.parse("2027-03-10")));
	}

	@Test
	public void testU104LimiteEntradaIgualSalidaDeReserva() throws Exception {
		Map<Habitacion, Integer> esperado = new HashMap<>();
		esperado.put(individual, 5);
		esperado.put(doble, 7);
		esperado.put(suite, 2);
		assertEquals(esperado,
				sut.consultarDisponibilidad(1L, LocalDate.parse("2027-03-14"), LocalDate.parse("2027-03-16")));
	}

	@Test
	public void testU105ReservaNoSolapada() throws Exception {
		Map<Habitacion, Integer> esperado = new HashMap<>();
		esperado.put(dobleCentro, 3);
		assertEquals(esperado,
				sut.consultarDisponibilidad(2L, LocalDate.parse("2027-04-01"), LocalDate.parse("2027-04-03")));
	}

	@Test
	public void testU106HotelSinReservas() throws Exception {
		Map<Habitacion, Integer> esperado = new HashMap<>();
		esperado.put(dobleLaredo, 8);
		assertEquals(esperado,
				sut.consultarDisponibilidad(3L, LocalDate.parse("2027-03-01"), LocalDate.parse("2027-03-04")));
	}

	@Test
	public void testU107SinDisponibilidad() throws Exception {
		Map<Habitacion, Integer> esperado = new HashMap<>();
		assertEquals(esperado,
				sut.consultarDisponibilidad(2L, LocalDate.parse("2027-03-06"), LocalDate.parse("2027-03-07")));
	}

	@Test
	public void testU108FechasIguales() throws Exception {
		assertThrows(FechasInvalidasException.class, () -> sut.consultarDisponibilidad(1L,
				LocalDate.parse("2027-03-05"), LocalDate.parse("2027-03-05")));
		verify(mockDaoHotel, never()).buscarPorId(1L);
		verify(mockDaoReserva, never()).buscarPorHotel(sardinero);
	}

	@Test
	public void testU109SalidaAnteriorAEntrada() throws Exception {
		assertThrows(FechasInvalidasException.class, () -> sut.consultarDisponibilidad(1L,
				LocalDate.parse("2027-03-05"), LocalDate.parse("2027-03-03")));
		verify(mockDaoHotel, never()).buscarPorId(1L);
		verify(mockDaoReserva, never()).buscarPorHotel(sardinero);
	}

	@Test
	public void testU110ErrorAlBuscarHotel() throws Exception {
		when(mockDaoHotel.buscarPorId(1L)).thenThrow(new ErrorAccesoDatosException());
		assertThrows(ErrorAccesoDatosException.class, () -> sut.consultarDisponibilidad(1L,
				LocalDate.parse("2027-03-01"), LocalDate.parse("2027-03-04")));
		verify(mockDaoReserva, never()).buscarPorHotel(sardinero);
	}

	@Test
	public void testU111ErrorAlBuscarReservas() throws Exception {
		when(mockDaoReserva.buscarPorHotel(sardinero)).thenThrow(new ErrorAccesoDatosException());
		assertThrows(ErrorAccesoDatosException.class, () -> sut.consultarDisponibilidad(1L,
				LocalDate.parse("2027-03-01"), LocalDate.parse("2027-03-04")));
	}
}
