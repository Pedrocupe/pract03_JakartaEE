package es.unican.ps.uchoteles.dominio;

import java.io.Serializable;
import java.util.List;

/** Hotel de la cadena. Compone (1..*) los tipos de habitación que ofrece. */
public class Hotel implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long id;
	private String nombre;
	private String direccion;
	private String localidad;
	private Categoria categoria;
	private List<Habitacion> habitaciones;

	public Hotel() {
	}

	public Hotel(Long id, String nombre, String direccion, String localidad, Categoria categoria, List<Habitacion> habitaciones) {
		this.id = id;
		this.nombre = nombre;
		this.direccion = direccion;
		this.localidad = localidad;
		this.categoria = categoria;
		this.habitaciones = habitaciones;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public String getLocalidad() {
		return localidad;
	}

	public void setLocalidad(String localidad) {
		this.localidad = localidad;
	}

	public Categoria getCategoria() {
		return categoria;
	}

	public void setCategoria(Categoria categoria) {
		this.categoria = categoria;
	}

	public List<Habitacion> getHabitaciones() {
		return habitaciones;
	}

	public void setHabitaciones(List<Habitacion> habitaciones) {
		this.habitaciones = habitaciones;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Hotel)) {
			return false;
		}
		Hotel other = (Hotel) o;
		return id != null && id.equals(other.id);
	}

	@Override
	public int hashCode() {
		return id == null ? 0 : id.hashCode();
	}
}
