package es.unican.ps.uchoteles.dominio;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/** Reserva de habitaciones. El importe se almacena (no se deriva) porque el precio de las habitaciones puede cambiar. */
@Entity
@Table(name = "RESERVAS")
public class Reserva implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID")
	private Long id;
	@Column(name = "FENTRADA")
	private LocalDate fechaEntrada;
	@Column(name = "FSALIDA")
	private LocalDate fechaSalida;
	@Column(name = "IMPORTE")
	private double importe;
	@ManyToOne
	@JoinColumn(name = "Hotel_FK")
	private Hotel hotel;
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "Reserva_FK")
	private List<ReservaTipoHabitacion> lineas;
	@ManyToOne
	@JoinColumn(name = "Cliente_FK")
	private DatosCliente cliente;
	@Embedded
	private DatosPago datosPago;

	public Reserva() {
	}

	public Reserva(Long id, LocalDate fechaEntrada, LocalDate fechaSalida, double importe, Hotel hotel, List<ReservaTipoHabitacion> lineas, DatosCliente cliente, DatosPago datosPago) {
		this.id = id;
		this.fechaEntrada = fechaEntrada;
		this.fechaSalida = fechaSalida;
		this.importe = importe;
		this.hotel = hotel;
		this.lineas = lineas;
		this.cliente = cliente;
		this.datosPago = datosPago;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public LocalDate getFechaEntrada() {
		return fechaEntrada;
	}

	public void setFechaEntrada(LocalDate fechaEntrada) {
		this.fechaEntrada = fechaEntrada;
	}

	public LocalDate getFechaSalida() {
		return fechaSalida;
	}

	public void setFechaSalida(LocalDate fechaSalida) {
		this.fechaSalida = fechaSalida;
	}

	public double getImporte() {
		return importe;
	}

	public void setImporte(double importe) {
		this.importe = importe;
	}

	public Hotel getHotel() {
		return hotel;
	}

	public void setHotel(Hotel hotel) {
		this.hotel = hotel;
	}

	public List<ReservaTipoHabitacion> getLineas() {
		return lineas;
	}

	public void setLineas(List<ReservaTipoHabitacion> lineas) {
		this.lineas = lineas;
	}

	public DatosCliente getCliente() {
		return cliente;
	}

	public void setCliente(DatosCliente cliente) {
		this.cliente = cliente;
	}

	public DatosPago getDatosPago() {
		return datosPago;
	}

	public void setDatosPago(DatosPago datosPago) {
		this.datosPago = datosPago;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Reserva)) {
			return false;
		}
		Reserva other = (Reserva) o;
		return id != null && id.equals(other.id);
	}

	@Override
	public int hashCode() {
		return id == null ? 0 : id.hashCode();
	}
}
