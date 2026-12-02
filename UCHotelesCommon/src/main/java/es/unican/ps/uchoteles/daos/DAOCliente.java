package es.unican.ps.uchoteles.daos;

import es.unican.ps.uchoteles.dominio.DatosCliente;
import es.unican.ps.uchoteles.excepciones.ErrorAccesoDatosException;
import jakarta.ejb.Local;

/** Acceso a datos de clientes. */
@Local
public interface DAOCliente {

	DatosCliente crear(DatosCliente cliente) throws ErrorAccesoDatosException;

	/** @return el cliente, o null si no existe */
	DatosCliente buscarPorDni(String dni) throws ErrorAccesoDatosException;

	DatosCliente actualizar(DatosCliente cliente) throws ErrorAccesoDatosException;

	/** @return true si el cliente existía y se ha eliminado */
	boolean eliminar(DatosCliente cliente) throws ErrorAccesoDatosException;
}
