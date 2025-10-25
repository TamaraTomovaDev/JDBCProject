import models.Beer;
import repositories.BeerRepository;
import repositories.BrewerRepository;
import repositories.CategoryRepository;
import services.BeerService;
import services.BrewerService;
import services.CategoryService;

import java.sql.Blob;
import java.util.Scanner;

public class DatabaseApp {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Repositories
        BeerRepository beerRepo = new BeerRepository();
        CategoryRepository categoryRepo = new CategoryRepository();
        BrewerRepository brewerRepo = new BrewerRepository();

        // Services
        BeerService beerService = new BeerService(beerRepo);
        CategoryService categoryService = new CategoryService(categoryRepo);        BrewerService brewerService = new BrewerService(brewerRepo);


        System.out.println("=======================================");
        System.out.println("  WELKOM BIJ THE BELGIAN BREWERY APP  ");
        System.out.println("=======================================");

        boolean appRunning = true;

        while (appRunning) {
            System.out.println("\nKies een tabel om mee te werken:");
            System.out.println("1. Beer");
            System.out.println("2. Category");
            System.out.println("3. Brewer");
            System.out.println("0. Exit");

            System.out.print("Uw keuze: ");
            int tableChoice = scanner.nextInt();
            scanner.nextLine(); // Enter buffer leegmaken

            switch (tableChoice) {
                case 1 -> handleBeer(scanner, beerService);
                case 2 -> handleCategory(scanner, categoryService);
                case 3 -> handleBrewer(scanner, brewerService);
                case 0 -> {
                    appRunning = false;
                    System.out.println("Bedankt voor het gebruiken van de app. Tot ziens!");
                }
                default -> System.out.println("Ongeldige keuze, probeer opnieuw.");
            }
        }

