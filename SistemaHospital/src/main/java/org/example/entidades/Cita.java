package org.example.entidades;

import jakarta.persistence.*;
import lombok.*;
import org.example.servicios.CitaExcepcion;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

@Entity
@Table(name = "citas")
@Getter
@ToString(exclude = {"paciente", "medico", "sala"})
@NoArgsConstructor (access = AccessLevel.PROTECTED, force = true)
public class Cita implements Serializable{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "medico_id", nullable = false)
    private Medico medico;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "sala_id", nullable = false)
    private Sala sala;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal costo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Setter
    private EstadoCita estado;

    @Column(length = 10000)
    @Setter
    private String observaciones;

    private Cita(CitaBuilder builder){
        this.paciente = Objects.requireNonNull(builder.paciente, "El paciente debe existir");
        this.medico = Objects.requireNonNull(builder.medico, "El medico debe existir");
        this.sala = Objects.requireNonNull(builder.sala, "La sala debe existir");
        this.fechaHora = Objects.requireNonNull(builder.fechaHora, "La fecha y la hora no pueden ser nulos");
        this.costo = Objects.requireNonNull(builder.costo, "El costo no puede ser nulo");
        this.estado = builder.estado != null ? builder.estado : EstadoCita.PROGRAMADA;
        this.observaciones = builder.observaciones != null ? builder.observaciones : "";
    }

    public static class CitaBuilder {
        private Paciente paciente;
        private Medico medico;
        private Sala sala;
        private LocalDateTime fechaHora;
        private BigDecimal costo;
        private EstadoCita estado;
        private String observaciones;

        public CitaBuilder paciente (Paciente paciente){
            this.paciente = paciente;
            return this;
        }

        public CitaBuilder medico(Medico medico){
            this.medico = medico;
            return this;
        }

        public CitaBuilder sala(Sala sala){
            this.sala = sala;
            return this;
        }

        public CitaBuilder fechaHora(LocalDateTime fechaHora){
            this.fechaHora = fechaHora;
            return this;
        }

        public CitaBuilder costo(BigDecimal costo){
            this.costo = costo;
            return this;
        }

        public CitaBuilder estado(EstadoCita estado){
            this.estado = estado;
            return this;
        }

        public CitaBuilder observaciones(String observaciones){
            this.observaciones = observaciones;
            return this;
        }

        public Cita build(){return new Cita(this);}
    }

    public static CitaBuilder builder(){return new CitaBuilder();}

    public Medico getMedico(){return medico;}

    public Sala getSala(){return sala;}

    public LocalDateTime getFechaHora(){return fechaHora;}

    public BigDecimal getCosto(){return costo;}

    public EstadoCita getEstado() {return estado;}


    public String getObservaciones(){return observaciones;}



    public String toCsvString(){
        return String.format("%s,%s,%s,%s,%s,%s,%s",
                paciente.getDni(),
                medico.getDni(),
                sala.getNumero(),
                fechaHora.toString(),
                costo.toString(),
                estado.name(),
                observaciones.replaceAll(",",";"));
    }
    public static Cita fromCsvString(String csvString,
                                     Map<String, Paciente> pacientes,
                                     Map<String, Medico> medicos,
                                     Map<String, Sala> salas) throws CitaExcepcion{
        String[] values = csvString.split(",");
        if (values.length != 7) {
            throw new CitaExcepcion("El formato de CSV es invalido para Cita: " + csvString);
        }

        String dniPaciente = values[0];
        String dniMedico = values [1];
        String numeroSala = values [2];
        LocalDateTime fechaHora = LocalDateTime.parse(values[3]);
        BigDecimal costo = new BigDecimal(values[4]);
        EstadoCita estado = EstadoCita.valueOf(values[5]);
        String observaciones = values[6].replaceAll(";", ",");

        Paciente paciente = pacientes.get(dniPaciente);
        Medico medico = medicos.get(dniMedico);
        Sala sala = salas.get(numeroSala);

        if (paciente == null){
            throw new CitaExcepcion("El paciente no ha sido encontrado: " + dniPaciente);
        }
        if (medico == null){
            throw new CitaExcepcion("El medico no ha sido encontrado: " + dniMedico);
        }
        if (sala == null){
            throw new CitaExcepcion("La sala no ha sido encontrada: " + numeroSala);
        }

        Cita cita = Cita.builder()
                .paciente(paciente)
                .medico(medico)
                .sala(sala)
                .fechaHora(fechaHora)
                .costo(costo)
                .estado(estado)
                .observaciones(observaciones)
                .build();

        return cita;
    }
    // Dentro de Cita.java
    public void cambiarEstado(EstadoCita nuevoEstado) throws CitaExcepcion {
        // Flujo Válido: PROGRAMADA -> EN_CURSO -> COMPLETADA
        //            PROGRAMADA -> CANCELADA
        //            PROGRAMADA -> NO_ASISTIO

        if (this.estado == nuevoEstado) {
            return; // No hacer nada si es el mismo estado
        }

        // Reglas de Transición
        if (this.estado == EstadoCita.PROGRAMADA) {
            if (nuevoEstado == EstadoCita.EN_CURSO || nuevoEstado == EstadoCita.CANCELADA || nuevoEstado == EstadoCita.NO_ASISTIO) {
                this.estado = nuevoEstado;
                return;
            }
        } else if (this.estado == EstadoCita.EN_CURSO) {
            if (nuevoEstado == EstadoCita.COMPLETADA) {
                this.estado = nuevoEstado;
                return;
            }
        }

        // Si llega aquí, la transición es inválida
        throw new CitaExcepcion("Transición de estado inválida: de " + this.estado + " a " + nuevoEstado);
    }
}
