package es.unican.ps.uchoteles.excepciones;

/** La reserva existe pero el dni no corresponde al de su cliente. */
public class ReservaNoAccesibleException extends UCHotelesException {

	private static final long serialVersionUID = 1L;

	public ReservaNoAccesibleException() {
		super("Reserva no accesible");
	}
}
