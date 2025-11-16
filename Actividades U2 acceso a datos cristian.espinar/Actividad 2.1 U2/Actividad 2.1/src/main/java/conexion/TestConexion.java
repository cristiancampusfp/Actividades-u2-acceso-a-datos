package conexion;

import java.io.InputStream;
import java.sql.*;
import java.util.Properties;
import java.util.Scanner;

public class TestConexion {
    public static void main(String[] args) {
        // 1. Cargar configuración desde db.properties
        Properties props = new Properties();
        try (InputStream input = TestConexion.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                System.err.println("❌ No se encontró el archivo db.properties");
                return;
            }
            props.load(input);
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        // 2. Obtener datos de conexión
        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");

        // 3. Conexión y operaciones
        try (Connection con = DriverManager.getConnection(url, user, password);
             Scanner sc = new Scanner(System.in)) {

            System.out.println("✅ Conexión establecida con éxito a la base de datos.");

            // Mostrar metadatos
            DatabaseMetaData meta = con.getMetaData();
            System.out.println("🔹 Driver: " + meta.getDriverName());
            System.out.println("🔹 Versión del driver: " + meta.getDriverVersion());
            System.out.println("🔹 Base de datos: " + meta.getDatabaseProductName());
            System.out.println("🔹 Versión BD: " + meta.getDatabaseProductVersion());
            System.out.println("🔹 Usuario conectado: " + meta.getUserName());
            System.out.println("🔹 URL de conexión: " + meta.getURL());

            // 4. Mostrar todos los empleados
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM empleados");

            System.out.println("\n=== EMPLEADOS ===");
            while (rs.next()) {
                System.out.printf("ID: %d | Nombre: %s | Salario: %.2f €%n",
                        rs.getInt("id"), rs.getString("nombre"), rs.getDouble("salario"));
            }

            // 5. Buscar empleado por ID (entrada por consola)
            System.out.print("\n Introduce el ID del empleado a buscar: ");
            int idBuscado = sc.nextInt();

            PreparedStatement ps = con.prepareStatement("SELECT * FROM empleados WHERE id = ?");
            ps.setInt(1, idBuscado);
            ResultSet rs2 = ps.executeQuery();

            System.out.println("\n=== RESULTADO DE BÚSQUEDA (ID = " + idBuscado + ") ===");
            if (rs2.next()) {
                System.out.printf("ID: %d | Nombre: %s | Salario: %.2f €%n",
                        rs2.getInt("id"), rs2.getString("nombre"), rs2.getDouble("salario"));
            } else {
                System.out.println(" No se encontró ningún empleado con ese ID.");
            }

            // 6. Llamada al procedimiento almacenado obtener_empleado
            System.out.print("\n Introduce el ID para llamar al procedimiento obtener_empleado: ");
            int idProc = sc.nextInt();

            CallableStatement cs = con.prepareCall("{CALL obtener_empleado(?)}");
            cs.setInt(1, idProc);
            ResultSet rs3 = cs.executeQuery();

            System.out.println("\n=== RESULTADO DE PROCEDIMIENTO obtener_empleado(" + idProc + ") ===");
            if (rs3.next()) {
                System.out.printf("ID: %d | Nombre: %s | Salario: %.2f €%n",
                        rs3.getInt("id"), rs3.getString("nombre"), rs3.getDouble("salario"));
            } else {
                System.out.println("⚠️ No se encontró el empleado con ese ID (procedimiento).");
            }

        } catch (SQLException e) {
            System.err.println("❌ Error SQL: " + e.getMessage());
        }
    }
}
