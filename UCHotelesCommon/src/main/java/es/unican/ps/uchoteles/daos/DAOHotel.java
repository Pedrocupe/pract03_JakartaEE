package es.unican.ps.uchoteles.daos;

import java.util.List;

import es.unican.ps.uchoteles.dominio.Hotel;
import es.unican.ps.uchoteles.excepciones.ErrorAccesoDatosException;
import jakarta.ejb.Local;

/** Acceso a datos de hoteles (CRUD y búsquedas simples). */
@Local
public interface DAOHotel {

	Hotel crear(Hotel hotel) throws ErrorAccesoDatosException;

	/** @return el hotel, o null si no existe */
	Hotel buscarPorId(Long id) throws ErrorAccesoDatosException;

	/** @return el hotel, o null si no existe */
	Hotel buscarPorNombre(String nombre) throws ErrorAccesoDatosException;

	/** @return los hoteles de la localidad (lista vacía si no hay ninguno) */
	List<Hotel> buscarPorLocalidad(String localidad) throws ErrorAccesoDatosException;

	Hotel actualizar(Hotel hotel) throws ErrorAccesoDatosException;

	/** @return true si el hotel existía y se ha eliminado */
	boolean eliminar(Hotel hotel) throws ErrorAccesoDatosException;
}
