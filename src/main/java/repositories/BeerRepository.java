package repositories;

import models.Beer;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BeerRepository {

    private static final String INSERT_BEER_SQL = "INSERT INTO beers (Name, BrewerId, CategoryId, Price, Stock, Alcohol, Version, Image) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SELECT_ALL_SQL = "SELECT * FROM beers";
    private static final String UPDATE_BEER_SQL = "UPDATE beers SET Name = ?, BrewerId = ?, CategoryId = ?, Price = ?, Stock = ?, Alcohol = ?, Version = ?, Image = ? WHERE Id = ?";
    private static final String DELETE_BEER_SQL = "DELETE FROM beers WHERE Id = ?";
    private static final String SEARCH_BY_NAME_SQL = "SELECT * FROM beers WHERE Name LIKE ?";

    // === CREATE ===
    // Voeg één bier toe aan de database
    public void create(Beer beer) {
        System.out.println("-------- Create Beer --------");
        try (Connection connection = JDBCUtils.getConnection();
             PreparedStatement ps = connection.prepareStatement(INSERT_BEER_SQL)) {

            ps.setString(1, beer.getName());
            ps.setInt(2, beer.getBrewerId());
            ps.setInt(3, beer.getCategoryId());
            ps.setFloat(4, beer.getPrice());
            ps.setInt(5, beer.getStock());
            ps.setFloat(6, beer.getAlcohol());
            ps.setInt(7, beer.getVersion());
            ps.setBlob(8, beer.getImage());

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Bier '" + beer.getName() + "' succesvol toegevoegd.");
            } else {
                System.out.println("Toevoegen mislukt voor bier '" + beer.getName() + "'.");
            }

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
    }

    // === CREATE MULTIPLE ===
    // Voeg meerdere bieren tegelijk toe aan de database met batch
    public void createMultiple(List<Beer> beers) {
        System.out.println("-------- Create Multiple Beers --------");
        try (Connection connection = JDBCUtils.getConnection();
             PreparedStatement ps = connection.prepareStatement(INSERT_BEER_SQL)) {

            connection.setAutoCommit(false); // start transactie

            for (Beer beer : beers) {
                ps.setString(1, beer.getName());
                ps.setInt(2, beer.getBrewerId());
                ps.setInt(3, beer.getCategoryId());
                ps.setFloat(4, beer.getPrice());
                ps.setInt(5, beer.getStock());
                ps.setFloat(6, beer.getAlcohol());
                ps.setInt(7, beer.getVersion());
                ps.setBlob(8, beer.getImage());
                ps.addBatch();
                System.out.println("Bier '" + beer.getName() + "' toegevoegd aan batch.");
            }

            int[] result = ps.executeBatch();
            connection.commit(); // commit transactie
            System.out.println("Aantal succesvol toegevoegde bieren: " + result.length);

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
    }

    // === READ ===
    // Lees alle bieren uit de database en toon ze netjes in tabelvorm
    public List<Beer> read() {
        System.out.println("-------- Read Beers --------");
        List<Beer> beers = new ArrayList<>();

        try (Connection connection = JDBCUtils.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(SELECT_ALL_SQL)) {

            System.out.printf("%-5s %-25s %-10s %-10s %-8s %-8s %-8s%n", "ID", "Naam", "Prijs", "Voorraad", "Alcohol", "Categorie", "Brouwer");
            System.out.println("------------------------------------------------------------------");

            while (rs.next()) {
                Beer beer = new Beer();
                beer.setId(rs.getInt("Id"));
                beer.setName(rs.getString("Name"));
                beer.setPrice(rs.getFloat("Price"));
                beer.setStock(rs.getInt("Stock"));
                beer.setAlcohol(rs.getFloat("Alcohol"));
                beer.setCategoryId(rs.getInt("CategoryId"));
                beer.setBrewerId(rs.getInt("BrewerId"));
                beers.add(beer);

                // Toon elk bier netjes in één regel
                System.out.printf("%-5d %-25s %-10.2f %-10d %-8.2f %-8d %-8d%n",
                        beer.getId(), beer.getName(), beer.getPrice(), beer.getStock(), beer.getAlcohol(), beer.getCategoryId(), beer.getBrewerId());
            }

            System.out.println("Totaal aantal bieren: " + beers.size());

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }

        return beers;
    }

    // === UPDATE ===
    // Werk een bestaand bier bij op basis van ID
    public void update(Beer beer) {
        System.out.println("-------- Update Beer --------");
        try (Connection connection = JDBCUtils.getConnection();
             PreparedStatement ps = connection.prepareStatement(UPDATE_BEER_SQL)) {

            ps.setString(1, beer.getName());
            ps.setInt(2, beer.getBrewerId());
            ps.setInt(3, beer.getCategoryId());
            ps.setFloat(4, beer.getPrice());
            ps.setInt(5, beer.getStock());
            ps.setFloat(6, beer.getAlcohol());
            ps.setInt(7, beer.getVersion());
            ps.setBlob(8, beer.getImage());
            ps.setInt(9, beer.getId());

            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("Bier met ID " + beer.getId() + " succesvol aangepast.");
            else System.out.println("Geen bier gevonden met ID " + beer.getId());

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
    }

    // === DELETE ===
    // Verwijder één bier op basis van ID
    public void delete(int id) {
        System.out.println("-------- Delete Beer --------");
        try (Connection connection = JDBCUtils.getConnection();
             PreparedStatement ps = connection.prepareStatement(DELETE_BEER_SQL)) {

            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("Bier met ID " + id + " succesvol verwijderd.");
            else System.out.println("Geen bier gevonden met ID " + id);

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
    }

    // === DELETE MULTIPLE ===
    // Verwijder meerdere bieren tegelijk op basis van ID's
    public void deleteMultiple(int... ids) {
        System.out.println("-------- Delete Multiple Beers --------");
        int successCount = 0;

        try (Connection connection = JDBCUtils.getConnection();
             PreparedStatement ps = connection.prepareStatement(DELETE_BEER_SQL)) {

            for (int id : ids) {
                ps.setInt(1, id);
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    successCount++;
                    System.out.println("Bier met ID " + id + " verwijderd.");
                } else {
                    System.out.println("Geen bier gevonden met ID " + id);
                }
            }

            System.out.println("Totaal verwijderd: " + successCount + " van " + ids.length);

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
    }

    // === SEARCH BY NAME ===
    // Zoek bieren op naam (gedeelte van de naam)
    public List<Beer> searchByName(String namePart) {
        System.out.println("-------- Search Beer by Name --------");
        List<Beer> beers = new ArrayList<>();

        try (Connection connection = JDBCUtils.getConnection();
             PreparedStatement ps = connection.prepareStatement(SEARCH_BY_NAME_SQL)) {

            ps.setString(1, "%" + namePart + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Beer beer = new Beer();
                beer.setId(rs.getInt("Id"));
                beer.setName(rs.getString("Name"));
                beer.setPrice(rs.getFloat("Price"));
                beer.setAlcohol(rs.getFloat("Alcohol"));
                beers.add(beer);

                System.out.printf("→ ID: %-4d | Naam: %-25s | Alcohol: %-5.2f | Prijs: %.2f%n",
                        beer.getId(), beer.getName(), beer.getAlcohol(), beer.getPrice());
            }

            if (beers.isEmpty()) System.out.println("Geen bieren gevonden met naamdeel: '" + namePart + "'");

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }

        return beers;
    }
}
