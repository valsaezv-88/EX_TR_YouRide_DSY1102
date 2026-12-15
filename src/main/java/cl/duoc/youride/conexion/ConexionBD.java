package cl.duoc.youride.conexion;

import cl.duoc.youride.dao.PersistenciaException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    public enum Modo {
        MYSQL_LOCAL,
        ORACLE_LOCAL,
        ORACLE_CLOUD
    }

    // Seleccionar el motor de base de datos a utilizar
    //private static final Modo MODO = Modo.MYSQL_LOCAL;
    private static final Modo MODO = Modo.ORACLE_CLOUD;

    // Configuracion MySQL Local
    private static final String MYSQL_URL = "jdbc:mysql://localhost:3306/youride_db?useSSL=false&serverTimezone=America/Santiago&allowPublicKeyRetrieval=true";
    private static final String MYSQL_USUARIO = "root";
    private static final String MYSQL_CLAVE = "";

    // Configuracion Oracle Local
    private static final String ORACLE_LOCAL_URL = "jdbc:oracle:thin:@//localhost:1521/XEPDB1";
    private static final String ORACLE_LOCAL_USUARIO = "youride";
    private static final String ORACLE_LOCAL_CLAVE = "youride";

    // Configuracion Oracle Cloud
    private static final String WALLET_RUTA = "C:/Users/evolu/OneDrive/Documentos/GitHub/YouRide_EFT_Final.SAEZ_VALENTIN_VASQUEZ_BENJAMIN/Wallet";
    private static final String ORACLE_CLOUD_ALIAS = "rsmqqewv353tnd2g_high";
    private static final String ORACLE_CLOUD_USUARIO = "ADMIN";
    private static final String ORACLE_CLOUD_CLAVE = "MTBtm.20262026";

    private ConexionBD() {
    }

    public static Connection obtenerConexion() throws PersistenciaException {
        try {
            switch (MODO) {
                case MYSQL_LOCAL:
                    return DriverManager.getConnection(MYSQL_URL, MYSQL_USUARIO, MYSQL_CLAVE);
                case ORACLE_LOCAL:
                    return DriverManager.getConnection(ORACLE_LOCAL_URL, ORACLE_LOCAL_USUARIO, ORACLE_LOCAL_CLAVE);
                case ORACLE_CLOUD:
                    String urlCloud = "jdbc:oracle:thin:@" + ORACLE_CLOUD_ALIAS + "?TNS_ADMIN=" + WALLET_RUTA;
                    return DriverManager.getConnection(urlCloud, ORACLE_CLOUD_USUARIO, ORACLE_CLOUD_CLAVE);
                default:
                    throw new PersistenciaException("Modo de conexion no soportado.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al conectar con la base de datos: " + e.getMessage(), e);
        }
    }

    public static void cerrarConexion(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexion: " + e.getMessage());
            }
        }
    }
}
