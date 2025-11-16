package conexion;

import java.sql.*;
import java.util.Properties;
import java.io.InputStream;
import java.util.Scanner;
public class PruebaCallable {
    public static void main(String[] args) {

        // 1️⃣ Cargar configuración desde db.properties
        Properties props = new Properties();
        try (InputStream input = PruebaCallable.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                System.err.println("❌ No se encontró db.properties");
                return;
            }
            props.load(input);
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");

        try (Connection con = DriverManager.getConnection(url, user, password);
             Scanner sc = new Scanner(System.in)) {

            System.out.println("✅ Conexión establecida correctamente.\n");

            // Pedir ID del empleado y el incremento
            System.out.print("Introduce el ID del empleado: ");
            int empleadoId = sc.nextInt();

            System.out.print("Introduce el incremento salarial: ");
            double incremento = sc.nextDouble();

            // Mostrar salario actual
            double salarioActual = 0;
            String sqlActual = "SELECT salario FROM empleados WHERE id = ?";
            try (PreparedStatement ps = con.prepareStatement(sqlActual)) {
                ps.setInt(1, empleadoId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    salarioActual = rs.getDouble("salario");
                } else {
                    System.out.println("❌ Empleado no encontrado.");
                    return;
                }
            }

            System.out.printf("Salario actual: %.2f%n", salarioActual);

            // -----------------------------
            // Llamar al procedimiento almacenado
            // -----------------------------
            String call = "{ CALL incrementar_salario(?, ?, ?) }";
            try (CallableStatement cs = con.prepareCall(call)) {
                cs.setInt(1, empleadoId);          // IN: ID empleado
                cs.setDouble(2, incremento);       // IN: incremento
                cs.registerOutParameter(3, Types.DECIMAL); // OUT: nuevo salario

                cs.execute();

                double nuevoSalario = cs.getDouble(3);
                System.out.printf("✅ Nuevo salario: %.2f%n", nuevoSalario);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error SQL:");
            e.printStackTrace();
        }
    }
}
