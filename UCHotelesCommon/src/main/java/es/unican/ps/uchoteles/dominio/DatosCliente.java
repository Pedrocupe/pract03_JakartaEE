package es.unican.ps.uchoteles.dominio;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Cliente que realiza reservas. Se identifica por su dni. */
@Entity
@Table(name = "CLIENTES")
public class DatosCliente implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@Column(name = "DNI")
	private String dni;
	@Column(name = "NOMBRE")
	private String nombre;
	@Column(name = "APE1")
	private String primerApellido;
	@Column(name = "APE2")
	private String segundoApellido;
	@Column(name = "EMAIL")
	private String email;

	public DatosCliente() {
	}

	public DatosCliente(String dni, String nombre, String primerApellido, String segundoApellido, String email) {
		this.dni = dni;
		this.nombre = nombre;
		this.primerApellido = primerApellido;
		this.segundoApellido = segundoApellido;
		this.email = email;
	}

	public String getDni() {
		return dni;
	}

	public void setDni(String dni) {
		this.dni = dni;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getPrimerApellido() {
		return primerApellido;
	}

	public void setPrimerApellido(String primerApellido) {
		this.primerApellido = primerApellido;
	}

	public String getSegundoApellido() {
		return segundoApellido;
	}

	public void setSegundoApellido(String segundoApellido) {
		this.segundoApellido = segundoApellido;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof DatosCliente)) {
			return false;
		}
		DatosCliente other = (DatosCliente) o;
		return dni != null && dni.equals(other.dni);
	}

	@Override
	public int hashCode() {
		return dni == null ? 0 : dni.hashCode();
	}
}
