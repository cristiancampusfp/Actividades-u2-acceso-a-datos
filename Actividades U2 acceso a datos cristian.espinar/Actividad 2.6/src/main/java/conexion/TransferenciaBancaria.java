package conexion;

import java.sql.*;
import java.util.Properties;
import java.io.InputStream;

public class TransferenciaBancaria {

    private static Connection getConnection() throws Exception {
        Properties props = new Properties();
        try (InputStream input = TransferenciaBancaria.class
                .getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) throw new Exception("db.properties no encontrado");
            props.load(input);
        }
        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");
        return DriverManager.getConnection(url, user, password);
    }

    public void mostrarCuentas() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM cuentas")) {

            System.out.println("\n📊 Estado de cuentas:");
            while (rs.next()) {
                System.out.printf("ID: %d | Titular: %s | Saldo: %.2f%n",
                        rs.getInt("id"),
                        rs.getString("titular"),
                        rs.getBigDecimal("saldo"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void mostrarLogs() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM logs")) {

            System.out.println("\n📄 Logs de transacciones:");
            while (rs.next()) {
                System.out.printf("ID: %d | %s | %s%n",
                        rs.getInt("id"),
                        rs.getString("descripcion"),
                        rs.getTimestamp("fecha"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void transferir(double monto, int idOrigen, int idDestino) {
        Connection conn = null;
        PreparedStatement pstmtOrigen = null;
        PreparedStatement pstmtDestino = null;
        PreparedStatement pstmtLog = null;
        Savepoint sp = null;

        try {
            conn = getConnection();
            conn.setAutoCommit(false); // Transacción manual
            System.out.println("\n🔧 AutoCommit desactivado");

            // 1️⃣ Restar del origen
            pstmtOrigen = conn.prepareStatement("UPDATE cuentas SET saldo = saldo - ? WHERE id = ?");
            pstmtOrigen.setDouble(1, monto);
            pstmtOrigen.setInt(2, idOrigen);
            int filasOrigen = pstmtOrigen.executeUpdate();
            if (filasOrigen != 1) throw new SQLException("Cuenta origen no encontrada");
            System.out.println("✅ Restado " + monto + " de cuenta " + idOrigen);

            // Registrar log paso 1
            pstmtLog = conn.prepareStatement("INSERT INTO logs(descripcion) VALUES(?)");
            pstmtLog.setString(1, "Restado " + monto + " de cuenta " + idOrigen);
            pstmtLog.executeUpdate();

            // Crear savepoint tras primer paso
            sp = conn.setSavepoint("DespuesOrigen");

            // 2️⃣ Sumar al destino
            pstmtDestino = conn.prepareStatement("UPDATE cuentas SET saldo = saldo + ? WHERE id = ?");
            pstmtDestino.setDouble(1, monto);
            pstmtDestino.setInt(2, idDestino);
            int filasDestino = pstmtDestino.executeUpdate();
            if (filasDestino != 1) throw new SQLException("Cuenta destino no encontrada");
            System.out.println("✅ Sumado " + monto + " a cuenta " + idDestino);

            // Registrar log paso 2
            pstmtLog.setString(1, "Sumado " + monto + " a cuenta " + idDestino);
            pstmtLog.executeUpdate();

            // 3️⃣ Confirmar transacción
            conn.commit();
            System.out.println("\n✅ TRANSACCIÓN COMPLETADA CON ÉXITO");

        } catch (SQLException e) {
            System.err.println("\n❌ Error en la transacción: " + e.getMessage());
            try {
                if (conn != null && sp != null) {
                    conn.rollback(sp); // rollback parcial al savepoint
                    System.out.println("⚠️ Rollback parcial ejecutado hasta savepoint");
                    conn.commit();
                } else if (conn != null) {
                    conn.rollback(); // rollback total
                    System.out.println("⚠️ Rollback total ejecutado");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (pstmtOrigen != null) pstmtOrigen.close();
                if (pstmtDestino != null) pstmtDestino.close();
                if (pstmtLog != null) pstmtLog.close();
                if (conn != null) conn.setAutoCommit(true);
                if (conn != null) conn.close();
                System.out.println("🔧 AutoCommit restaurado y conexión cerrada");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        TransferenciaBancaria tb = new TransferenciaBancaria();

        System.out.println("\n========================================");
        System.out.println("🧪 PRUEBA DE TRANSFERENCIA BANCARIA");
        System.out.println("========================================");

        System.out.println("\n📊 Estado inicial:");
        tb.mostrarCuentas();
        tb.mostrarLogs();

        // Transferencia 500€ de Ana (1) a Luis (2)
        tb.transferir(500.0, 1, 2);

        System.out.println("\n📊 Estado final:");
        tb.mostrarCuentas();
        tb.mostrarLogs();
    }
}
