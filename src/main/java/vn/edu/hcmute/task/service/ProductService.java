package vn.edu.hcmute.task.service;

import java.util.List;

import org.springframework.data.domain.Page;

import vn.edu.hcmute.task.dto.ProductInput;
import vn.edu.hcmute.task.entity.Product;

public interface ProductService {

	List<Product> findAllSortedByPrice();

	List<Product> findByCategory(Long categoryId);

	Product findById(Long id);

	Page<Product> search(String keyword, int page, int size);

	Product create(ProductInput input);

	Product update(Long id, ProductInput input);

	boolean delete(Long id);
}
