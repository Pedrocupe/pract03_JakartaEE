package es.unican.ps.uchoteles.excepciones;

/** La fecha de salida no es posterior a la de entrada. */
public class FechasInvalidasException extends UCHotelesException {

	private static final long serialVersionUID = 1L;

	public FechasInvalidasException() {
		super("Fechas no válidas");
	}
}
