package conexion;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;

public class ConexionPool {

    public HikariDataSource dataSource; // atributo de clase

    // Constructor
    public ConexionPool() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://localhost:3306/empresa");
        config.setUsername("root");
        config.setPassword("root123");
        config.setMaximumPoolSize(5);
        config.setMinimumIdle(2);
        config.setIdleTimeout(30000);
        config.setMaxLifetime(1800000);

        dataSource = new HikariDataSource(config);
    }

    public static void main(String[] args) {
        ConexionPool pool = new ConexionPool();
        try (Connection con = pool.dataSource.getConnection()) {
            System.out.println("Conexión obtenida del pool");
        } catch (Exception e) {
            e.printStackTrace();
        }

        pool.dataSource.close();
    }
}
