package repositories;

import models.Brewer;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BrewerRepository {

    // === SQL-statements ===
    private static final String INSERT_BREWER_SQL =
            "INSERT INTO brewers (Name, Address, ZipCode, City, Turnover) VALUES (?, ?, ?, ?, ?)";
    private static final String UPDATE_BREWER_SQL =
            "UPDATE brewers SET Name = ?, Address = ?, ZipCode = ?, City = ?, Turnover = ? WHERE Id = ?";
    private static final String DELETE_BREWER_SQL =
            "DELETE FROM brewers WHERE Id = ?";
    private static final String SELECT_ALL_SQL =
            "SELECT Id, Name, Address, ZipCode, City, Turnover FROM brewers";
    private static final String SEARCH_BREWER_SQL =
            "SELECT Id, Name, Address, ZipCode, City, Turnover FROM brewers WHERE Name LIKE ?";

    // === CREATE ===
    // Voegt één brouwer toe aan de database.
    public void create(String name, String address, String zipCode, String city, int turnover) {
        System.out.println("-------- CREATE --------");
        try (
                Connection connection = JDBCUtils.getConnection();
                PreparedStatement ps = connection.prepareStatement(INSERT_BREWER_SQL)
        ) {
            ps.setString(1, name);
            ps.setString(2, address);
            ps.setString(3, zipCode);
            ps.setString(4, city);
            ps.setInt(5, turnover);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Brouwer '" + name + "' succesvol toegevoegd.");
            } else {
                System.out.println("Toevoegen mislukt voor '" + name + "'.");
            }

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
    }

    // === CREATE MULTIPLE ===
    // Voegt meerdere brouwers tegelijk toe (batch insert).
    public void createMultiple(List<Brewer> brewers) {
        System.out.println("-------- CREATE MULTIPLE --------");
        try (
                Connection connection = JDBCUtils.getConnection();
                PreparedStatement ps = connection.prepareStatement(INSERT_BREWER_SQL)
        ) {
            connection.setAutoCommit(false);

            for (Brewer b : brewers) {
                ps.setString(1, b.getName());
                ps.setString(2, b.getAddress());
                ps.setString(3, b.getZipCode());
                ps.setString(4, b.getCity());
                ps.setInt(5, b.getTurnover());
                ps.addBatch();
                System.out.println("Brouwer '" + b.getName() + "' voorbereid voor toevoegen.");
            }

            ps.executeBatch();
            connection.commit();
            System.out.println(brewers.size() + " brouwers succesvol toegevoegd.");

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
    }

    // === READ ===
    // Haalt alle brouwers op en toont ze netjes in kolommen.
    public List<Brewer> read() {
        System.out.println("-------- READ --------");
        List<Brewer> results = new ArrayList<>();

        try (
                Connection connection = JDBCUtils.getConnection();
                Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(SELECT_ALL_SQL)
        ) {
            // Mooie tabelkop
            System.out.printf("%-5s | %-25s | %-25s | %-8s | %-15s | %-10s%n",
                    "ID", "Name", "Address", "ZipCode", "City", "Turnover");
            System.out.println("---------------------------------------------------------------------------------------------");

            // Elke rij afdrukken
            while (rs.next()) {
                Brewer brewer = new Brewer();
                brewer.setId(rs.getInt("Id"));
                brewer.setName(rs.getString("Name"));
                brewer.setAddress(rs.getString("Address"));
                brewer.setZipCode(rs.getString("ZipCode"));
                brewer.setCity(rs.getString("City"));
                brewer.setTurnover(rs.getInt("Turnover"));
                results.add(brewer);

                System.out.printf("%-5d | %-25s | %-25s | %-8s | %-15s | %-10d%n",
                        brewer.getId(), brewer.getName(), brewer.getAddress(),
                        brewer.getZipCode(), brewer.getCity(), brewer.getTurnover());
            }

            if (results.isEmpty()) {
                System.out.println("Geen brouwers gevonden.");
            }

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }

        return results;
    }

    // === UPDATE ===
    // Wijzigt een bestaande brouwer op basis van ID.
    public void update(int id, String name, String address, String zipCode, String city, int turnover) {
        System.out.println("-------- UPDATE --------");
        try (
                Connection connection = JDBCUtils.getConnection();
                PreparedStatement ps = connection.prepareStatement(UPDATE_BREWER_SQL)
        ) {
            ps.setString(1, name);
            ps.setString(2, address);
            ps.setString(3, zipCode);
            ps.setString(4, city);
            ps.setInt(5, turnover);
            ps.setInt(6, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Brouwer met ID " + id + " succesvol gewijzigd naar '" + name + "'.");
            } else {
                System.out.println("Geen brouwer gevonden met ID " + id + ".");
            }

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
    }

    // === DELETE ===
    // Verwijdert één brouwer op basis van ID.
    public void delete(int id) {
        System.out.println("-------- DELETE --------");
        try (
                Connection connection = JDBCUtils.getConnection();
                PreparedStatement ps = connection.prepareStatement(DELETE_BREWER_SQL)
        ) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Brouwer met ID " + id + " is verwijderd.");
            } else {
                System.out.println("Geen brouwer gevonden met ID " + id + ".");
            }

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
    }

    // === DELETE MULTIPLE ===
    // Verwijdert meerdere brouwers tegelijk via hun IDs.
    public void deleteMultiple(int... ids) {
        System.out.println("-------- DELETE MULTIPLE --------");
        try (
                Connection connection = JDBCUtils.getConnection();
                PreparedStatement ps = connection.prepareStatement(DELETE_BREWER_SQL)
        ) {
            connection.setAutoCommit(false);

            for (int id : ids) {
                ps.setInt(1, id);
                ps.addBatch();
                System.out.println("Brouwer met ID " + id + " voorbereid voor verwijderen.");
            }

            ps.executeBatch();
            connection.commit();
            System.out.println(ids.length + " brouwers succesvol verwijderd.");

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
    }

    // === SEARCH ===
    // Zoekt brouwers op naam (volledig of gedeeltelijk).
    public List<Brewer> findByName(String name) {
        System.out.println("-------- SEARCH (by name) --------");
        List<Brewer> results = new ArrayList<>();

        try (
                Connection connection = JDBCUtils.getConnection();
                PreparedStatement ps = connection.prepareStatement(SEARCH_BREWER_SQL)
        ) {
            ps.setString(1, "%" + name + "%");
            ResultSet rs = ps.executeQuery();

            System.out.printf("%-5s | %-25s | %-25s | %-8s | %-15s | %-10s%n",
                    "ID", "Name", "Address", "ZipCode", "City", "Turnover");
            System.out.println("---------------------------------------------------------------------------------------------");

            while (rs.next()) {
                Brewer b = new Brewer();
                b.setId(rs.getInt("Id"));
                b.setName(rs.getString("Name"));
                b.setAddress(rs.getString("Address"));
                b.setZipCode(rs.getString("ZipCode"));
                b.setCity(rs.getString("City"));
                b.setTurnover(rs.getInt("Turnover"));
                results.add(b);

                System.out.printf("%-5d | %-25s | %-25s | %-8s | %-15s | %-10d%n",
                        b.getId(), b.getName(), b.getAddress(), b.getZipCode(), b.getCity(), b.getTurnover());
            }

            if (results.isEmpty()) {
                System.out.println("Geen resultaten gevonden voor: " + name);
            }

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }

        return results;
    }
}
