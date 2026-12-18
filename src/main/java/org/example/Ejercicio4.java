package org.example;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Ejercicio4 {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try (SessionFactory factory = Conexion.crearFactory("aseguradora", Seguro.class, AsistenciaMedica.class)) {
            int opcion;
            do {
                System.out.println("1. Alta de asistencia médica");
                System.out.println("2. Listado de asistencias de un seguro");
                System.out.println("3. Actualización del coste de una asistencia");
                System.out.println("4. Baja de una asistencia médica");
                System.out.println("5. Consultas");
                System.out.println("6. Salir");
                opcion = Integer.parseInt(sc.nextLine());
                try (Session session = factory.openSession()) {
                    Transaction tx = session.beginTransaction();
                    switch (opcion) {
                        case 1 -> alta(session);
                        case 2 -> listado(session);
                        case 3 -> actualizar(session);
                        case 4 -> baja(session);
                        case 5 -> consultas(session);
                    }
                    tx.commit();
                }
            } while (opcion != 6);
        }
    }

    static String pedir(String mensaje) {
        System.out.print(mensaje);
        return sc.nextLine();
    }

    static void alta(Session session) {
        AsistenciaMedica a = new AsistenciaMedica();
        a.fecha = LocalDate.parse(pedir("Fecha (AAAA-MM-DD): "));
        a.descripcion = pedir("Descripción: ");
        a.coste = Double.parseDouble(pedir("Coste: "));
        Seguro s = session.get(Seguro.class, Integer.parseInt(pedir("Id del seguro: ")));
        if (s == null) {
            System.out.println("El seguro no existe");
        } else {
            a.seguro = s;
            session.persist(a);
        }
    }

    static void listado(Session session) {
        Seguro s = session.get(Seguro.class, Integer.parseInt(pedir("Id del seguro: ")));
        if (s == null) {
            System.out.println("El seguro no existe");
        } else {
            s.asistencias.forEach(System.out::println);
        }
    }

    static void actualizar(Session session) {
        AsistenciaMedica a = session.get(AsistenciaMedica.class, Integer.parseInt(pedir("Id de la asistencia: ")));
        if (a == null) {
            System.out.println("La asistencia no existe");
        } else {
            a.coste = a.coste * 1.05;
        }
    }

    static void baja(Session session) {
        AsistenciaMedica a = session.get(AsistenciaMedica.class, Integer.parseInt(pedir("Id de la asistencia: ")));
        if (a == null) {
            System.out.println("La asistencia no existe");
        } else {
            session.remove(a);
        }
    }

    static void consultas(Session session) {
        System.out.println("1. Todos los seguros");
        System.out.println("2. NIF y nombre de los seguros");
        System.out.println("3. NIF de los seguros");
        System.out.println("4. NIF de Marcos Tortosa Oltra");
        System.out.println("5-6. Consulta grandesGastos");
        System.out.println("7. Asistencias entre 2.000 y 5.000 €");
        System.out.println("8. Suma de los importes");
        System.out.println("9. Importe medio");
        System.out.println("10. Número de seguros");
        System.out.println("11. Número de asistencias por seguro");
        System.out.println("12. Consulta SQL nativa");
        switch (Integer.parseInt(sc.nextLine())) {
            case 1 -> session.createQuery("from Seguro", Seguro.class)
                    .list()
                    .forEach(System.out::println);
            case 2 -> {
                List<Object[]> filas = session.createQuery("select s.nif, s.nombre from Seguro s", Object[].class).list();
                filas.forEach(fila -> System.out.println(Arrays.toString(fila)));
            }
            case 3 -> session.createQuery("select s.nif from Seguro s", String.class)
                    .list()
                    .forEach(System.out::println);
            case 4 -> System.out.println(session.createQuery(
                            "select s.nif from Seguro s where s.nombre = :nombre and s.apellido1 = :apellido1 and s.apellido2 = :apellido2", String.class)
                    .setParameter("nombre", "Marcos")
                    .setParameter("apellido1", "Tortosa")
                    .setParameter("apellido2", "Oltra")
                    .uniqueResult());
            case 5, 6 -> session.createNamedQuery("grandesGastos", AsistenciaMedica.class)
                    .list()
                    .forEach(a -> System.out.println(a.idAsistencia));
            case 7 -> session.createQuery(
                            "select a.idAsistencia from AsistenciaMedica a where a.coste between ?1 and ?2", Integer.class)
                    .setParameter(1, 2000.0)
                    .setParameter(2, 5000.0)
                    .list()
                    .forEach(System.out::println);
            case 8 -> System.out.println(session.createQuery("select sum(a.coste) from AsistenciaMedica a", Double.class)
                    .uniqueResult());
            case 9 -> System.out.println(session.createQuery("select avg(a.coste) from AsistenciaMedica a", Double.class)
                    .uniqueResult());
            case 10 -> System.out.println(session.createQuery("select count(s) from Seguro s", Long.class)
                    .uniqueResult());
            case 11 -> {
                List<Object[]> filas = session.createQuery(
                        "select s.idSeguro, count(a) from Seguro s left join s.asistencias a group by s.idSeguro", Object[].class).list();
                filas.forEach(fila -> System.out.println(Arrays.toString(fila)));
            }
            case 12 -> session.createNativeQuery("SELECT * FROM seguro", Seguro.class)
                    .list()
                    .forEach(System.out::println);
        }
    }

    @Entity(name = "Seguro")
    @Table(name = "seguro")
    static class Seguro {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Integer idSeguro;
        private String nif;
        private String nombre;
        private String apellido1;
        private String apellido2;
        private String sexo;
        private Integer edad;
        private Integer numHijos;
        private LocalDate fechaCreacion;
        @OneToMany(mappedBy = "seguro")
        private List<AsistenciaMedica> asistencias;

        @Override
        public String toString() {
            return idSeguro + " - " + nif + " - " + nombre + " " + apellido1 + " " + apellido2 + " - "
                    + sexo + " - " + edad + " - " + numHijos + " - " + fechaCreacion;
        }
    }

    @Entity(name = "AsistenciaMedica")
    @Table(name = "asistencia_medica")
    @NamedQuery(name = "grandesGastos", query = "from AsistenciaMedica a where a.coste >= 10000")
    static class AsistenciaMedica {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Integer idAsistencia;
        private LocalDate fecha;
        private String descripcion;
        private double coste;
        @ManyToOne
        @JoinColumn(name = "idSeguro")
        private Seguro seguro;

        @Override
        public String toString() {
            return idAsistencia + " - " + fecha + " - " + descripcion + " - " + coste;
        }
    }
}