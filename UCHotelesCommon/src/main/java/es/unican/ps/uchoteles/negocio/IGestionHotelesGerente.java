package es.unican.ps.uchoteles.negocio;

import es.unican.ps.uchoteles.dominio.Habitacion;
import es.unican.ps.uchoteles.dominio.Hotel;
import es.unican.ps.uchoteles.dominio.TipoHabitacion;
import es.unican.ps.uchoteles.excepciones.ErrorAccesoDatosException;
import jakarta.ejb.Remote;

/** Gestión del hotel y sus tipos de habitación. Usada por la vista de gerente. */
@Remote
public interface IGestionHotelesGerente {

	/** @return el hotel, o null si no existe */
	Hotel consultarHotel(String nombre) throws ErrorAccesoDatosException;

	void modificarHabitacion(Long idHotel, TipoHabitacion tipo, double precio, int disponibles)
			throws ErrorAccesoDatosException;

	void anadirTipoHabitacion(Long idHotel, Habitacion habitacion) throws ErrorAccesoDatosException;

	void eliminarTipoHabitacion(Long idHotel, TipoHabitacion tipo) throws ErrorAccesoDatosException;
}
