package org.example;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.Scanner;

public class Ejercicio1 {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try (SessionFactory factory = Conexion.crearFactory("geografia", Localidad.class)) {
            int opcion;
            do {
                System.out.println("1. Añadir una localidad");
                System.out.println("2. Consultar una localidad");
                System.out.println("3. Actualizar el censo");
                System.out.println("4. Eliminar una localidad");
                System.out.println("5. Mostrar todas las localidades");
                System.out.println("6. Salir");
                opcion = Integer.parseInt(sc.nextLine());
                try (Session session = factory.openSession()) {
                    Transaction tx = session.beginTransaction();
                    switch (opcion) {
                        case 1 -> anadir(session);
                        case 2 -> consultar(session);
                        case 3 -> actualizar(session);
                        case 4 -> eliminar(session);
                        case 5 -> session.createQuery("from Localidad", Localidad.class)
                                .list()
                                .forEach(System.out::println);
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

    static void anadir(Session session) {
        Localidad l = new Localidad();
        l.cod_loc = pedir("Código: ");
        l.nombre = pedir("Nombre: ");
        l.censo = Integer.parseInt(pedir("Censo: "));
        l.habitantes = Integer.parseInt(pedir("Habitantes: "));
        l.nom_prov = pedir("Provincia: ");
        session.persist(l);
    }

    static void consultar(Session session) {
        Localidad l = session.get(Localidad.class, pedir("Código: "));
        if (l == null) {
            System.out.println("La localidad no existe");
        } else {
            System.out.println(l);
        }
    }

    static void actualizar(Session session) {
        Localidad l = session.get(Localidad.class, pedir("Código: "));
        if (l == null) {
            System.out.println("La localidad no existe");
        } else {
            l.censo = Integer.parseInt(pedir("Nuevo censo: "));
        }
    }

    static void eliminar(Session session) {
        Localidad l = session.get(Localidad.class, pedir("Código: "));
        if (l == null) {
            System.out.println("La localidad no existe");
        } else {
            session.remove(l);
        }
    }

    @Entity(name = "Localidad")
    @Table(name = "localidades")
    static class Localidad {
        @Id
        private String cod_loc;
        private String nombre;
        private Integer censo;
        private Integer habitantes;
        private String nom_prov;

        @Override
        public String toString() {
            return cod_loc + " - " + nombre + " - " + censo + " - " + habitantes + " - " + nom_prov;
        }
    }
}