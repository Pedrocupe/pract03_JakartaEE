package es.unican.ps.uchoteles.daos;

import java.util.List;

import es.unican.ps.uchoteles.dominio.Hotel;
import es.unican.ps.uchoteles.dominio.Reserva;
import es.unican.ps.uchoteles.excepciones.ErrorAccesoDatosException;
import jakarta.ejb.Local;

/** Acceso a datos de reservas (CRUD y búsqueda por hotel). */
@Local
public interface DAOReserva {

	Reserva crear(Reserva reserva) throws ErrorAccesoDatosException;

	/** @return la reserva, o null si no existe */
	Reserva buscarPorId(Long id) throws ErrorAccesoDatosException;

	Reserva actualizar(Reserva reserva) throws ErrorAccesoDatosException;

	/** @return true si la reserva existía y se ha eliminado */
	boolean eliminar(Reserva reserva) throws ErrorAccesoDatosException;

	/** @return las reservas del hotel ordenadas por fechaEntrada (lista vacía si no hay ninguna) */
	List<Reserva> buscarPorHotel(Hotel hotel) throws ErrorAccesoDatosException;
}
