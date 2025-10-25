package services;

import models.Beer;
import repositories.BeerRepository;

import java.util.List;

public class BeerService {

    private final BeerRepository repo;

    // === CONSTRUCTOR ===
    // Maakt een service met een repository.
    public BeerService(BeerRepository repo) {
        this.repo = repo;
    }

    // === CREATE ===
    // Voeg één bier toe via repository.
    public void create(Beer beer) {
        repo.create(beer);
    }

    // === CREATE MULTIPLE ===
    // Voeg meerdere bieren tegelijk toe via repository.
    public void createMultiple(List<Beer> beers) {
        repo.createMultiple(beers);
    }

    // === READ ===
    // Haal alle bieren op en toon ze netjes.
    public List<Beer> read() {
        return repo.read();
    }

    // === UPDATE ===
    // Werk een bestaand bier bij op basis van ID.
    public void update(Beer beer) {
        repo.update(beer);
    }

    // === DELETE ===
    // Verwijder één bier op basis van ID.
    public void delete(int id) {
        repo.delete(id);
    }

    // === DELETE MULTIPLE ===
    // Verwijder meerdere bieren tegelijk.
    public void deleteMultiple(int... ids) {
        repo.deleteMultiple(ids);
    }

    // === FIND BY NAME ===
    // Zoek bieren op naam (gedeelte van de naam).
    public List<Beer> findByName(String namePart) {
        return repo.searchByName(namePart);
    }
}
