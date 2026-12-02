package es.unican.ps.uchoteles.dominio;

import java.io.Serializable;

/** Clase asociativa: número de habitaciones de un tipo (habitacion) incluidas en una reserva. */
public class ReservaTipoHabitacion implements Serializable {

	private static final long serialVersionUID = 1L;

	private int numHabitaciones;
	private Habitacion habitacion;

	public ReservaTipoHabitacion() {
	}

	public ReservaTipoHabitacion(int numHabitaciones, Habitacion habitacion) {
		this.numHabitaciones = numHabitaciones;
		this.habitacion = habitacion;
	}

	public int getNumHabitaciones() {
		return numHabitaciones;
	}

	public void setNumHabitaciones(int numHabitaciones) {
		this.numHabitaciones = numHabitaciones;
	}

	public Habitacion getHabitacion() {
		return habitacion;
	}

	public void setHabitacion(Habitacion habitacion) {
		this.habitacion = habitacion;
	}
}