        scanner.close();
    }

    // === BEER MENU ===
    private static void handleBeer(Scanner scanner, BeerService service) {
        boolean back = false;

        while (!back) {
            System.out.println("\n--- Beer Menu ---");
            System.out.println("1. Read all");
            System.out.println("2. Create");
            System.out.println("3. Update");
            System.out.println("4. Delete");
            System.out.println("5. Find by name");
            System.out.println("0. Terug naar hoofdmenu");

            System.out.print("Uw keuze: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1 -> service.read();
                case 2 -> {
                    Beer beer = new Beer();
                    System.out.print("Naam: ");
                    beer.setName(scanner.nextLine());
                    System.out.print("BrewerId: ");
                    beer.setBrewerId(scanner.nextInt());
                    System.out.print("CategoryId: ");
                    beer.setCategoryId(scanner.nextInt());
                    System.out.print("Prijs: ");
                    beer.setPrice(scanner.nextFloat());
                    System.out.print("Voorraad: ");
                    beer.setStock(scanner.nextInt());
                    System.out.print("Alcohol %: ");
                    beer.setAlcohol(scanner.nextFloat());
                    System.out.print("Versie: ");
                    beer.setVersion(scanner.nextInt());
                    scanner.nextLine();
                    beer.setImage(null);
                    service.create(beer);
                }
                case 3 -> {
                    Beer beer = new Beer();
                    System.out.print("ID van bier om te updaten: ");
                    beer.setId(scanner.nextInt());
                    scanner.nextLine();
                    System.out.print("Nieuwe naam: ");
                    beer.setName(scanner.nextLine());
                    System.out.print("Nieuwe BrewerId: ");
                    beer.setBrewerId(scanner.nextInt());
                    System.out.print("Nieuwe CategoryId: ");
                    beer.setCategoryId(scanner.nextInt());
                    System.out.print("Nieuwe prijs: ");
                    beer.setPrice(scanner.nextFloat());
                    System.out.print("Nieuwe voorraad: ");
                    beer.setStock(scanner.nextInt());
                    System.out.print("Nieuwe alcohol %: ");
                    beer.setAlcohol(scanner.nextFloat());
                    System.out.print("Nieuwe versie: ");
                    beer.setVersion(scanner.nextInt());
                    scanner.nextLine();
                    beer.setImage(null);
                    service.update(beer);
                }
                case 4 -> {
                    System.out.print("Wilt u meerdere bieren verwijderen? (ja/nee): ");
                    String answer = scanner.nextLine().toLowerCase();
                    if (answer.equals("ja")) {
                        System.out.print("Geef ID's gescheiden door komma: ");
                        String[] ids = scanner.nextLine().split(",");
                        int[] intIds = new int[ids.length];
                        for (int i = 0; i < ids.length; i++) intIds[i] = Integer.parseInt(ids[i].trim());
                        service.deleteMultiple(intIds);
                    } else {
                        System.out.print("ID van bier om te verwijderen: ");
                        service.delete(scanner.nextInt());  // correcte aanroep
                        scanner.nextLine();
                    }
                }
                case 5 -> {
                    System.out.print("Voer een naam of deel van naam in om te zoeken: ");
                    service.findByName(scanner.nextLine());  // correcte aanroep
                }
                case 0 -> back = true;
                default -> System.out.println("Ongeldige keuze.");
            }
        }
    }

    // === CATEGORY MENU ===
    private static void handleCategory(Scanner scanner, CategoryService service) {
        boolean back = false;

        while (!back) {
            System.out.println("\n--- Category Menu ---");
            System.out.println("1. Read all");
            System.out.println("2. Create");
            System.out.println("3. Update");
            System.out.println("4. Delete");
            System.out.println("0. Terug naar hoofdmenu");

            System.out.print("Uw keuze: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1 -> service.getAllCategories();
                case 2 -> {
                    System.out.print("Titel nieuwe categorie: ");
                    service.addCategory(scanner.nextLine());
                }
                case 3 -> {
                    System.out.print("Huidige titel: ");
                    String oldTitle = scanner.nextLine();
                    System.out.print("Nieuwe titel: ");
                    String newTitle = scanner.nextLine();
                    service.updateCategory(oldTitle, newTitle);  // correcte aanroep
                }
                case 4 -> {
                    System.out.print("Wilt u meerdere categorieën verwijderen? (ja/nee): ");
                    String answer = scanner.nextLine().toLowerCase();
                    if (answer.equals("ja")) {
                        System.out.print("Geef ID's gescheiden door komma: ");
                        String[] ids = scanner.nextLine().split(",");
                        int[] intIds = new int[ids.length];
                        for (int i = 0; i < ids.length; i++) intIds[i] = Integer.parseInt(ids[i].trim());
                        service.removeMultipleCategories(intIds);
                    } else {
                        System.out.print("Titel van categorie om te verwijderen: ");
                        service.removeCategory(scanner.nextLine());  // correcte aanroep
                    }
                }
                case 0 -> back = true;
                default -> System.out.println("Ongeldige keuze.");
            }
        }
    }

    // === BREWER MENU ===
    private static void handleBrewer(Scanner scanner, BrewerService service) {
        boolean back = false;

        while (!back) {
            System.out.println("\n--- Brewer Menu ---");
            System.out.println("1. Read all");
            System.out.println("2. Create");
            System.out.println("3. Update");
            System.out.println("4. Delete");
            System.out.println("0. Terug naar hoofdmenu");

            System.out.print("Uw keuze: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1 -> service.getAllBrewers();
                case 2 -> {
                    System.out.print("Naam: ");
                    String name = scanner.nextLine();
                    System.out.print("Adres: ");
                    String address = scanner.nextLine();
                    System.out.print("Postcode: ");
                    String zip = scanner.nextLine();
                    System.out.print("Stad: ");
                    String city = scanner.nextLine();
                    System.out.print("Omzet: ");
                    int turnover = scanner.nextInt();
                    scanner.nextLine();
                    service.addBrewer(name, address, zip, city, turnover);  // correcte aanroep
                }
                case 3 -> {
                    System.out.print("ID van brouwer om te updaten: ");
                    int id = scanner.nextInt();
                    scanner.nextLine();
                    System.out.print("Nieuwe naam: ");
                    String name = scanner.nextLine();
                    System.out.print("Nieuw adres: ");
                    String address = scanner.nextLine();
                    System.out.print("Nieuwe postcode: ");
                    String zip = scanner.nextLine();
                    System.out.print("Nieuwe stad: ");
                    String city = scanner.nextLine();
                    System.out.print("Nieuwe omzet: ");
                    int turnover = scanner.nextInt();
                    scanner.nextLine();
                    service.updateBrewer(id, name, address, zip, city, turnover);  // correcte aanroep
                }
                case 4 -> {
                    System.out.print("Wilt u meerdere brouwers verwijderen? (ja/nee): ");
                    String answer = scanner.nextLine().toLowerCase();
                    if (answer.equals("ja")) {
                        System.out.print("Geef ID's gescheiden door komma: ");
                        String[] ids = scanner.nextLine().split(",");
                        int[] intIds = new int[ids.length];
                        for (int i = 0; i < ids.length; i++) intIds[i] = Integer.parseInt(ids[i].trim());
                        service.deleteMultipleBrewers(intIds);  // correcte aanroep
                    } else {
                        System.out.print("ID van brouwer om te verwijderen: ");
                        service.deleteBrewer(scanner.nextInt());  // correcte aanroep
                        scanner.nextLine();
                    }
                }
                case 0 -> back = true;
                default -> System.out.println("Ongeldige keuze.");
            }
        }
    }
}
