package es.unican.ps.uchoteles.dominio;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Clase asociativa: número de habitaciones de un tipo (habitacion) incluidas en una reserva. */
@Entity
@Table(name = "LINEAS")
public class ReservaTipoHabitacion implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID")
	private Long id;

	@Column(name = "NUMHAB")
	private int numHabitaciones;
	@ManyToOne
	@JoinColumn(name = "Habitacion_FK")
	private Habitacion habitacion;

	public ReservaTipoHabitacion() {
	}

	public ReservaTipoHabitacion(int numHabitaciones, Habitacion habitacion) {
		this.numHabitaciones = numHabitaciones;
		this.habitacion = habitacion;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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
