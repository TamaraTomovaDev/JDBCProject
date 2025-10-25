package repositories;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class JDBCUtils {

    // === Database configuratie ===
    // Zet hier de juiste databasegegevens. Deze blijven meestal hetzelfde.
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/thebelgianbrewerydb?useSSL=false";
    private static final String JDBC_USERNAME = "intec";
    private static final String JDBC_PASSWORD = "intec-123";

    // === METHODE OM VERBINDING TE MAKEN ===
    // Deze methode maakt een verbinding met de database en geeft het Connection-object terug.
    public static Connection getConnection() {
        Connection connection = null;
        try {
            // DriverManager zorgt voor de verbinding met MySQL
            connection = DriverManager.getConnection(JDBC_URL, JDBC_USERNAME, JDBC_PASSWORD);
            // Optioneel: print een melding als de verbinding werkt
            // System.out.println("Databaseverbinding succesvol!");
        } catch (SQLException e) {
            // Als er iets misgaat, toon de foutmelding
            printSQLException(e);
        }
        return connection;
    }

    // === HULPMETHODE VOOR FOUTEN ===
    // Deze methode toont extra informatie als er iets misgaat bij de databaseverbinding.
    public static void printSQLException(SQLException ex) {
        for (Throwable e : ex) {
            if (e instanceof SQLException) {
                e.printStackTrace(System.err);
                System.err.println("SQLState: " + ((SQLException) e).getSQLState());
                System.err.println("Error Code: " + ((SQLException) e).getErrorCode());
                System.err.println("Message: " + e.getMessage());
                Throwable t = e.getCause();
                while (t != null) {
                    System.err.println("Cause: " + t);
                    t = t.getCause();
                }
            }
        }
    }
}
