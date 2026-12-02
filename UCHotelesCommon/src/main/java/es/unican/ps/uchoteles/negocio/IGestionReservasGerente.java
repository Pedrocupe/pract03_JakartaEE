package es.unican.ps.uchoteles.negocio;

import java.util.List;

import es.unican.ps.uchoteles.dominio.Reserva;
import es.unican.ps.uchoteles.excepciones.ErrorAccesoDatosException;
import jakarta.ejb.Remote;

/** Consultar las reservas de un hotel. Usada por la vista de gerente. */
@Remote
public interface IGestionReservasGerente {

	/** @return las reservas del hotel ordenadas por fecha de entrada (lista vacía si no hay) */
	List<Reserva> consultarReservasHotel(Long idHotel) throws ErrorAccesoDatosException;
}
