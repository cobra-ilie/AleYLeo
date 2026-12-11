package cl.aleyleo.backend.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

// Tabla actividad: registro de TODO lo que se hace en la app (quién, qué, cuándo).
@Entity
@Table(name = "actividad")
public class Actividad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Correo de quien hizo la acción (o el correo que se intentó usar, en un login fallido)
    @Column(nullable = false, length = 120)
    private String correo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private Accion accion;

    @Column(length = 300)
    private String detalle;

    @Column(nullable = false)
    private LocalDateTime fecha;

    public Actividad() {
    }

    public Actividad(String correo, Accion accion, String detalle, LocalDateTime fecha) {
        this.correo = correo;
        this.accion = accion;
        this.detalle = detalle;
        this.fecha = fecha;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public Accion getAccion() { return accion; }
    public void setAccion(Accion accion) { this.accion = accion; }

    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

}
