package org.example;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Scanner;

public class Ejercicio2 {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try (SessionFactory factory = Conexion.crearFactory("Colegio", Alumno.class, Cambio.class)) {

            List<Cambio> cambios;
            try (Session session = factory.openSession()) {
                cambios = session.createQuery("from Cambio order by id", Cambio.class).list();
            }

            for (Cambio cambio : cambios) {
                procesar(factory, cambio);
            }

            try (Session session = factory.openSession()) {
                session.createQuery("from Alumno order by id", Alumno.class)
                        .list()
                        .forEach(System.out::println);
            }
        }
    }

    static void procesar(SessionFactory factory, Cambio cambio) {
        try (Session session = factory.openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                Alumno alumno = session.get(Alumno.class, cambio.matricula);
                String mensaje = null;
                if (alumno == null) {
                    System.out.println("El alumno con matrícula " + cambio.matricula + " no existe");
                    if (pedir("¿Desea darlo de alta? (s/n): ").equalsIgnoreCase("s")) {
                        Alumno nuevo = new Alumno();
                        nuevo.id = cambio.matricula;
                        nuevo.nombre = pedir("Nombre: ");
                        nuevo.apellido = pedir("Apellido: ");
                        nuevo.nota = Integer.parseInt(pedir("Nota: "));
                        session.persist(nuevo);
                        mensaje = "Alta realizada. Matrícula: " + cambio.matricula;
                    }
                } else if (cambio.tipo.equals("BJ")) {
                    session.remove(alumno);
                    mensaje = "Baja realizada. Matrícula: " + cambio.matricula;
                } else if (cambio.tipo.equals("MD")) {
                    alumno.nota += cambio.incremento;
                    mensaje = "Nota modificada. Matrícula: " + cambio.matricula;
                }
                tx.commit();
                if (mensaje != null) {
                    System.out.println(mensaje);
                }
            } catch (Exception e) {
                tx.rollback();
                System.out.println("Error con la matrícula " + cambio.matricula + ": " + e.getMessage());
            }
        }
    }

    static String pedir(String mensaje) {
        System.out.print(mensaje);
        return sc.nextLine();
    }

    @Entity(name = "Alumno")
    @Table(name = "Alumnos")
    static class Alumno {
        @Id
        private Integer id;
        private String nombre;
        private String apellido;
        private Integer nota;

        @Override
        public String toString() {
            return id + " - " + nombre + " " + apellido + " - " + nota;
        }
    }

    @Entity(name = "Cambio")
    @Table(name = "Cambios")
    static class Cambio {
        @Id
        private Integer id;
        private String tipo;
        private Integer matricula;
        private Integer incremento;
    }
}