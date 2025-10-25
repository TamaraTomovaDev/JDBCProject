package services;

import models.Category;
import repositories.CategoryRepository;

import java.util.List;

public class CategoryService {

    private final CategoryRepository repo;

    // === CONSTRUCTOR ===
    // Maakt een service met een repository.
    public CategoryService(CategoryRepository repo) {
        this.repo = repo;
    }

    // === CREATE ===
    // Voegt één categorie toe via repository.
    public void addCategory(String title) {
        repo.create(title);
    }

    // === CREATE MULTIPLE ===
    // Voegt meerdere categorieën tegelijk toe via repository.
    public void addMultipleCategories(String... titles) {
        repo.createMultiple(titles);
    }

    // === READ ===
    // Haalt alle categorieën op en toont ze.
    public List<Category> getAllCategories() {
        return repo.read();
    }

    // === UPDATE ===
    // Wijzigt de titel van een categorie.
    public void updateCategory(String oldTitle, String newTitle) {
        repo.update(newTitle, oldTitle);
    }

    // === DELETE ===
    // Verwijdert één categorie.
    public void removeCategory(String title) {
        repo.delete(title);
    }

    // === DELETE MULTIPLE ===
    // Verwijdert meerdere categorieën tegelijk.
    public void removeMultipleCategories(int... ids) {
        repo.deleteMultiple(ids);
    }

    // === FIND BY NAME ===
    // Zoekt categorieën op naam.
    public List<Category> findCategoryByName(String keyword) {
        return repo.findByName(keyword);
    }
}
