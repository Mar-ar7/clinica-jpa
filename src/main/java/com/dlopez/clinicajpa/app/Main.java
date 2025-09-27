package com.dlopez.clinicajpa.app;

import com.dlopez.clinicajpa.model.*;
import com.dlopez.clinicajpa.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static void main(String[] args) {
        EntityManager em = JPAUtil.getEntityManager();
        int opcion;

        do {
            System.out.println("\n=== Menú Clínica ===");
            System.out.println("1. Registrar paciente");
            System.out.println("2. Crear/editar historial médico");
            System.out.println("3. Registrar médico");
            System.out.println("4. Agendar cita");
            System.out.println("5. Cambiar estado de cita");
            System.out.println("6. Consultas");
            System.out.println("7. Eliminar");
            System.out.println("8. Semilla de datos");
            System.out.println("9. Salir");
            System.out.print("Seleccione una opción: ");

            opcion = Integer.parseInt(sc.nextLine());

            switch (opcion) {
                case 1 -> registrarPaciente(em);
                case 2 -> editarHistorial(em);
                case 3 -> registrarMedico(em);
                case 4 -> agendarCita(em);
                case 5 -> cambiarEstadoCita(em);
                case 6 -> consultas(em);
                case 7 -> eliminar(em);
                case 8 -> semillaDatos(em);
                case 9 -> System.out.println("Saliendo...");
                default -> System.out.println("Opción no válida");
            }

        } while (opcion != 9);

        em.close();
        JPAUtil.close();
    }

    private static void registrarPaciente(EntityManager em) {
        System.out.println("\n=== Registrar paciente ===");

        System.out.print("Nombre: ");
        String nombre = sc.nextLine();

        System.out.print("DPI: ");
        String dpi = sc.nextLine();

        System.out.print("Fecha de nacimiento (dd/MM/yyyy): ");
        String fechaStr = sc.nextLine();
        LocalDate fechaNacimiento = LocalDate.parse(fechaStr, dateFormatter);

        System.out.print("Teléfono: ");
        String telefono = sc.nextLine();

        System.out.print("Email: ");
        String email = sc.nextLine();

        Paciente paciente = new Paciente();
        paciente.setNombre(nombre);
        paciente.setDpi(dpi);
        paciente.setFechaNacimiento(fechaNacimiento);
        paciente.setTelefono(telefono);
        paciente.setEmail(email);

        em.getTransaction().begin();
        em.persist(paciente);
        em.getTransaction().commit();

        System.out.println("✅ Paciente registrado con ID: " + paciente.getId());
    }

    private static void editarHistorial(EntityManager em) {
        System.out.println("\n=== Crear/Editar Historial Médico ===");

        List<Paciente> pacientes = em.createQuery("SELECT p FROM Paciente p", Paciente.class).getResultList();
        if (pacientes.isEmpty()) { System.out.println("No hay pacientes registrados."); return; }

        System.out.println("ID - Nombre");
        pacientes.forEach(p -> System.out.println(p.getId() + " - " + p.getNombre()));
        System.out.print("Ingrese ID de paciente: ");
        Long id = Long.parseLong(sc.nextLine());

        Paciente paciente = em.find(Paciente.class, id);
        if (paciente == null) { System.out.println("Paciente no encontrado."); return; }

        HistorialMedico historial = paciente.getHistorial();
        if (historial == null) {
            historial = new HistorialMedico();
            historial.setPaciente(paciente);
        }

        System.out.print("Alergias: ");
        historial.setAlergias(sc.nextLine());
        System.out.print("Antecedentes: ");
        historial.setAntecedentes(sc.nextLine());
        System.out.print("Observaciones: ");
        historial.setObservaciones(sc.nextLine());

        em.getTransaction().begin();
        em.persist(historial);
        em.getTransaction().commit();

        System.out.println("✅ Historial médico guardado.");
    }

    private static void registrarMedico(EntityManager em) {
        System.out.println("\n=== Registrar médico ===");

        System.out.print("Nombre: ");
        String nombre = sc.nextLine();

        System.out.print("Colegiado: ");
        String colegiado = sc.nextLine();

        // Elección numérica de especialidad
        System.out.println("Especialidades:");
        System.out.println("1. MEDICINA_GENERAL");
        System.out.println("2. PEDIATRIA");
        System.out.println("3. CARDIOLOGIA");
        System.out.println("4. GINECOLOGIA");
        System.out.println("5. DERMATOLOGIA");
        System.out.print("Ingrese número de especialidad: ");
        int opcionEspecialidad = Integer.parseInt(sc.nextLine());

        Especialidad especialidad;
        switch(opcionEspecialidad) {
            case 1 -> especialidad = Especialidad.MEDICINA_GENERAL;
            case 2 -> especialidad = Especialidad.PEDIATRIA;
            case 3 -> especialidad = Especialidad.CARDIOLOGIA;
            case 4 -> especialidad = Especialidad.GINECOLOGIA;
            case 5 -> especialidad = Especialidad.DERMATOLOGIA;
            default -> {
                System.out.println("Opción inválida, usando MEDICINA_GENERAL por defecto.");
                especialidad = Especialidad.MEDICINA_GENERAL;
            }
        }

        System.out.print("Email: ");
        String email = sc.nextLine();

        Medico medico = new Medico();
        medico.setNombre(nombre);
        medico.setColegiado(colegiado);
        medico.setEspecialidad(especialidad);
        medico.setEmail(email);

        em.getTransaction().begin();
        em.persist(medico);
        em.getTransaction().commit();

        System.out.println("✅ Médico registrado con ID: " + medico.getId() + " y especialidad: " + medico.getEspecialidad());
    }

    private static void agendarCita(EntityManager em) {
        System.out.println("\n=== Agendar cita ===");

        List<Paciente> pacientes = em.createQuery("SELECT p FROM Paciente p", Paciente.class).getResultList();
        if (pacientes.isEmpty()) { System.out.println("No hay pacientes."); return; }

        System.out.println("Pacientes:");
        pacientes.forEach(p -> System.out.println(p.getId() + " - " + p.getNombre()));
        System.out.print("Ingrese ID de paciente: ");
        Long pacienteId = Long.parseLong(sc.nextLine());
        Paciente paciente = em.find(Paciente.class, pacienteId);
        if (paciente == null) { System.out.println("Paciente no encontrado."); return; }

        List<Medico> medicos = em.createQuery("SELECT m FROM Medico m", Medico.class).getResultList();
        if (medicos.isEmpty()) { System.out.println("No hay médicos."); return; }

        System.out.println("Médicos:");
        medicos.forEach(m -> System.out.println(m.getId() + " - " + m.getNombre()));
        System.out.print("Ingrese ID de médico: ");
        Long medicoId = Long.parseLong(sc.nextLine());
        Medico medico = em.find(Medico.class, medicoId);
        if (medico == null) { System.out.println("Médico no encontrado."); return; }

        DateTimeFormatter formatterCita = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        LocalDateTime fechaHora;
        while (true) {
            try {
                System.out.print("Fecha y hora (dd/MM/yyyy HH:mm, ej: 27/09/2025 10:00): ");
                String fechaInput = sc.nextLine();
                fechaHora = LocalDateTime.parse(fechaInput, formatterCita);

                if (fechaHora.isBefore(LocalDateTime.now())) {
                    System.out.println("❌ La fecha no puede estar en el pasado. Intente de nuevo.");
                    continue;
                }

                // Validar que el médico no tenga otra cita a esa hora
                long count = em.createQuery(
                                "SELECT COUNT(c) FROM Cita c WHERE c.medico.id = :medicoId AND c.fechaHora = :fh", Long.class)
                        .setParameter("medicoId", medico.getId())
                        .setParameter("fh", fechaHora)
                        .getSingleResult();

                if (count > 0) {
                    System.out.println("❌ El médico ya tiene otra cita a esa hora. Intente otra fecha/hora.");
                    continue;
                }

                break; // fecha válida
            } catch (Exception e) {
                System.out.println("❌ Formato inválido. Use dd/MM/yyyy HH:mm");
            }
        }

        System.out.print("Motivo: ");
        String motivo = sc.nextLine();

        Cita cita = new Cita();
        cita.setPaciente(paciente);
        cita.setMedico(medico);
        cita.setFechaHora(fechaHora);
        cita.setMotivo(motivo);
        cita.setEstado(EstadoCita.PROGRAMADA);

        em.getTransaction().begin();
        em.persist(cita);
        em.getTransaction().commit();

        System.out.println("✅ Cita agendada con ID: " + cita.getId());
    }

    private static void cambiarEstadoCita(EntityManager em) {
        System.out.println("\n=== Cambiar estado de cita ===");

        List<Cita> citas = em.createQuery("SELECT c FROM Cita c", Cita.class).getResultList();
        if (citas.isEmpty()) { System.out.println("No hay citas."); return; }

        citas.forEach(c -> System.out.println(c.getId() + " - " + c.getPaciente().getNombre() + " - " + c.getEstado()));

        System.out.println("Opciones de estado:");
        System.out.println("1. PROGRAMADA");
        System.out.println("2. ATENDIDA");
        System.out.println("3. CANCELADA");
        System.out.print("Ingrese ID de cita: ");
        Long id = Long.parseLong(sc.nextLine());
        Cita cita = em.find(Cita.class, id);
        if (cita == null) { System.out.println("Cita no encontrada."); return; }

        System.out.print("Ingrese número de nuevo estado: ");
        int estadoNum = Integer.parseInt(sc.nextLine());
        switch(estadoNum) {
            case 1 -> cita.setEstado(EstadoCita.PROGRAMADA);
            case 2 -> cita.setEstado(EstadoCita.ATENDIDA);
            case 3 -> cita.setEstado(EstadoCita.CANCELADA);
            default -> System.out.println("Estado inválido, no se cambió.");
        }

        em.getTransaction().begin();
        em.merge(cita);
        em.getTransaction().commit();

        System.out.println("✅ Estado actualizado.");
    }

    private static void consultas(EntityManager em) {
        System.out.println("\n=== Consultas ===");
        System.out.println("1. Listar pacientes con sus citas");
        System.out.println("2. Listar médicos con próximas citas");
        System.out.println("3. Buscar citas por rango de fechas");
        System.out.println("4. Ver historial médico de un paciente");
        System.out.print("Seleccione opción: ");
        int op = Integer.parseInt(sc.nextLine());

        switch (op) {
            case 1 -> {
                List<Paciente> pacientes = em.createQuery("SELECT p FROM Paciente p", Paciente.class).getResultList();
                pacientes.forEach(p -> {
                    System.out.println(p.getId() + " - " + p.getNombre());
                    p.getCitas().forEach(c -> System.out.println("   Cita: " + c.getFechaHora() + " con " + c.getMedico().getNombre()));
                });
            }
            case 4 -> {
                List<Paciente> pacientes = em.createQuery("SELECT p FROM Paciente p", Paciente.class).getResultList();
                pacientes.forEach(p -> System.out.println(p.getId() + " - " + p.getNombre()));
                System.out.print("Ingrese ID de paciente: ");
                Long id = Long.parseLong(sc.nextLine());
                Paciente paciente = em.find(Paciente.class, id);
                if (paciente != null && paciente.getHistorial() != null) {
                    HistorialMedico h = paciente.getHistorial();
                    System.out.println("Alergias: " + h.getAlergias());
                    System.out.println("Antecedentes: " + h.getAntecedentes());
                    System.out.println("Observaciones: " + h.getObservaciones());
                } else System.out.println("Historial no encontrado.");
            }
            default -> System.out.println("Opción no implementada aún");
        }
    }

    private static void eliminar(EntityManager em) {
        System.out.println("\n=== Eliminar ===");
        System.out.println("1. Eliminar cita");
        System.out.println("2. Eliminar paciente");
        System.out.print("Seleccione opción: ");
        int op = Integer.parseInt(sc.nextLine());

        switch (op) {
            case 2 -> {
                List<Paciente> pacientes = em.createQuery("SELECT p FROM Paciente p", Paciente.class).getResultList();
                pacientes.forEach(p -> System.out.println(p.getId() + " - " + p.getNombre()));
                System.out.print("Ingrese ID de paciente: ");
                Long id = Long.parseLong(sc.nextLine());
                Paciente paciente = em.find(Paciente.class, id);
                if (paciente != null) {
                    em.getTransaction().begin();
                    em.remove(paciente);
                    em.getTransaction().commit();
                    System.out.println("✅ Paciente eliminado.");
                } else System.out.println("Paciente no encontrado.");
            }
            default -> System.out.println("Opción no implementada aún");
        }
    }

    private static void semillaDatos(EntityManager em) {
        System.out.println("\n=== Semilla de datos ===");

        String[] nombres = {"Juan", "Ana", "Carlos", "Maria", "Luis", "Sofia", "Pedro", "Camila"};
        String[] apellidos = {"Perez", "Lopez", "Garcia", "Martinez", "Diaz", "Ramirez", "Vargas", "Flores"};
        String[] motivosCita = {"Dolor de cabeza", "Chequeo general", "Dolor de muñeca", "Fiebre", "Control pediátrico"};

        em.getTransaction().begin();

        // Crear médicos
        Medico[] medicos = new Medico[3];
        for (int i = 0; i < medicos.length; i++) {
            String nombre = nombres[(int) (Math.random() * nombres.length)] + " " + apellidos[(int) (Math.random() * apellidos.length)];
            String colegiado = String.valueOf(800000 + i);
            Especialidad especialidad = Especialidad.values()[i % Especialidad.values().length];
            Medico medico = new Medico();
            medico.setNombre(nombre);
            medico.setColegiado(colegiado);
            medico.setEspecialidad(especialidad);
            medico.setEmail(nombre.replace(" ", ".").toLowerCase() + "@clinica.com");
            em.persist(medico);
            medicos[i] = medico;
        }

        // Crear pacientes
        Paciente[] pacientes = new Paciente[5];
        for (int i = 0; i < pacientes.length; i++) {
            String nombre = nombres[(int) (Math.random() * nombres.length)] + " " + apellidos[(int) (Math.random() * apellidos.length)];
            String dpi = "25489967" + (100 + i);
            LocalDate fechaNacimiento = LocalDate.of(1980 + i, (i % 12) + 1, (i % 28) + 1);
            Paciente paciente = new Paciente();
            paciente.setNombre(nombre);
            paciente.setDpi(dpi);
            paciente.setFechaNacimiento(fechaNacimiento);
            paciente.setTelefono("555-1234" + i);
            paciente.setEmail(nombre.replace(" ", ".").toLowerCase() + "@gmail.com");

            // Crear historial médico
            HistorialMedico historial = new HistorialMedico();
            historial.setPaciente(paciente);
            historial.setAlergias("Ninguna");
            historial.setAntecedentes("Sin antecedentes");
            historial.setObservaciones("Observaciones iniciales");
            paciente.setHistorial(historial);

            em.persist(paciente);
            em.persist(historial);
            pacientes[i] = paciente;
        }

        // Crear citas aleatorias
        for (int i = 0; i < 7; i++) {
            Paciente paciente = pacientes[(int) (Math.random() * pacientes.length)];
            Medico medico = medicos[(int) (Math.random() * medicos.length)];
            LocalDateTime fechaHora = LocalDateTime.now().plusDays((int) (Math.random() * 30)).withHour(9 + (int)(Math.random() * 8)).withMinute(0);
            String motivo = motivosCita[(int) (Math.random() * motivosCita.length)];

            // Validar que el médico no tenga otra cita a esa hora
            long count = em.createQuery(
                            "SELECT COUNT(c) FROM Cita c WHERE c.medico.id = :medicoId AND c.fechaHora = :fh", Long.class)
                    .setParameter("medicoId", medico.getId())
                    .setParameter("fh", fechaHora)
                    .getSingleResult();
            if (count > 0) continue; // saltar si hay conflicto

            Cita cita = new Cita();
            cita.setPaciente(paciente);
            cita.setMedico(medico);
            cita.setFechaHora(fechaHora);
            cita.setMotivo(motivo);
            cita.setEstado(EstadoCita.PROGRAMADA);
            em.persist(cita);
        }

        em.getTransaction().commit();
        System.out.println("✅ Semilla de datos cargada correctamente.");
    }
}
