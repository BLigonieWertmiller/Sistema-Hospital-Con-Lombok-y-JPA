package org.example;
import jakarta.persistence.*;
import org.example.entidades.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        System.out.println("===== Sistema de Gestion de Hospital con JPA =====\n");
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("hospital-persistence-unit");
        EntityManager em = emf.createEntityManager();

        try {
            inicializarYPersistirDatos(em);
            consultarYMostrarDatos(em);
            actualizarEstadoCitas(em);
            mostrarEstadisticas(em);

            System.out.println("\n===== Sistema Ejecutado Con Exito =====");

        } catch (Exception e) {
            System.err.println("Error en el sistema: " + e.getMessage());
            e.printStackTrace();
        } finally {
            em.close();
            emf.close();
        }

    }

    private static void inicializarYPersistirDatos(EntityManager em) {
        System.out.println("Inicializando y persistiendo datos del hospital...\n");
        em.getTransaction().begin();

        try {
            Hospital hospital = Hospital.builder()
                    .nombre("Hospital Perrupato")
                    .direccion("Ruta Provincial 50 y Abdala")
                    .telefono("02634420158")
                    .build();

            Departamento cardiologia = Departamento.builder()
                    .nombre("Cardiologia")
                    .especialidad(EspecialidadMedica.CARDIOLOGIA)
                    .build();
            Departamento pediatria = Departamento.builder()
                    .nombre("Pediatría")
                    .especialidad(EspecialidadMedica.PEDIATRIA)
                    .build();

            Departamento traumatologia = Departamento.builder()
                    .nombre("Traumatología")
                    .especialidad(EspecialidadMedica.TRAUMATOLOGIA)
                    .build();

            hospital.agregarDepartamento(cardiologia);
            hospital.agregarDepartamento(pediatria);
            hospital.agregarDepartamento(traumatologia);

            Sala salaCard1 = Sala.builder()
                    .numero("CARD-1")
                    .tipo("Consultorio")
                    .departamento(cardiologia)
                    .build();

            Sala salaCard10 = Sala.builder()
                    .numero("CARD-10")
                    .tipo("Quirófano")
                    .departamento(cardiologia)
                    .build();

            Sala salaPed1 = Sala.builder()
                    .numero("PED-1")
                    .tipo("Consultorio")
                    .departamento(pediatria)
                    .build();
            Sala salaPed10 = Sala.builder()
                    .numero("PED-10")
                    .tipo("Emergencias")
                    .departamento(pediatria)
                    .build();

            Sala salaTrauma1 = Sala.builder()
                    .numero("TRAUMA-1")
                    .tipo("Emergencias")
                    .departamento(traumatologia)
                    .build();

            // Crear médicos
            Medico cardiologo = Medico.builder()
                    .nombre("Enrique")
                    .apellido("Paredes")
                    .dni("12345678")
                    .fechaNacimiento(LocalDate.of(1980, 7, 20))
                    .tipoSangre(TipoSangre.B_POSITIVO)
                    .numeroMatricula("MP-12345")
                    .especialidad(EspecialidadMedica.CARDIOLOGIA)
                    .build();

            Medico pediatra = Medico.builder()
                    .nombre("Martina")
                    .apellido("Martínez")
                    .dni("23456789")
                    .fechaNacimiento(LocalDate.of(1985, 10, 27))
                    .tipoSangre(TipoSangre.A_POSITIVO)
                    .numeroMatricula("MP-23456")
                    .especialidad(EspecialidadMedica.PEDIATRIA)
                    .build();

            Medico traumatologo = Medico.builder()
                    .nombre("German")
                    .apellido("Garcia")
                    .dni("34567890")
                    .fechaNacimiento(LocalDate.of(1998, 2, 12))
                    .tipoSangre(TipoSangre.B_NEGATIVO)
                    .numeroMatricula("MP-34567")
                    .especialidad(EspecialidadMedica.TRAUMATOLOGIA)
                    .build();

            // Asignar médicos a departamentos
            cardiologia.agregarMedico(cardiologo);
            pediatria.agregarMedico(pediatra);
            traumatologia.agregarMedico(traumatologo);

            // Crear pacientes
            Paciente pacienteCardiaco = Paciente.builder()
                    .nombre("Fernando")
                    .apellido("Rodriguez")
                    .dni("11111111")
                    .fechaNacimiento(LocalDate.of(1989, 12, 2))
                    .tipoSangre(TipoSangre.O_POSITIVO)
                    .telefono("011-1111-1111")
                    .direccion("Calle 123")
                    .build();

            Paciente pacientePediatrico = Paciente.builder()
                    .nombre("Laura")
                    .apellido("García")
                    .dni("22222222")
                    .fechaNacimiento(LocalDate.of(2012, 4, 13))
                    .tipoSangre(TipoSangre.O_NEGATIVO)
                    .telefono("011-2222-2222")
                    .direccion("9 de Julio 456")
                    .build();

            Paciente pacienteTraumatologico = Paciente.builder()
                    .nombre("Carina")
                    .apellido("Martinez")
                    .dni("33333333")
                    .fechaNacimiento(LocalDate.of(1978, 10, 6))
                    .tipoSangre(TipoSangre.AB_NEGATIVO)
                    .telefono("011-3333-3333")
                    .direccion("Belgrano 789")
                    .build();

            // Asignar pacientes al hospital
            hospital.agregarPaciente(pacienteCardiaco);
            hospital.agregarPaciente(pacientePediatrico);
            hospital.agregarPaciente(pacienteTraumatologico);

            // Usar las historias clínicas auto-generadas (creadas en el constructor de Paciente)
            HistoriaClinica historiaCardiaca = pacienteCardiaco.getHistoriaClinica();
            historiaCardiaca.agregarDiagnostico("Bloqueo en Arterias");
            historiaCardiaca.agregarTratamiento("MedicamentoX 10mg");
            historiaCardiaca.agregarAlergia("Penicilina");

            HistoriaClinica historiaPediatrica = pacientePediatrico.getHistoriaClinica();
            historiaPediatrica.agregarDiagnostico("Control pediátrico");
            historiaPediatrica.agregarTratamiento("Vacunas al día");

            HistoriaClinica historiaTraumatologica = pacienteTraumatologico.getHistoriaClinica();
            historiaTraumatologica.agregarDiagnostico("Fractura de femur");
            historiaTraumatologica.agregarTratamiento("Inmovilización y fisioterapia");
            historiaTraumatologica.agregarAlergia("Clonazepam");

            // Crear citas
            LocalDateTime fechaBase = LocalDateTime.now().plusDays(1);

            Cita citaCardiologica = Cita.builder()
                    .paciente(pacienteCardiaco)
                    .medico(cardiologo)
                    .sala(salaCard1)
                    .fechaHora(fechaBase.withHour(10).withMinute(0))
                    .costo(new BigDecimal("1500000.00"))
                    .estado(EstadoCita.PROGRAMADA)
                    .observaciones("Paciente con antecedentes de bloqueo")
                    .build();

            Cita citaPediatrica = Cita.builder()
                    .paciente(pacientePediatrico)
                    .medico(pediatra)
                    .sala(salaPed1)
                    .fechaHora(fechaBase.plusDays(1).withHour(14).withMinute(30))
                    .costo(new BigDecimal("80000.00"))
                    .estado(EstadoCita.PROGRAMADA)
                    .observaciones("Control de rutina + vacunas")
                    .build();

            Cita citaTraumatologica = Cita.builder()
                    .paciente(pacienteTraumatologico)
                    .medico(traumatologo)
                    .sala(salaTrauma1)
                    .fechaHora(fechaBase.plusDays(2).withHour(9).withMinute(15))
                    .costo(new BigDecimal("120000.00"))
                    .estado(EstadoCita.PROGRAMADA)
                    .observaciones("Seguimiento post-fractura")
                    .build();

            pacienteCardiaco.addCita(citaCardiologica);
            pacientePediatrico.addCita(citaPediatrica);
            pacienteTraumatologico.addCita(citaTraumatologica);

            cardiologo.addCita(citaCardiologica);
            pediatra.addCita(citaPediatrica);
            traumatologo.addCita(citaTraumatologica);

            salaCard1.addCita(citaCardiologica);
            salaPed1.addCita(citaPediatrica);
            salaTrauma1.addCita(citaTraumatologica);

            // Persistir todas las entidades (cascade hará el resto)
            em.persist(hospital);
            em.persist(salaCard1);
            em.persist(salaCard10);
            em.persist(salaPed1);
            em.persist(salaPed10);
            em.persist(salaTrauma1);
            em.persist(cardiologo);
            em.persist(pediatra);
            em.persist(traumatologo);
            em.persist(historiaCardiaca);
            em.persist(historiaPediatrica);
            em.persist(historiaTraumatologica);
            em.persist(citaCardiologica);
            em.persist(citaPediatrica);
            em.persist(citaTraumatologica);

            em.getTransaction().commit();

            System.out.println("✓ Datos inicializados y persistidos exitosamente\n");

        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        }
    }

    private static void consultarYMostrarDatos(EntityManager em) {
        System.out.println("===== CONSULTANDO DATOS PERSISTIDOS =====\n");

        // Consultar todos los hospitales
        TypedQuery<Hospital> queryHospitales = em.createQuery(
                "SELECT h FROM Hospital h", Hospital.class);
        List<Hospital> hospitales = queryHospitales.getResultList();

        for (Hospital hospital : hospitales) {
            System.out.println("Hospital: " + hospital.getNombre());
            System.out.println("Dirección: " + hospital.getDireccion());
            System.out.println("Teléfono: " + hospital.getTelefono());
            System.out.println("Departamentos: " + hospital.getDepartamentos().size());
            System.out.println("Pacientes: " + hospital.getPacientes().size());
            System.out.println();
        }

        // Consultar todos los médicos con sus especialidades
        TypedQuery<Medico> queryMedicos = em.createQuery(
                "SELECT m FROM Medico m", Medico.class);
        List<Medico> medicos = queryMedicos.getResultList();

        System.out.println("===== MÉDICOS REGISTRADOS =====");
        for (Medico medico : medicos) {
            System.out.println("Dr. " + medico.getNombreCompleto() +
                    " - " + medico.getEspecialidad().getDescripcion() +
                    " | Matrícula: " + medico.getMatricula().getNumero() +
                    " | DNI: " + medico.getDni());
        }
        System.out.println();

        // Consultar pacientes
        TypedQuery<Paciente> queryPacientes = em.createQuery(
                "SELECT p FROM Paciente p", Paciente.class);
        List<Paciente> pacientes = queryPacientes.getResultList();

        System.out.println("===== PACIENTES REGISTRADOS =====");
        for (Paciente paciente : pacientes) {
            System.out.println(paciente.getNombreCompleto() +
                    " | DNI: " + paciente.getDni() +
                    " | Edad: " + paciente.getEdad() + " años" +
                    " | Tipo sangre: " + paciente.getTipoSangre().getDescripcion());
        }
        System.out.println();

        // Consultar citas programadas
        TypedQuery<Cita> queryCitas = em.createQuery(
                "SELECT c FROM Cita c ORDER BY c.fechaHora", Cita.class);
        List<Cita> citas = queryCitas.getResultList();

        System.out.println("===== CITAS PROGRAMADAS =====");
        for (Cita cita : citas) {
            System.out.println("Fecha: " + cita.getFechaHora());
            System.out.println("  Paciente: " + cita.getPaciente().getNombreCompleto());
            System.out.println("  Médico: Dr. " + cita.getMedico().getNombreCompleto());
            System.out.println("  Sala: " + cita.getSala().getNumero());
            System.out.println("  Costo: $" + cita.getCosto());
            System.out.println("  Estado: " + cita.getEstado());
            System.out.println("  Observaciones: " + cita.getObservaciones());
            System.out.println();
        }
    }

    private static void actualizarEstadoCitas(EntityManager em) {
        System.out.println("===== ACTUALIZANDO ESTADOS DE CITAS =====\n");

        em.getTransaction().begin();

        try {
            // Buscar la primera cita y cambiar su estado
            TypedQuery<Cita> query = em.createQuery(
                    "SELECT c FROM Cita c ORDER BY c.fechaHora", Cita.class);
            query.setMaxResults(1);
            List<Cita> citas = query.getResultList();

            if (!citas.isEmpty()) {
                Cita cita = citas.get(0);
                cita.setEstado(EstadoCita.COMPLETADA);
                em.merge(cita);
                System.out.println("✓ Cita actualizada a estado COMPLETADA");
                System.out.println("  Paciente: " + cita.getPaciente().getNombreCompleto());
            }

            em.getTransaction().commit();
            System.out.println();

        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        }
    }

    private static void mostrarEstadisticas(EntityManager em) {
        System.out.println("===== ESTADISTICAS DEL SISTEMA =====\n");

        // Contar médicos por especialidad
        System.out.println("Médicos por especialidad:");
        for (EspecialidadMedica especialidad : EspecialidadMedica.values()) {
            Long count = em.createQuery(
                            "SELECT COUNT(m) FROM Medico m WHERE m.especialidad = :esp", Long.class)
                    .setParameter("esp", especialidad)
                    .getSingleResult();
            if (count > 0) {
                System.out.println("  " + especialidad.getDescripcion() + ": " + count);
            }
        }
        System.out.println();

        // Contar citas por estado
        System.out.println("Citas por estado:");
        for (EstadoCita estado : EstadoCita.values()) {
            Long count = em.createQuery(
                            "SELECT COUNT(c) FROM Cita c WHERE c.estado = :estado", Long.class)
                    .setParameter("estado", estado)
                    .getSingleResult();
            if (count > 0) {
                System.out.println("  " + estado + ": " + count);
            }
        }
        System.out.println();

        // Total de salas
        Long totalSalas = em.createQuery("SELECT COUNT(s) FROM Sala s", Long.class)
                .getSingleResult();
        System.out.println("Total de salas: " + totalSalas);

        // Total de pacientes
        Long totalPacientes = em.createQuery("SELECT COUNT(p) FROM Paciente p", Long.class)
                .getSingleResult();
        System.out.println("Total de pacientes: " + totalPacientes);

        System.out.println();
        }
    }

