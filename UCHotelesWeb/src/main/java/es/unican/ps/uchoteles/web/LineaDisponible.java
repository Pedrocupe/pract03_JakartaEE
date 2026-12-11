package es.unican.ps.uchoteles.web;

import java.io.Serializable;

import es.unican.ps.uchoteles.dominio.Habitacion;

/** Una fila de la tabla de disponibilidad: un tipo de habitación, las libres y las que pide el usuario. */
public class LineaDisponible implements Serializable {

	private static final long serialVersionUID = 1L;

	private Habitacion habitacion;
	private int libres;
	private Integer numHabitaciones;

	public LineaDisponible() {
	}

	public LineaDisponible(Habitacion habitacion, int libres) {
		this.habitacion = habitacion;
		this.libres = libres;
	}

	public Habitacion getHabitacion() {
		return habitacion;
	}

	public void setHabitacion(Habitacion habitacion) {
		this.habitacion = habitacion;
	}

	public int getLibres() {
		return libres;
	}

	public void setLibres(int libres) {
		this.libres = libres;
	}

	public Integer getNumHabitaciones() {
		return numHabitaciones;
	}

	public void setNumHabitaciones(Integer numHabitaciones) {
		this.numHabitaciones = numHabitaciones;
	}
}
