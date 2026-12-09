package vn.edu.hcmute.task.service.impl;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.task.dto.ProductInput;
import vn.edu.hcmute.task.entity.Product;
import vn.edu.hcmute.task.repository.CategoryRepository;
import vn.edu.hcmute.task.repository.ProductRepository;
import vn.edu.hcmute.task.service.ProductService;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

	private final ProductRepository productRepository;
	private final CategoryRepository categoryRepository;

	@Override
	public List<Product> findAllSortedByPrice() {
		return productRepository.findAllByOrderByPriceAsc();
	}

	@Override
	public List<Product> findByCategory(Long categoryId) {
		return productRepository.findByCategoryCategoryIdOrderByPriceAsc(categoryId);
	}

	@Override
	public Product findById(Long id) {
		return productRepository.findById(id).orElse(null);
	}

	@Override
	public Page<Product> search(String keyword, int page, int size) {
		return productRepository.findByTitleContainingIgnoreCase(Pages.keyword(keyword),
				Pages.of(page, size, "productId"));
	}

	@Override
	@Transactional
	public Product create(ProductInput input) {
		Product p = new Product();
		apply(p, input);
		return productRepository.save(p);
	}

	@Override
	@Transactional
	public Product update(Long id, ProductInput input) {
		Product p = productRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Không tìm thấy product id=" + id));
		apply(p, input);
		return productRepository.save(p);
	}

	@Override
	@Transactional
	public boolean delete(Long id) {
		if (!productRepository.existsById(id))
			throw new IllegalArgumentException("Không tìm thấy product id=" + id);
		productRepository.deleteById(id);
		return true;
	}

	private void apply(Product p, ProductInput input) {
		p.setTitle(Pages.maxLength(Pages.requireText(input.title(), "Tên product không được rỗng"), 255, "Tên product"));
		if (input.price() == null || input.price() < 0 || input.price().isNaN())
			throw new IllegalArgumentException("Giá phải >= 0");
		if (input.quantity() != null && input.quantity() < 0)
			throw new IllegalArgumentException("Số lượng phải >= 0");
		p.setPrice(input.price());
		p.setQuantity(input.quantity());
		p.setDescription(Pages.maxLength(input.description(), 2000, "Mô tả"));
		p.setImages(Pages.maxLength(input.images(), 255, "Ảnh"));
		p.setCategory(categoryRepository.findById(input.categoryId())
				.orElseThrow(() -> new IllegalArgumentException("Category id=" + input.categoryId() + " không tồn tại")));
	}
}
