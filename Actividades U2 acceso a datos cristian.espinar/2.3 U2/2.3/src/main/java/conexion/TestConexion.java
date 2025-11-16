// java
package conexion;

import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class TestConexion {
    public static void main(String[] args) {
        Properties props = new Properties();
        try (InputStream in = TestConexion.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                System.err.println("No se encontró `src/main/resources/db.properties` en el classpath.");
                return;
            }
            props.load(in);
        } catch (Exception e) {
            System.err.println("Error cargando propiedades: " + e.getMessage());
            return;
        }

        String url = props.getProperty("db.url", "jdbc:mysql://localhost:3306/empresa");
        String user = props.getProperty("db.user", "root");
        String pass = props.getProperty("db.password", "root123");

        if (!url.contains("serverTimezone")) {
            url += (url.contains("?") ? "&" : "?") + "serverTimezone=UTC&useSSL=false";
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Driver MySQL no encontrado: " + e.getMessage());
            System.err.println("Asegúrate de que `mysql-connector-java` está en el classpath (Reload All Maven Projects y 'Use classpath of module').");
            return;
        }

        try (Connection con = DriverManager.getConnection(url, user, pass)) {
            System.out.println("✅ Conexión establecida correctamente.\n");

            // Si la tabla está vacía, insertar filas de ejemplo
            try (Statement st = con.createStatement();
                 ResultSet rsCount = st.executeQuery("SELECT COUNT(*) FROM proyectos")) {
                int count = 0;
                if (rsCount.next()) count = rsCount.getInt(1);
                if (count == 0) {
                    String sqlInsert = "INSERT INTO proyectos (nombre, presupuesto) VALUES (?, ?)";
                    try (PreparedStatement ps = con.prepareStatement(sqlInsert)) {
                        ps.setString(1, "Proyecto Alfa");
                        ps.setDouble(2, 50000.00);
                        ps.executeUpdate();
                        ps.setString(1, "Proyecto Beta");
                        ps.setDouble(2, 75000.00);
                        ps.executeUpdate();
                        ps.setString(1, "Proyecto Gamma");
                        ps.setDouble(2, 100000.00);
                        ps.executeUpdate();
                        System.out.println("📥 Se insertaron filas de ejemplo en `proyectos`.\n");
                    }
                }
            }

            // Mostrar contenido de la tabla
            String sqlSelect = "SELECT id, nombre, presupuesto FROM proyectos";
            try (Statement stmt = con.createStatement();
                 ResultSet rs = stmt.executeQuery(sqlSelect)) {

                System.out.println(" Contenido de `proyectos`:");
                System.out.println("------------------------------------------");
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String nombre = rs.getString("nombre");
                    double presupuesto = rs.getDouble("presupuesto");
                    System.out.printf("ID: %d | Nombre: %-15s | Presupuesto: %.2f%n", id, nombre, presupuesto);
                }
            }

        } catch (SQLException e) {
            System.err.println(" Error en la conexión o ejecución SQL:");
            e.printStackTrace();
        }
    }
}
