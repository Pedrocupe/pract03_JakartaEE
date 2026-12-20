package es.unican.ps.uchoteles.negocio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import es.unican.ps.uchoteles.daos.DAOCliente;
import es.unican.ps.uchoteles.daos.DAOHotel;
import es.unican.ps.uchoteles.daos.DAOReserva;
import es.unican.ps.uchoteles.dominio.DatosCliente;
import es.unican.ps.uchoteles.dominio.Habitacion;
import es.unican.ps.uchoteles.dominio.Hotel;
import es.unican.ps.uchoteles.dominio.Reserva;
import es.unican.ps.uchoteles.dominio.ReservaTipoHabitacion;
import es.unican.ps.uchoteles.dominio.TipoHabitacion;
import es.unican.ps.uchoteles.excepciones.ErrorAccesoDatosException;
import es.unican.ps.uchoteles.excepciones.FechasInvalidasException;
import es.unican.ps.uchoteles.excepciones.HabitacionNoDisponibleException;
import es.unican.ps.uchoteles.excepciones.LimiteCancelacionException;
import es.unican.ps.uchoteles.excepciones.ReservaNoAccesibleException;
import jakarta.annotation.security.DeclareRoles;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.Singleton;

/**
 * Componente "Gestión de Reservas": ofrece IGestionReservasUsuario e IGestionReservasGerente.
 *
 * Es Singleton (una única instancia para toda la aplicación) porque debe recordar, para todos los
 * usuarios a la vez, las habitaciones que están bloqueadas durante 10 minutos mientras un cliente
 * rellena sus datos. Por defecto el contenedor serializa las llamadas a un Singleton, así que esa
 * lista compartida es segura frente a accesos concurrentes.
 */
@Singleton
@DeclareRoles("GERENTE")
public class GestionReservasBean implements IGestionReservasUsuario, IGestionReservasGerente {

	/** Tiempo que se mantienen bloqueadas las habitaciones (especificación, caso de uso Reservar, paso 7). */
	static final long DURACION_BLOQUEO_MS = 10 * 60 * 1000; // 10 mins = 60.000 ms
	/** Si faltan menos días que estos para la entrada, la reserva ya no se puede cancelar. */
	static final int DIAS_LIMITE_CANCELACION = 2;

	private DAOHotel daoHotel;
	private DAOReserva daoReserva;
	private DAOCliente daoCliente;

	private final List<Bloqueo> bloqueos = new ArrayList<>();

	@EJB
	public void setDaoHotel(DAOHotel daoHotel) {
		this.daoHotel = daoHotel;
	}

	@EJB
	public void setDaoReserva(DAOReserva daoReserva) {
		this.daoReserva = daoReserva;
	}

	@EJB
	public void setDaoCliente(DAOCliente daoCliente) {
		this.daoCliente = daoCliente;
	}

	// ---------- IGestionReservasUsuario ----------

	@Override
	public Map<Habitacion, Integer> consultarDisponibilidad(Long idHotel, LocalDate entrada, LocalDate salida)
			throws FechasInvalidasException, ErrorAccesoDatosException {
		validarFechas(entrada, salida);
		Map<Habitacion, Integer> libres = new HashMap<>();
		Hotel hotel = daoHotel.buscarPorId(idHotel);
		if (hotel == null) {
			return libres;
		}
		List<Reserva> reservas = daoReserva.buscarPorHotel(hotel);
		purgarBloqueosCaducados();
		for (Habitacion h : hotel.getHabitaciones()) {
			int ocupadas = habitacionesReservadas(reservas, h.getTipo(), entrada, salida)
					+ habitacionesBloqueadas(idHotel, h.getTipo(), entrada, salida);
			// Disponibles son las totales de ese hotel
			int disponibles = h.getDisponibles() - ocupadas;
			if (disponibles > 0) {
				libres.put(h, disponibles);
			}
		}
		return libres;
	}

