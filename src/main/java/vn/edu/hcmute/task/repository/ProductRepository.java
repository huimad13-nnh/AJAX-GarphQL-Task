package vn.edu.hcmute.task.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import vn.edu.hcmute.task.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

	List<Product> findAllByOrderByPriceAsc();

	List<Product> findByCategoryCategoryIdOrderByPriceAsc(Long categoryId);

	Page<Product> findByTitleContainingIgnoreCase(String keyword, Pageable pageable);

	boolean existsByCategoryCategoryId(Long categoryId);
}
