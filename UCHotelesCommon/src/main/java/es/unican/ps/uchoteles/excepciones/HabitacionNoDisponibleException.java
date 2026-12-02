package es.unican.ps.uchoteles.excepciones;

import es.unican.ps.uchoteles.dominio.TipoHabitacion;

/** Se piden más habitaciones de un tipo de las que hay libres. */
public class HabitacionNoDisponibleException extends UCHotelesException {

	private static final long serialVersionUID = 1L;

	public HabitacionNoDisponibleException(TipoHabitacion tipo) {
		super("Habitación de tipo " + tipo + " no disponible");
	}
}
