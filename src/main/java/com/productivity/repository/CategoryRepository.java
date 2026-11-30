/** Stores a group of categories and retrieves them by their ID. */

package com.productivity.repository;
import com.productivity.model.Category;

import java.util.HashMap;
import java.util.Collection;

public class CategoryRepository {

    private HashMap<Integer, Category> categories = new HashMap<>();

    // add category
    public void addCategory(Category category) {
        categories.put(category.getId(), category);
    }

    // find category by ID
    public Category getCategoryById(int id) {
        return categories.get(id);
    }

    // get all categories
    public Collection<Category> getAllCategories() {
        return categories.values();
    }

    // remove category
    public void removeCategory(int id) {
        categories.remove(id);
    }
}
