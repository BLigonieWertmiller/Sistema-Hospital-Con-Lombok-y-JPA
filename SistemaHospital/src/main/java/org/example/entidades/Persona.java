package org.example.entidades;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.MappedSuperclass;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

@Getter
@ToString
@SuperBuilder
@NoArgsConstructor (access = AccessLevel.PROTECTED)
@MappedSuperclass
public abstract class Persona implements Serializable {
    @Column(nullable = false, length = 100)
    protected String nombre;

    @Column(nullable = false, length = 100)
    private String apellido;

    @Column(nullable = false, unique = true, length = 8)
    protected String dni;

    @Column(nullable = false, name = "fecha_de_nacimiento")
    private LocalDate fechaNacimiento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "tipo_de_sangre", length = 15)
    protected TipoSangre tipoSangre;

    protected Persona(PersonaBuilder<?, ?> builder) {
        this.nombre = validarString(builder.nombre, "El nombre no puede ser ni nulo ni vacio");
        this.apellido = validarString(builder.apellido, "El apellido no puede ser ni nulo ni vacio");
        this.dni = validarDni(builder.dni);
        this.fechaNacimiento = Objects.requireNonNull(builder.fechaNacimiento, "La fecha de nacimiento no puede ser nula");
        this.tipoSangre = Objects.requireNonNull(builder.tipoSangre, "El tipo de sangre no puede ser nulo");

    }

    public String getNombreCompleto() { return nombre + " "+ apellido;}

    public int getEdad(){ return LocalDate.now().getYear() - fechaNacimiento.getYear();}

    private String validarString(String valor, String mensajeError) {
        Objects.requireNonNull(valor, mensajeError);
        if (valor.trim().isEmpty()) {
            throw new IllegalArgumentException(mensajeError);
        }
        return valor;
    }

    private String validarDni(String dni){
        Objects.requireNonNull(dni, "El DNI no puede ser nulo");
        if (!dni.matches("\\d{7,8}")){
            throw new IllegalArgumentException("El DNI debe tener 7 u 8 digitos");
        }
        return dni;
    }

}
