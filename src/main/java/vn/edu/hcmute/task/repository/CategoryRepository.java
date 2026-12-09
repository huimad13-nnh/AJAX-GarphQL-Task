package vn.edu.hcmute.task.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import vn.edu.hcmute.task.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

	Page<Category> findByCategoryNameContainingIgnoreCase(String keyword, Pageable pageable);

	Optional<Category> findByCategoryNameIgnoreCase(String categoryName);
}