	@Override
	public double bloquearHabitaciones(Long idHotel, LocalDate entrada, LocalDate salida,
			Map<TipoHabitacion, Integer> habitaciones)
			throws FechasInvalidasException, HabitacionNoDisponibleException, ErrorAccesoDatosException {
		Map<Habitacion, Integer> libres = consultarDisponibilidad(idHotel, entrada, salida);
		double precioPorNoche = 0;
		for (TipoHabitacion tipo : habitaciones.keySet()) {
			int cantidad = habitaciones.get(tipo);
			Habitacion h = buscarPorTipo(libres.keySet(), tipo);
			if (h == null || libres.get(h) < cantidad) {
				throw new HabitacionNoDisponibleException(tipo);
			}
			precioPorNoche += h.getPrecioPorNoche() * cantidad;
		}
		// Se guarda el bloqueo con la hora a la que caduca: ahora + 10 minutos
		long caducidad = System.currentTimeMillis() + DURACION_BLOQUEO_MS;
		Bloqueo bloqueo = new Bloqueo(idHotel, entrada, salida, habitaciones, caducidad);
		bloqueos.add(bloqueo);
		return precioPorNoche * numNoches(entrada, salida);
	}

	@Override
	public Reserva reservar(Reserva reserva) throws ErrorAccesoDatosException {
		Hotel hotel = daoHotel.buscarPorId(reserva.getHotel().getId());
		if (hotel == null) {
			throw new IllegalArgumentException("No existe el hotel " + reserva.getHotel().getId());
		}
		// El importe se calcula ahora con los precios actuales y se almacena (el precio puede cambiar después)
		double precioPorNoche = 0;
		for (ReservaTipoHabitacion linea : reserva.getLineas()) {
			Habitacion h = buscarPorTipo(hotel.getHabitaciones(), linea.getHabitacion().getTipo());
			if (h == null) {
				throw new IllegalArgumentException("El hotel no tiene habitaciones de tipo "
						+ linea.getHabitacion().getTipo());
			}
			precioPorNoche += h.getPrecioPorNoche() * linea.getNumHabitaciones();
			// La habitacion que llega del cliente es una copia: se usa la del hotel que acabamos de leer
			linea.setHabitacion(h);
		}
		reserva.setHotel(hotel);
		reserva.setImporte(precioPorNoche * numNoches(reserva.getFechaEntrada(), reserva.getFechaSalida()));

		// Un mismo cliente (mismo dni) puede tener varias reservas: solo se crea si no existía
		DatosCliente cliente = daoCliente.buscarPorDni(reserva.getCliente().getDni());
		if (cliente == null) {
			cliente = daoCliente.crear(reserva.getCliente());
		}
		reserva.setCliente(cliente);

		Reserva guardada = daoReserva.crear(reserva);
		liberarBloqueo(hotel.getId(), reserva.getFechaEntrada(), reserva.getFechaSalida());
		return guardada;
	}

	@Override
	public Reserva consultarReserva(Long idReserva, String dni)
			throws ReservaNoAccesibleException, ErrorAccesoDatosException {
		Reserva reserva = daoReserva.buscarPorId(idReserva);
		if (reserva != null && !reserva.getCliente().getDni().equals(dni)) {
			throw new ReservaNoAccesibleException();
		}
		return reserva;
	}

	@Override
	public void cancelarReserva(Long idReserva, String dni)
			throws ReservaNoAccesibleException, LimiteCancelacionException, ErrorAccesoDatosException {
		Reserva reserva = consultarReserva(idReserva, dni);
		if (reserva == null) {
			return;
		}
		int diasHastaEntrada = numNoches(LocalDate.now(), reserva.getFechaEntrada());
		if (diasHastaEntrada < DIAS_LIMITE_CANCELACION) {
			throw new LimiteCancelacionException();
		}
		daoReserva.eliminar(reserva);
	}

	// ---------- IGestionReservasGerente ----------

