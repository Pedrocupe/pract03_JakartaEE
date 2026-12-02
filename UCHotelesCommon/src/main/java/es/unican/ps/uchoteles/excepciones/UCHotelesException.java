package es.unican.ps.uchoteles.excepciones;

/** Excepción base de la aplicación. Es comprobada: el cliente debe manejarla (Application Exception de EJB). */
public class UCHotelesException extends Exception {

	private static final long serialVersionUID = 1L;

	public UCHotelesException(String mensaje) {
		super(mensaje);
	}

	public UCHotelesException(String mensaje, Throwable causa) {
		super(mensaje, causa);
	}
}
