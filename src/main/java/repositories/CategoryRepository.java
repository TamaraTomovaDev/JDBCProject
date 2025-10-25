package repositories;

import models.Category;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryRepository {

    // === SQL-statements ===
    private static final String INSERT_CATEGORY_SQL = "INSERT INTO categories (Category) VALUES (?)";
    private static final String SELECT_ALL_CATEGORIES_SQL = "SELECT Id, Category FROM categories";
    private static final String UPDATE_CATEGORY_SQL = "UPDATE categories SET Category = ? WHERE Id = ?";
    private static final String DELETE_CATEGORY_SQL = "DELETE FROM categories WHERE Id = ?";
    private static final String SEARCH_CATEGORY_SQL = "SELECT Id, Category FROM categories WHERE Category LIKE ?";

    // === CREATE ===
    // Voegt één categorie toe aan de database.
    public void create(String title) {
        System.out.println("-------- CREATE --------");
        try (
                Connection connection = JDBCUtils.getConnection();
                PreparedStatement ps = connection.prepareStatement(INSERT_CATEGORY_SQL)
        ) {
            ps.setString(1, title);
            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Categorie '" + title + "' succesvol toegevoegd.");
            } else {
                System.out.println("Toevoegen mislukt voor '" + title + "'.");
            }

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
    }

    // === CREATE MULTIPLE ===
    // Voegt meerdere categorieën tegelijk toe via een batch.
    public void createMultiple(String... titles) {
        System.out.println("-------- CREATE MULTIPLE --------");
        try (
                Connection connection = JDBCUtils.getConnection();
                PreparedStatement ps = connection.prepareStatement(INSERT_CATEGORY_SQL)
        ) {
            // Auto-commit uitzetten om alles als één transactie te doen
            connection.setAutoCommit(false);

            for (String title : titles) {
                ps.setString(1, title);
                ps.addBatch(); // Voeg toe aan batch
                System.out.println("Categorie '" + title + "' voorbereid voor toevoegen.");
            }

            // Alle toevoegingen uitvoeren
            int[] results = ps.executeBatch();
            connection.commit(); // Bevestig de transactie

            System.out.println(results.length + " categorieën succesvol toegevoegd.");

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
    }

    // === READ ===
    // Haalt alle categorieën op en toont ze in kolommen.
    public List<Category> read() {
        System.out.println("-------- READ --------");
        List<Category> categories = new ArrayList<>();

        try (
                Connection connection = JDBCUtils.getConnection();
                Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(SELECT_ALL_CATEGORIES_SQL)
        ) {
            System.out.printf("%-5s | %-30s%n", "ID", "Category");
            System.out.println("-----------------------------------------");

            while (rs.next()) {
                Category c = new Category();
                c.setId(rs.getInt("Id"));
                c.setTitle(rs.getString("Category"));
                categories.add(c);

                System.out.printf("%-5d | %-30s%n", c.getId(), c.getTitle());
            }

            if (categories.isEmpty()) {
                System.out.println("Geen categorieën gevonden.");
            }

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }

        return categories;
    }

    // === UPDATE ===
    // Wijzigt de naam van een categorie op basis van ID.
    // === UPDATE ===
// Titel van een categorie wijzigen op basis van oude titel
    public void update(String newTitle, String oldTitle) {
        System.out.println("-------- Update Category --------");
        try (Connection connection = JDBCUtils.getConnection();
             PreparedStatement ps = connection.prepareStatement("UPDATE categories SET Category = ? WHERE Category = ?")) {

            ps.setString(1, newTitle);
            ps.setString(2, oldTitle);

            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("Categorie '" + oldTitle + "' gewijzigd naar '" + newTitle + "'.");
            else System.out.println("Geen categorie gevonden met titel '" + oldTitle + "'.");

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
    }

    // === DELETE ===
    // Verwijdert één categorie op basis van ID.
    // === DELETE ===
// Verwijder één categorie op basis van titel
    public void delete(String title) {
        System.out.println("-------- Delete Category --------");
        try (Connection connection = JDBCUtils.getConnection();
             PreparedStatement ps = connection.prepareStatement("DELETE FROM categories WHERE Category = ?")) {

            ps.setString(1, title);
            int rows = ps.executeUpdate();

            if (rows > 0) System.out.println("Categorie '" + title + "' succesvol verwijderd.");
            else System.out.println("Geen categorie gevonden met titel '" + title + "'.");

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
    }


    // === DELETE MULTIPLE ===
    // Verwijdert meerdere categorieën tegelijk.
    public void deleteMultiple(int... ids) {
        System.out.println("-------- DELETE MULTIPLE --------");
        try (
                Connection connection = JDBCUtils.getConnection();
                PreparedStatement ps = connection.prepareStatement(DELETE_CATEGORY_SQL)
        ) {
            connection.setAutoCommit(false);

            for (int id : ids) {
                ps.setInt(1, id);
                ps.addBatch();
                System.out.println("Categorie met ID " + id + " voorbereid voor verwijderen.");
            }

            int[] results = ps.executeBatch();
            connection.commit();

            System.out.println(results.length + " categorieën verwijderd.");

        } catch (SQLException e) {
            JDBCUtils.printSQLException(e);
        }
    }

    // === FIND BY NAME ===
    // Zoekt categorieën op naam (volledig of gedeeltelijk).
    public List<Category> findByName(String name) {
        System.out.println("-------- SEARCH (by name) --------");
        List<Category> results = new ArrayList<>();

        try (
                Connection connection = JDBCUtils.getConnection();
                PreparedStatement ps = connection.prepareStatement(SEARCH_CATEGORY_SQL)
        ) {
            ps.setString(1, "%" + name + "%");
            ResultSet rs = ps.executeQuery();

            System.out.printf("%-5s | %-30s%n", "ID", "Category");
            System.out.println("-----------------------------------------");

            while (rs.next()) {
                Category c = new Category();
                c.setId(rs.getInt("Id"));
                c.setTitle(rs.getString("Category"));
                results.add(c);

                System.out.printf("%-5d | %-30s%n", c.getId(), c.getTitle());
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
