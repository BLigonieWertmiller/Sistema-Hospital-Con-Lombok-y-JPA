package org.example.entidades;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "hospitales")
@Getter
@ToString(exclude = {"departamentos", "pacientes"})
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Hospital implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String nombre;

    @Column(nullable = false, length = 300)
    private String direccion;

    @Column(nullable = false, length = 20)
    private String telefono;

    @OneToMany(mappedBy = "hospital", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Departamento> departamentos = new ArrayList<>();

    @OneToMany(mappedBy = "hospital", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Paciente> pacientes = new ArrayList<>();

    private Hospital(HospitalBuilder builder) {
        this.departamentos = new ArrayList<>();
        this.pacientes = new ArrayList<>();

        this.nombre = validarString(builder.nombre, "El nombre del hospital no puede ser ni nulo ni vacio");
        this.direccion = validarString(builder.direccion, "La direccion del hospital no puede ser ni nula ni vacioa");
        this.telefono = validarString(builder.telefono, "El telefono del hospital no puede ser ni nulo ni vacio");

    }

    public static class HospitalBuilder {
        private String nombre;
        private String direccion;
        private String telefono;

        public HospitalBuilder nombre(String nombre) {
            this.nombre = nombre;
            return this;
        }

        public HospitalBuilder direccion(String direccion) {
            this.direccion = direccion;
            return this;
        }

        public HospitalBuilder telefono(String telefono) {
            this.telefono = telefono;
            return this;
        }

        public Hospital build() {
            return new Hospital(this);
        }


    }

    public static HospitalBuilder builder() {
        return new HospitalBuilder();
    }
    public void agregarDepartamento(Departamento departamento) {
            if (departamento != null && !departamentos.contains(departamento)) {
                departamentos.add(departamento);
                departamento.setHospital(this);
            }
    }

    public void agregarPaciente(Paciente paciente) {
            if (paciente != null && !pacientes.contains(paciente)) {
                pacientes.add(paciente);
                paciente.setHospital(this);
            }
    }

    public List<Departamento> getDepartamentos() { return Collections.unmodifiableList(departamentos);}
    public  List<Paciente> getPacientes() { return Collections.unmodifiableList(pacientes);}

    List<Departamento> getInternalDepartamentos() { return departamentos;}
    List<Paciente> getInternalPacientes(){ return pacientes;}

    private String validarString(String valor, String mensajeError) {

            Objects.requireNonNull(valor, mensajeError);
            if (valor.trim().isEmpty()) {
                throw new IllegalArgumentException(mensajeError);
            }
            return valor;
    }

}
