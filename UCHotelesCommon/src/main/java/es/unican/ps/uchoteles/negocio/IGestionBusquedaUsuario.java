package es.unican.ps.uchoteles.negocio;

import java.util.List;

import es.unican.ps.uchoteles.dominio.Hotel;
import es.unican.ps.uchoteles.excepciones.ErrorAccesoDatosException;
import jakarta.ejb.Remote;

/** Buscar hotel por nombre / por localidad. Usada por la vista de cliente. */
@Remote
public interface IGestionBusquedaUsuario {

	/** @return el hotel, o null si no existe */
	Hotel buscarHotelPorNombre(String nombre) throws ErrorAccesoDatosException;

	/** @return los hoteles de la localidad (lista vacía si no hay ninguno) */
	List<Hotel> buscarHotelesPorLocalidad(String localidad) throws ErrorAccesoDatosException;
}
