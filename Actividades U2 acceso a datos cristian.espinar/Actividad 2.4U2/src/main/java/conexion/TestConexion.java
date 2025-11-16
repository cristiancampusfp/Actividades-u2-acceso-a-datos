package conexion;

import java.sql.*;
import java.util.Properties;
import java.io.InputStream;

public class TestConexion {
    public static void main(String[] args) {

        Properties props = new Properties();

        try (InputStream input = TestConexion.class.getClassLoader().getResourceAsStream("db.properties")) {

            if (input == null) {
                System.err.println("❌ No se encontró el archivo db.properties");
                return;
            }

            props.load(input);

        } catch (Exception e) {
            System.err.println("❌ Error cargando db.properties");
            e.printStackTrace();
            return;
        }

        // 2️⃣ Obtener datos de conexión
        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");

        // 3️⃣ Conexión y operaciones JDBC
        try (Connection con = DriverManager.getConnection(url, user, password)) {

            System.out.println("✅ Conexión establecida correctamente.\n");

            // -------------------------------
            //   1. SELECT * FROM empleados
            // -------------------------------
            String sql = "SELECT * FROM empleados";
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            System.out.println("📋 LISTADO DE EMPLEADOS");
            System.out.println("-----------------------------------");

            // 4️⃣ Mostrar empleados
            while (rs.next()) {
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                double salario = rs.getDouble("salario");

                System.out.printf("ID: %-3d  Nombre: %-10s  Salario: %.2f%n",
                        id, nombre, salario);
            }

            // --------------------------------
            //    2. ResultSetMetaData
            // --------------------------------
            ResultSetMetaData meta = stmt.getMetaData();

            System.out.println("\n INFORMACIÓN DEL RESULTSET");
            System.out.println("-----------------------------------");

            int columnas = meta.getColumnCount();
            System.out.println("Número de columnas: " + columnas);

            for (int i = 1; i <= columnas; i++) {
                System.out.println("Columna " + i + ": " +
                        meta.getColumnName(i) +
                        " (Tipo: " + meta.getColumnTypeName(i) + ")");
            }

            // --------------------------------
            //    3. DatabaseMetaData
            // --------------------------------
            DatabaseMetaData dbmeta = con.getMetaData();

            System.out.println("\n🗄️ INFORMACIÓN DE LA BASE DE DATOS");
            System.out.println("-----------------------------------");

            System.out.println("Producto BD : " + dbmeta.getDatabaseProductName());
            System.out.println("Versión BD  : " + dbmeta.getDatabaseProductVersion());
            System.out.println("Driver JDBC : " + dbmeta.getDriverName());

        } catch (SQLException e) {
            System.err.println(" Error SQL:");
            e.printStackTrace();
        }
    }
}
