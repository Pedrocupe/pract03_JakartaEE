package es.unican.ps.uchoteles.web;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import es.unican.ps.uchoteles.dominio.DatosCliente;
import es.unican.ps.uchoteles.dominio.DatosPago;
import es.unican.ps.uchoteles.dominio.Habitacion;
import es.unican.ps.uchoteles.dominio.Hotel;
import es.unican.ps.uchoteles.dominio.Reserva;
import es.unican.ps.uchoteles.dominio.ReservaTipoHabitacion;
import es.unican.ps.uchoteles.dominio.TipoHabitacion;
import es.unican.ps.uchoteles.dominio.TipoTarjeta;
import es.unican.ps.uchoteles.excepciones.ErrorAccesoDatosException;
import es.unican.ps.uchoteles.excepciones.FechasInvalidasException;
import es.unican.ps.uchoteles.excepciones.HabitacionNoDisponibleException;
import es.unican.ps.uchoteles.negocio.IGestionBusquedaUsuario;
import es.unican.ps.uchoteles.negocio.IGestionReservasUsuario;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

/**
 * Backing bean del caso de uso Reservar. Es de sesion porque los datos se van acumulando a lo largo
 * de varias paginas (hotel, fechas, habitaciones, datos del cliente).
 */
@Named
@SessionScoped
public class ReservaBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private static final String ERROR_DATOS = "Error en acceso a datos";
	private static final String ERROR_FECHAS = "Fechas no válidas";

	@EJB
	private IGestionBusquedaUsuario gestionBusqueda;
	@EJB
	private IGestionReservasUsuario gestionReservas;

	// Pagina buscar.xhtml
	private String nombre;
	private String localidad;
	private String fechaEntrada;
	private String fechaSalida;
	private List<Hotel> hoteles = new ArrayList<Hotel>();

	// Pagina disponibilidad.xhtml
	private Hotel hotelSeleccionado;
	private LocalDate entrada;
	private LocalDate salida;
	private List<LineaDisponible> lineas = new ArrayList<LineaDisponible>();
	private double importe;

	// Pagina datosCliente.xhtml
	private String nombreCliente;
	private String primerApellido;
	private String segundoApellido;
	private String dni;
	private String email;
	private TipoTarjeta tipoTarjeta;
	private String numTarjeta;
	private String cvc;
	private Integer mesCaducidad;
	private Integer anhoCaducidad;

	// Pagina confirmacion.xhtml
	private Long idReserva;

	public ReservaBean() {
	}

	// ---------- Metodos de accion ----------

	public String buscarPorNombre() {
		hoteles = new ArrayList<Hotel>();
		try {
			Hotel hotel = gestionBusqueda.buscarHotelPorNombre(nombre);
			if (hotel == null) {
				error("Hotel no encontrado");
			} else {
				hoteles.add(hotel);
			}
		} catch (ErrorAccesoDatosException e) {
			error(ERROR_DATOS);
		}
		return "buscar.xhtml";
	}

	public String buscarPorLocalidad() {
		hoteles = new ArrayList<Hotel>();
		try {
			hoteles = gestionBusqueda.buscarHotelesPorLocalidad(localidad);
			if (hoteles.isEmpty()) {
				error("No existen hoteles para esa localidad");
			}
		} catch (ErrorAccesoDatosException e) {
			error(ERROR_DATOS);
		}
		return "buscar.xhtml";
	}

	public String consultarDisponibilidad(Hotel hotel) {
		if (fechaEntrada == null || fechaSalida == null) {
			error(ERROR_FECHAS);
			return "buscar.xhtml";
		}
		try {
			LocalDate fechaIn = LocalDate.parse(fechaEntrada);
			LocalDate fechaOut = LocalDate.parse(fechaSalida);
			Map<Habitacion, Integer> libres = gestionReservas.consultarDisponibilidad(hotel.getId(), fechaIn,
					fechaOut);
			if (libres.isEmpty()) {
				error("No hay disponibilidad, pruebe otras fechas");
				return "buscar.xhtml";
			}
			hotelSeleccionado = hotel;
			entrada = fechaIn;
			salida = fechaOut;
			// Se ordenan los tipos como en el enumerado (individual, doble...)
			lineas = new ArrayList<LineaDisponible>();
			for (TipoHabitacion tipo : TipoHabitacion.values()) {
				for (Habitacion h : libres.keySet()) {
					if (h.getTipo() == tipo) {
						lineas.add(new LineaDisponible(h, libres.get(h)));
					}
				}
			}
			return "disponibilidad.xhtml";
		} catch (DateTimeParseException e) {
			error(ERROR_FECHAS);
		} catch (FechasInvalidasException e) {
			error(ERROR_FECHAS);
		} catch (ErrorAccesoDatosException e) {
			error(ERROR_DATOS);
		}
		return "buscar.xhtml";
	}

	public String reservar() {
		Map<TipoHabitacion, Integer> pedidas = new HashMap<TipoHabitacion, Integer>();
		for (LineaDisponible linea : lineas) {
			Integer num = linea.getNumHabitaciones();
			if (num != null && num > 0) {
				pedidas.put(linea.getHabitacion().getTipo(), num);
			}
		}
		if (pedidas.isEmpty()) {
			error("Debes indicar cuántas habitaciones quieres reservar");
			return "disponibilidad.xhtml";
		}
		try {
			importe = gestionReservas.bloquearHabitaciones(hotelSeleccionado.getId(), entrada, salida, pedidas);
			return "datosCliente.xhtml";
		} catch (HabitacionNoDisponibleException e) {
			error(e.getMessage());
		} catch (FechasInvalidasException e) {
			error(ERROR_FECHAS);
		} catch (ErrorAccesoDatosException e) {
			error(ERROR_DATOS);
		}
		return "disponibilidad.xhtml";
	}

	public String enviar() {
		List<ReservaTipoHabitacion> lineasReserva = new ArrayList<ReservaTipoHabitacion>();
		for (LineaDisponible linea : lineas) {
			Integer num = linea.getNumHabitaciones();
			if (num != null && num > 0) {
				lineasReserva.add(new ReservaTipoHabitacion(num, linea.getHabitacion()));
			}
		}
		DatosCliente cliente = new DatosCliente(dni, nombreCliente, primerApellido, segundoApellido, email);
		DatosPago pago = new DatosPago(numTarjeta, cvc, mesCaducidad, anhoCaducidad, tipoTarjeta);
		Reserva reserva = new Reserva(null, entrada, salida, importe, hotelSeleccionado, lineasReserva, cliente,
				pago);
		try {
			Reserva guardada = gestionReservas.reservar(reserva);
			idReserva = guardada.getId();
			return "confirmacion.xhtml";
		} catch (ErrorAccesoDatosException e) {
			error(ERROR_DATOS);
		}
		return "datosCliente.xhtml";
	}

	/** Deja el bean como nuevo para empezar otra reserva en la misma sesion. */
	public String nuevaReserva() {
		nombre = null;
		localidad = null;
		fechaEntrada = null;
		fechaSalida = null;
		hoteles = new ArrayList<Hotel>();
		hotelSeleccionado = null;
		lineas = new ArrayList<LineaDisponible>();
		importe = 0;
		nombreCliente = null;
		primerApellido = null;
		segundoApellido = null;
		dni = null;
		email = null;
		tipoTarjeta = null;
		numTarjeta = null;
		cvc = null;
		mesCaducidad = null;
		anhoCaducidad = null;
		idReserva = null;
		return "buscar.xhtml";
	}

	private void error(String texto) {
		FacesContext.getCurrentInstance().addMessage(null,
				new FacesMessage(FacesMessage.SEVERITY_ERROR, texto, texto));
	}

	// ---------- Getters y setters (los usan los Facelets) ----------

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getLocalidad() {
		return localidad;
	}

	public void setLocalidad(String localidad) {
		this.localidad = localidad;
	}

	public String getFechaEntrada() {
		return fechaEntrada;
	}

	public void setFechaEntrada(String fechaEntrada) {
		this.fechaEntrada = fechaEntrada;
	}

	public String getFechaSalida() {
		return fechaSalida;
	}

	public void setFechaSalida(String fechaSalida) {
		this.fechaSalida = fechaSalida;
	}

	public List<Hotel> getHoteles() {
		return hoteles;
	}

	public Hotel getHotelSeleccionado() {
		return hotelSeleccionado;
	}

	public LocalDate getEntrada() {
		return entrada;
	}

	public LocalDate getSalida() {
		return salida;
	}

	public List<LineaDisponible> getLineas() {
		return lineas;
	}

	public double getImporte() {
		return importe;
	}

	public String getNombreCliente() {
		return nombreCliente;
	}

	public void setNombreCliente(String nombreCliente) {
		this.nombreCliente = nombreCliente;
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

	public String getDni() {
		return dni;
	}

	public void setDni(String dni) {
		this.dni = dni;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public TipoTarjeta getTipoTarjeta() {
		return tipoTarjeta;
	}

	public void setTipoTarjeta(TipoTarjeta tipoTarjeta) {
		this.tipoTarjeta = tipoTarjeta;
	}

	public String getNumTarjeta() {
		return numTarjeta;
	}

	public void setNumTarjeta(String numTarjeta) {
		this.numTarjeta = numTarjeta;
	}

	public String getCvc() {
		return cvc;
	}

	public void setCvc(String cvc) {
		this.cvc = cvc;
	}

	public Integer getMesCaducidad() {
		return mesCaducidad;
	}

	public void setMesCaducidad(Integer mesCaducidad) {
		this.mesCaducidad = mesCaducidad;
	}

	public Integer getAnhoCaducidad() {
		return anhoCaducidad;
	}

	public void setAnhoCaducidad(Integer anhoCaducidad) {
		this.anhoCaducidad = anhoCaducidad;
	}

	public Long getIdReserva() {
		return idReserva;
	}
}
