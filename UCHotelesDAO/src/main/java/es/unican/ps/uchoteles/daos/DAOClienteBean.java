package es.unican.ps.uchoteles.daos;

import es.unican.ps.uchoteles.dominio.DatosCliente;
import es.unican.ps.uchoteles.excepciones.ErrorAccesoDatosException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;

/** Implementacion de DAOCliente con JPA. */
@Stateless
public class DAOClienteBean implements DAOCliente {

	private EntityManager em;

	/** El contenedor inyecta el EntityManager. En las pruebas unitarias se le pasa un mock. */
	@PersistenceContext(unitName = "uchotelesPU")
	public void setEntityManager(EntityManager em) {
		this.em = em;
	}

	@Override
	public DatosCliente crear(DatosCliente cliente) throws ErrorAccesoDatosException {
		try {
			em.persist(cliente);
			return cliente;
		} catch (PersistenceException e) {
			throw new ErrorAccesoDatosException(e);
		}
	}

	@Override
	public DatosCliente buscarPorDni(String dni) throws ErrorAccesoDatosException {
		try {
			return em.find(DatosCliente.class, dni);
		} catch (PersistenceException e) {
			throw new ErrorAccesoDatosException(e);
		}
	}

	@Override
	public DatosCliente actualizar(DatosCliente cliente) throws ErrorAccesoDatosException {
		try {
			return em.merge(cliente);
		} catch (PersistenceException e) {
			throw new ErrorAccesoDatosException(e);
		}
	}

	@Override
	public boolean eliminar(DatosCliente cliente) throws ErrorAccesoDatosException {
		try {
			DatosCliente existente = em.find(DatosCliente.class, cliente.getDni());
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
