package es.unican.ps.uchoteles.negocio;

import java.time.LocalDate;
import java.util.Map;

import es.unican.ps.uchoteles.dominio.Habitacion;
import es.unican.ps.uchoteles.dominio.Reserva;
import es.unican.ps.uchoteles.dominio.TipoHabitacion;
import es.unican.ps.uchoteles.excepciones.ErrorAccesoDatosException;
import es.unican.ps.uchoteles.excepciones.FechasInvalidasException;
import es.unican.ps.uchoteles.excepciones.HabitacionNoDisponibleException;
import es.unican.ps.uchoteles.excepciones.LimiteCancelacionException;
import es.unican.ps.uchoteles.excepciones.ReservaNoAccesibleException;
import jakarta.ejb.Remote;

/** Reservar, consultar y cancelar reservas. Usada por la vista de cliente. */
@Remote
public interface IGestionReservasUsuario {

	/**
	 * @return por cada tipo de habitación del hotel con alguna habitación libre en esas fechas, el
	 *         número de habitaciones libres (mapa vacío si no hay disponibilidad)
	 */
	Map<Habitacion, Integer> consultarDisponibilidad(Long idHotel, LocalDate entrada, LocalDate salida)
			throws FechasInvalidasException, ErrorAccesoDatosException;

	/** Bloquea las habitaciones durante 10 minutos y devuelve el importe total de la reserva. */
	double bloquearHabitaciones(Long idHotel, LocalDate entrada, LocalDate salida,
			Map<TipoHabitacion, Integer> habitaciones)
			throws FechasInvalidasException, HabitacionNoDisponibleException, ErrorAccesoDatosException;

	/** Almacena la reserva y la devuelve con su identificador. */
	Reserva reservar(Reserva reserva) throws ErrorAccesoDatosException;

	/** @return la reserva, o null si no existe ninguna con ese id */
	Reserva consultarReserva(Long idReserva, String dni)
			throws ReservaNoAccesibleException, ErrorAccesoDatosException;

	void cancelarReserva(Long idReserva, String dni)
			throws ReservaNoAccesibleException, LimiteCancelacionException, ErrorAccesoDatosException;
}
