package conexion;



import java.sql.*;
import java.math.BigDecimal;

public class Actividad2_7 {

    public static void main(String[] args) {
        int empleadoId = 1; // Ana
        int proyectoId = 1; // Proyecto A
        int horasAsignadas = 40;
        String rol = "Desarrollador";
        BigDecimal incremento = new BigDecimal("200"); // Incremento salarial

        // 1️⃣ Llamar al procedimiento para asignar empleado a proyecto
        try (Connection conn = DatabaseConfig.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL asignar_empleado_proyecto(?,?,?,?)}")) {

            cs.setInt(1, empleadoId);
            cs.setInt(2, proyectoId);
            cs.setInt(3, horasAsignadas);
            cs.setString(4, rol);

            cs.execute();
            System.out.println(" Empleado asignado al proyecto correctamente.");

        } catch (SQLException e) {
            System.err.println(" Error al asignar empleado: " + e.getMessage());
        }

        // 2️⃣ Transacción: incrementar salario y descontar del presupuesto
        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);

            // Obtener salario actual
            BigDecimal salarioActual;
            try (PreparedStatement ps = conn.prepareStatement("SELECT salario FROM empleados WHERE id = ?")) {
                ps.setInt(1, empleadoId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    salarioActual = rs.getBigDecimal("salario");
                } else {
                    throw new SQLException("Empleado no encontrado");
                }
            }

            // Incrementar salario
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE empleados SET salario = salario + ? WHERE id = ?")) {
                ps.setBigDecimal(1, incremento);
                ps.setInt(2, empleadoId);
                ps.executeUpdate();
                System.out.println(" Salario incrementado en " + incremento);
            }

            // Descontar del presupuesto del proyecto
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE proyectos SET presupuesto = presupuesto - ? WHERE id = ?")) {
                ps.setBigDecimal(1, incremento);
                ps.setInt(2, proyectoId);
                ps.executeUpdate();
                System.out.println(" Presupuesto del proyecto reducido en " + incremento);
            }

            conn.commit();
            System.out.println(" Transacción completada correctamente.");

        } catch (SQLException e) {
            System.err.println(" Error en la transacción: " + e.getMessage());
        }

        // 3️⃣ Mostrar estado final de tablas
        mostrarEstadoTablas();
    }

    private static void mostrarEstadoTablas() {
        try (Connection conn = DatabaseConfig.getConnection()) {
            System.out.println("\n Tabla Empleados:");
            ResultSet rsEmp = conn.createStatement().executeQuery("SELECT * FROM empleados");
            while (rsEmp.next()) {
                System.out.printf("%d | %s | %s%n",
                        rsEmp.getInt("id"),
                        rsEmp.getString("nombre"),
                        rsEmp.getBigDecimal("salario"));
            }

            System.out.println("\n Tabla Proyectos:");
            ResultSet rsProj = conn.createStatement().executeQuery("SELECT * FROM proyectos");
            while (rsProj.next()) {
                System.out.printf("%d | %s | %s%n",
                        rsProj.getInt("id"),
                        rsProj.getString("nombre"),
                        rsProj.getBigDecimal("presupuesto"));
            }

            System.out.println("\n Tabla Asignaciones:");
            ResultSet rsAsig = conn.createStatement().executeQuery("SELECT * FROM asignaciones");
            while (rsAsig.next()) {
                System.out.printf("%d | Empleado %d | Proyecto %d | Fecha: %s | Horas: %d | Rol: %s%n",
                        rsAsig.getInt("id"),
                        rsAsig.getInt("empleado_id"),
                        rsAsig.getInt("proyecto_id"),
                        rsAsig.getDate("fecha_asignacion"),
                        rsAsig.getInt("horas_asignadas"),
                        rsAsig.getString("rol"));
            }

        } catch (SQLException e) {
            System.err.println(" Error al mostrar tablas: " + e.getMessage());
        }
    }
}
