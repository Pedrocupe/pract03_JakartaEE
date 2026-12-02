package es.unican.ps.uchoteles.excepciones;

/** No se puede acceder a la base de datos. */
public class ErrorAccesoDatosException extends UCHotelesException {

	private static final long serialVersionUID = 1L;

	public ErrorAccesoDatosException() {
		super("Error en acceso a datos");
	}

	public ErrorAccesoDatosException(Throwable causa) {
		super("Error en acceso a datos", causa);
	}
}
