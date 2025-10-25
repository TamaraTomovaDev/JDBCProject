package services;

import models.Brewer;
import repositories.BrewerRepository;

import java.util.List;

public class BrewerService {

    private final BrewerRepository repo;

    // === CONSTRUCTOR MET REPOSITORY ===
    public BrewerService(BrewerRepository repo) {
        this.repo = repo;
    }

    // === CREATE ===
    public void addBrewer(String name, String address, String zip, String city, int turnover) {
        repo.create(name, address, zip, city, turnover);
    }

    // === READ ===
    public List<Brewer> getAllBrewers() {
        return repo.read();
    }

    // === UPDATE ===
    public void updateBrewer(int id, String name, String address, String zip, String city, int turnover) {
        repo.update(id, name, address, zip, city, turnover);
    }

    // === DELETE ===
    public void deleteBrewer(int id) {
        repo.delete(id);
    }

    // === DELETE MULTIPLE ===
    public void deleteMultipleBrewers(int... ids) {
        repo.deleteMultiple(ids);
    }

    // === FIND BY NAME ===
    public List<Brewer> findBrewerByName(String name) {
        return repo.findByName(name);
    }
}
