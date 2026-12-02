package es.unican.ps.uchoteles.dominio;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/** Reserva de habitaciones. El importe se almacena (no se deriva) porque el precio de las habitaciones puede cambiar. */
public class Reserva implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long id;
	private LocalDate fechaEntrada;
	private LocalDate fechaSalida;
	private double importe;
	private Hotel hotel;
	private List<ReservaTipoHabitacion> lineas;
	private DatosCliente cliente;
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
