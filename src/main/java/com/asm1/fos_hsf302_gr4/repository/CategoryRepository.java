package com.asm1.fos_hsf302_gr4.repository;

import com.asm1.fos_hsf302_gr4.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends JpaRepository<Category,Long> {
    boolean existsByName(String name);
}
