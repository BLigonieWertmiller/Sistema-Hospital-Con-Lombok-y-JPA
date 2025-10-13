package org.example.entidades;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
@Getter
@ToString
@NoArgsConstructor (access = AccessLevel.PROTECTED)

public class Matricula implements Serializable{

    @Column(name = "numero_matricula", nullable = false, unique = true, length = 20)
    private String numero;

    public Matricula(String numero) { this.numero = validarMatricula(numero);}

    private String validarMatricula(String numero) {

        Objects.requireNonNull(numero, "El numero de la matricula no puede ser nulo");
        if (!numero.matches("MP-\\d{4,6}")) {
            throw new IllegalArgumentException("Formato de matricula invalido. Debe tener el formato tal que MP-12345");

        }
        return numero;
    }


}
