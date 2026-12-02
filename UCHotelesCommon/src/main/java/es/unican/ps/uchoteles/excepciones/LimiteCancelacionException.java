package es.unican.ps.uchoteles.excepciones;

/** Quedan menos de 2 días para la fecha de entrada: ya no se puede cancelar. */
public class LimiteCancelacionException extends UCHotelesException {

	private static final long serialVersionUID = 1L;

	public LimiteCancelacionException() {
		super("Límite de cancelación de reserva sobrepasado");
	}
}
