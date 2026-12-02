package es.unican.ps.uchoteles.dominio;

import java.io.Serializable;

/** Tipo de habitación de un hotel con su precio por noche y número de habitaciones de ese tipo. */
public class Habitacion implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long id;
	private TipoHabitacion tipo;
	private double precioPorNoche;
	private int disponibles;

	public Habitacion() {
	}

	public Habitacion(Long id, TipoHabitacion tipo, double precioPorNoche, int disponibles) {
		this.id = id;
		this.tipo = tipo;
		this.precioPorNoche = precioPorNoche;
		this.disponibles = disponibles;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public TipoHabitacion getTipo() {
		return tipo;
	}

	public void setTipo(TipoHabitacion tipo) {
		this.tipo = tipo;
	}

	public double getPrecioPorNoche() {
		return precioPorNoche;
	}

	public void setPrecioPorNoche(double precioPorNoche) {
		this.precioPorNoche = precioPorNoche;
	}

	public int getDisponibles() {
		return disponibles;
	}

	public void setDisponibles(int disponibles) {
		this.disponibles = disponibles;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Habitacion)) {
			return false;
		}
		Habitacion other = (Habitacion) o;
		return id != null && id.equals(other.id);
	}

	@Override
	public int hashCode() {
		return id == null ? 0 : id.hashCode();
	}
}
