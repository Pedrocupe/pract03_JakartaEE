package es.unican.ps.uchoteles.negocio;

import java.util.List;

import es.unican.ps.uchoteles.daos.DAOHotel;
import es.unican.ps.uchoteles.dominio.Habitacion;
import es.unican.ps.uchoteles.dominio.Hotel;
import es.unican.ps.uchoteles.dominio.TipoHabitacion;
import es.unican.ps.uchoteles.excepciones.ErrorAccesoDatosException;
import jakarta.annotation.security.DeclareRoles;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

/**
 * Componente "Gestión de Hoteles": ofrece IGestionBusquedaUsuario (vista de cliente) e
 * IGestionHotelesGerente (vista de gerente). No guarda estado entre llamadas, por eso es Stateless.
 */
@Stateless
@DeclareRoles("GERENTE")
public class GestionHotelesBean implements IGestionBusquedaUsuario, IGestionHotelesGerente {

	@EJB
	private DAOHotel daoHotel;

	/** En las pruebas unitarias se le pasa un mock. */
	public void setDaoHotel(DAOHotel daoHotel) {
		this.daoHotel = daoHotel;
	}

	// ---------- IGestionBusquedaUsuario ----------

	@Override
	public Hotel buscarHotelPorNombre(String nombre) throws ErrorAccesoDatosException {
		return daoHotel.buscarPorNombre(nombre);
	}

	@Override
	public List<Hotel> buscarHotelesPorLocalidad(String localidad) throws ErrorAccesoDatosException {
		return daoHotel.buscarPorLocalidad(localidad);
	}

	// ---------- IGestionHotelesGerente ----------

	@Override
	@RolesAllowed("GERENTE")
	public Hotel consultarHotel(String nombre) throws ErrorAccesoDatosException {
		return daoHotel.buscarPorNombre(nombre);
	}

	@Override
	@RolesAllowed("GERENTE")
	public void modificarHabitacion(Long idHotel, TipoHabitacion tipo, double precio, int disponibles)
			throws ErrorAccesoDatosException {
		Hotel hotel = hotelExistente(idHotel);
		Habitacion habitacion = null;
		for (Habitacion h : hotel.getHabitaciones()) {
			if (h.getTipo() == tipo) {
				habitacion = h;
			}
		}
		if (habitacion == null) {
			throw new IllegalArgumentException("El hotel " + idHotel + " no tiene habitaciones de tipo " + tipo);
		}
		habitacion.setPrecioPorNoche(precio);
		habitacion.setDisponibles(disponibles);
		daoHotel.actualizar(hotel);
	}

	@Override
	@RolesAllowed("GERENTE")
	public void anadirTipoHabitacion(Long idHotel, Habitacion habitacion) throws ErrorAccesoDatosException {
		Hotel hotel = hotelExistente(idHotel);
		hotel.getHabitaciones().add(habitacion);
		daoHotel.actualizar(hotel);
	}

	@Override
	@RolesAllowed("GERENTE")
	public void eliminarTipoHabitacion(Long idHotel, TipoHabitacion tipo) throws ErrorAccesoDatosException {
		Hotel hotel = hotelExistente(idHotel);
		Habitacion aEliminar = null;
		for (Habitacion h : hotel.getHabitaciones()) {
			if (h.getTipo() == tipo) {
				aEliminar = h;
			}
		}
		if (aEliminar != null) {
			hotel.getHabitaciones().remove(aEliminar);
		}
		daoHotel.actualizar(hotel);
	}

	private Hotel hotelExistente(Long idHotel) throws ErrorAccesoDatosException {
		Hotel hotel = daoHotel.buscarPorId(idHotel);
		if (hotel == null) {
			throw new IllegalArgumentException("No existe el hotel " + idHotel);
		}
		return hotel;
	}
}
