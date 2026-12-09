package vn.edu.hcmute.task.service.impl;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.task.dto.CategoryInput;
import vn.edu.hcmute.task.entity.Category;
import vn.edu.hcmute.task.repository.CategoryRepository;
import vn.edu.hcmute.task.repository.ProductRepository;
import vn.edu.hcmute.task.service.CategoryService;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

	private final CategoryRepository categoryRepository;
	private final ProductRepository productRepository;

	@Override
	public List<Category> findAll() {
		return categoryRepository.findAll(Sort.by("categoryName"));
	}

	@Override
	public Category findById(Long id) {
		return categoryRepository.findById(id).orElse(null);
	}

	@Override
	public Page<Category> search(String keyword, int page, int size) {
		return categoryRepository.findByCategoryNameContainingIgnoreCase(Pages.keyword(keyword),
				Pages.of(page, size, "categoryId"));
	}

	@Override
	@Transactional
	public Category create(CategoryInput input) {
		Category c = new Category();
		apply(c, input);
		return categoryRepository.save(c);
	}

	@Override
	@Transactional
	public Category update(Long id, CategoryInput input) {
		Category c = categoryRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy category id=" + id));
		apply(c, input);
		return categoryRepository.save(c);
	}

	// Chọn chặn (không cascade): không cho xóa category còn product để tránh mất dữ liệu.
	@Override
	@Transactional
	public boolean delete(Long id) {
		if (!categoryRepository.existsById(id))
			throw new IllegalArgumentException("Không tìm thấy category id=" + id);
		if (productRepository.existsByCategoryCategoryId(id))
			throw new IllegalArgumentException("Không thể xóa: category đang có product");
		categoryRepository.deleteById(id);
		return true;
	}

	private void apply(Category c, CategoryInput input) {
		String name = Pages.requireText(input.categoryName(), "Tên category không được rỗng");
		categoryRepository.findByCategoryNameIgnoreCase(name)
				.filter(other -> !other.getCategoryId().equals(c.getCategoryId()))
				.ifPresent(other -> {
					throw new IllegalArgumentException("Tên category '" + name + "' đã tồn tại");
				});
		Pages.maxLength(name, 255, "Tên category");
		c.setCategoryName(name);
		c.setImages(Pages.maxLength(input.images(), 255, "Ảnh"));
	}
}
