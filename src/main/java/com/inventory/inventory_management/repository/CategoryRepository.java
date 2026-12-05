
package com.inventory.inventory_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.inventory.inventory_management.entity.Category;

public interface CategoryRepository
        extends JpaRepository<Category, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
