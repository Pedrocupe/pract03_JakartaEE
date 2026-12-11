package es.unican.ps.uchoteles.daos;

import java.util.List;

import es.unican.ps.uchoteles.dominio.Hotel;
import es.unican.ps.uchoteles.dominio.Reserva;
import es.unican.ps.uchoteles.excepciones.ErrorAccesoDatosException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.Query;

/** Implementacion de DAOReserva con JPA. */
@Stateless
public class DAOReservaBean implements DAOReserva {

	private EntityManager em;

	/** El contenedor inyecta el EntityManager. En las pruebas unitarias se le pasa un mock. */
	@PersistenceContext(unitName = "uchotelesPU")
	public void setEntityManager(EntityManager em) {
		this.em = em;
	}

	@Override
	public Reserva crear(Reserva reserva) throws ErrorAccesoDatosException {
		try {
			em.persist(reserva);
			return reserva;
		} catch (PersistenceException e) {
			throw new ErrorAccesoDatosException(e);
		}
	}

	@Override
	public Reserva buscarPorId(Long id) throws ErrorAccesoDatosException {
		try {
			return em.find(Reserva.class, id);
		} catch (PersistenceException e) {
			throw new ErrorAccesoDatosException(e);
		}
	}

	@Override
	public Reserva actualizar(Reserva reserva) throws ErrorAccesoDatosException {
		try {
			return em.merge(reserva);
		} catch (PersistenceException e) {
			throw new ErrorAccesoDatosException(e);
		}
	}

	@Override
	public boolean eliminar(Reserva reserva) throws ErrorAccesoDatosException {
		try {
			Reserva existente = em.find(Reserva.class, reserva.getId());
			if (existente == null) {
				return false;
			}
			em.remove(existente);
			return true;
		} catch (PersistenceException e) {
			throw new ErrorAccesoDatosException(e);
		}
	}

	@Override
	public List<Reserva> buscarPorHotel(Hotel hotel) throws ErrorAccesoDatosException {
		try {
			Query consulta = em.createQuery("SELECT r FROM Reserva r WHERE r.hotel = :hotel ORDER BY r.fechaEntrada");
			consulta.setParameter("hotel", hotel);
			List<Reserva> reservas = consulta.getResultList();
			return reservas;
		} catch (PersistenceException e) {
			throw new ErrorAccesoDatosException(e);
		}
	}
}
