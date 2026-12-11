package es.unican.ps.uchoteles.daos;

import java.util.List;

import es.unican.ps.uchoteles.dominio.Hotel;
import es.unican.ps.uchoteles.excepciones.ErrorAccesoDatosException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.NoResultException;
import jakarta.persistence.Query;

/** Implementacion de DAOHotel con JPA. */
@Stateless
public class DAOHotelBean implements DAOHotel {

	private EntityManager em;

	/** El contenedor inyecta el EntityManager. En las pruebas unitarias se le pasa un mock. */
	@PersistenceContext(unitName = "uchotelesPU")
	public void setEntityManager(EntityManager em) {
		this.em = em;
	}

	@Override
	public Hotel crear(Hotel hotel) throws ErrorAccesoDatosException {
		try {
			em.persist(hotel);
			return hotel;
		} catch (PersistenceException e) {
			throw new ErrorAccesoDatosException(e);
		}
	}

	@Override
	public Hotel buscarPorId(Long id) throws ErrorAccesoDatosException {
		try {
			return em.find(Hotel.class, id);
		} catch (PersistenceException e) {
			throw new ErrorAccesoDatosException(e);
		}
	}

	@Override
	public Hotel buscarPorNombre(String nombre) throws ErrorAccesoDatosException {
		try {
			Query consulta = em.createQuery("SELECT h FROM Hotel h WHERE h.nombre = :nombre");
			consulta.setParameter("nombre", nombre);
			return (Hotel) consulta.getSingleResult();
		} catch (NoResultException e) {
			return null;
		} catch (PersistenceException e) {
			throw new ErrorAccesoDatosException(e);
		}
	}

	@Override
	public List<Hotel> buscarPorLocalidad(String localidad) throws ErrorAccesoDatosException {
		try {
			Query consulta = em.createQuery("SELECT h FROM Hotel h WHERE h.localidad = :localidad");
			consulta.setParameter("localidad", localidad);
			List<Hotel> hoteles = consulta.getResultList();
			return hoteles;
		} catch (PersistenceException e) {
			throw new ErrorAccesoDatosException(e);
		}
	}

	@Override
	public Hotel actualizar(Hotel hotel) throws ErrorAccesoDatosException {
		try {
			return em.merge(hotel);
		} catch (PersistenceException e) {
			throw new ErrorAccesoDatosException(e);
		}
	}

	@Override
	public boolean eliminar(Hotel hotel) throws ErrorAccesoDatosException {
		try {
			Hotel existente = em.find(Hotel.class, hotel.getId());
			if (existente == null) {
				return false;
			}
			em.remove(existente);
			return true;
		} catch (PersistenceException e) {
			throw new ErrorAccesoDatosException(e);
		}
	}
}
