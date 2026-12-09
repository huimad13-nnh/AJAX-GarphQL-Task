package vn.edu.hcmute.task.service;

import java.util.List;

import org.springframework.data.domain.Page;

import vn.edu.hcmute.task.dto.CategoryInput;
import vn.edu.hcmute.task.entity.Category;

public interface CategoryService {

	List<Category> findAll();

	Category findById(Long id);

	Page<Category> search(String keyword, int page, int size);

	Category create(CategoryInput input);

	Category update(Long id, CategoryInput input);

	boolean delete(Long id);
}