	@Override
	@RolesAllowed("GERENTE")
	public List<Reserva> consultarReservasHotel(Long idHotel) throws ErrorAccesoDatosException {
		Hotel hotel = daoHotel.buscarPorId(idHotel);
		if (hotel == null) {
			return new ArrayList<>();
		}
		return daoReserva.buscarPorHotel(hotel);
	}

	// Métodos auxiliares

	private void validarFechas(LocalDate entrada, LocalDate salida) throws FechasInvalidasException {
		if (entrada == null || salida == null || !salida.isAfter(entrada)) {
			throw new FechasInvalidasException();
		}
	}

	/** Número de noches entre dos fechas: se cuentan los días desde la entrada hasta llegar a la salida. */
	private static int numNoches(LocalDate entrada, LocalDate salida) {
		int noches = 0;
		LocalDate dia = entrada;
		while (dia.isBefore(salida)) {
			dia = dia.plusDays(1);
			noches++;
		}
		return noches;
	}

	/** Dos estancias se solapan si cada una empieza antes de que termine la otra (el día de salida queda libre). */
	private static boolean seSolapan(LocalDate entrada1, LocalDate salida1, LocalDate entrada2, LocalDate salida2) {
		return entrada1.isBefore(salida2) && salida1.isAfter(entrada2);
	}

	private int habitacionesReservadas(List<Reserva> reservas, TipoHabitacion tipo, LocalDate entrada,
			LocalDate salida) {
		int total = 0;
		for (Reserva r : reservas) {
			if (seSolapan(r.getFechaEntrada(), r.getFechaSalida(), entrada, salida)) {
				for (ReservaTipoHabitacion linea : r.getLineas()) {
					if (linea.getHabitacion().getTipo() == tipo) {
						total += linea.getNumHabitaciones();
					}
				}
			}
		}
		return total;
	}

	private int habitacionesBloqueadas(Long idHotel, TipoHabitacion tipo, LocalDate entrada, LocalDate salida) {
		int total = 0;
		for (Bloqueo b : bloqueos) {
			if (b.idHotel.equals(idHotel) && seSolapan(b.entrada, b.salida, entrada, salida)) {
				if (b.habitaciones.containsKey(tipo)) {
					total += b.habitaciones.get(tipo);
				}
			}
		}
		return total;
	}

	// Borra de la lista todos los bloqueos que ya han pasado de los 10 minutos
	private void purgarBloqueosCaducados() {
		long ahora = System.currentTimeMillis();
		for (int i = bloqueos.size() - 1; i >= 0; i--) {
			if (bloqueos.get(i).caducidad <= ahora) {
				bloqueos.remove(i);
			}
		}
	}

	// Borra de la lista el bloqueo determinado tras ejecutar la reserva
	private void liberarBloqueo(Long idHotel, LocalDate entrada, LocalDate salida) {
		for (int i = 0; i < bloqueos.size(); i++) {
			Bloqueo b = bloqueos.get(i);
			if (b.idHotel.equals(idHotel) && b.entrada.equals(entrada) && b.salida.equals(salida)) {
				bloqueos.remove(i);
				return;
			}
		}
	}

	private static Habitacion buscarPorTipo(Collection<Habitacion> habitaciones, TipoHabitacion tipo) {
		for (Habitacion h : habitaciones) {
			if (h.getTipo() == tipo) {
				return h;
			}
		}
		return null;
	}

	/** Habitaciones bloqueadas temporalmente para un cliente que está completando una reserva. */
	private static class Bloqueo {
		final Long idHotel;
		final LocalDate entrada;
		final LocalDate salida;
		final Map<TipoHabitacion, Integer> habitaciones;
		final long caducidad;

		Bloqueo(Long idHotel, LocalDate entrada, LocalDate salida, Map<TipoHabitacion, Integer> habitaciones,
				long caducidad) {
			this.idHotel = idHotel;
			this.entrada = entrada;
			this.salida = salida;
			this.habitaciones = habitaciones;
			this.caducidad = caducidad;
		}
	}
}
