package org.example;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

public class Ejercicio3 {

    public static void main(String[] args) {
        try (SessionFactory factory = Conexion.crearFactory("empleado", Departamento.class, Empleado.class, Retencion.class)) {
            crearTabla(factory);
            insertar(factory);
            actualizar(factory);
            mostrar(factory);
        }
    }

    static void crearTabla(SessionFactory factory) {
        try (Session session = factory.openSession()) {
            Transaction tx = session.beginTransaction();
            session.createNativeMutationQuery("DROP TABLE IF EXISTS retenciones").executeUpdate();
            session.createNativeMutationQuery("CREATE TABLE retenciones ("
                    + "Nombre_Empleado VARCHAR(25) PRIMARY KEY, "
                    + "Nombre_Departamento VARCHAR(15), "
                    + "Salario_Bruto DECIMAL(10,2), "
                    + "Retencion DECIMAL(10,2), "
                    + "Salario_Neto DECIMAL(10,2))").executeUpdate();
            tx.commit();
        }
    }

    static void insertar(SessionFactory factory) {
        try (Session session = factory.openSession()) {
            Transaction tx = session.beginTransaction();
            for (Empleado e : session.createQuery("from Empleado", Empleado.class).list()) {
                Retencion r = new Retencion();
                r.nombreEmpleado = e.nombre;
                r.nombreDepartamento = e.departamento.nombre;
                r.salarioBruto = e.salario;
                if (e.salario < 1500) {
                    r.retencion = e.salario * 0.10;
                } else if (e.salario < 2500) {
                    r.retencion = e.salario * 0.15;
                } else {
                    r.retencion = e.salario * 0.20;
                }
                r.salarioNeto = r.salarioBruto - r.retencion;
                session.persist(r);
            }
            tx.commit();
        }
    }

    static void actualizar(SessionFactory factory) {
        try (Session session = factory.openSession()) {
            Transaction tx = session.beginTransaction();
            for (Retencion r : session.createQuery("from Retencion", Retencion.class).list()) {
                if (r.salarioNeto < 750) {
                    r.salarioNeto = 1000;
                } else if (r.salarioNeto < 2200) {
                    r.salarioNeto = 2300;
                } else if (r.salarioNeto < 3200) {
                    r.salarioNeto = 3300;
                }
            }
            tx.commit();
        }
    }

    static void mostrar(SessionFactory factory) {
        try (Session session = factory.openSession()) {
            session.createQuery("from Retencion", Retencion.class)
                    .list()
                    .forEach(System.out::println);
        }
    }

    @Entity(name = "Departamento")
    @Table(name = "departamento")
    static class Departamento {
        @Id
        private Integer dept_no;
        private String nombre;
    }

    @Entity(name = "Empleado")
    @Table(name = "empleado")
    static class Empleado {
        @Id
        private String emp_no;
        private String nombre;
        private int salario;
        @ManyToOne
        @JoinColumn(name = "dept_no")
        private Departamento departamento;
    }

    @Entity(name = "Retencion")
    @Table(name = "retenciones")
    static class Retencion {
        @Id
        @Column(name = "Nombre_Empleado")
        private String nombreEmpleado;
        @Column(name = "Nombre_Departamento")
        private String nombreDepartamento;
        @Column(name = "Salario_Bruto")
        private double salarioBruto;
        @Column(name = "Retencion")
        private double retencion;
        @Column(name = "Salario_Neto")
        private double salarioNeto;

        @Override
        public String toString() {
            return nombreEmpleado + " - " + nombreDepartamento + " - " + salarioBruto + " - " + retencion + " - " + salarioNeto;
        }
    }
}