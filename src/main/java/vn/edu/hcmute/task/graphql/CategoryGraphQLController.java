package vn.edu.hcmute.task.graphql;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.task.dto.CategoryInput;
import vn.edu.hcmute.task.entity.Category;
import vn.edu.hcmute.task.entity.Product;
import vn.edu.hcmute.task.service.CategoryService;
import vn.edu.hcmute.task.service.ProductService;

@Controller
@RequiredArgsConstructor
public class CategoryGraphQLController {

	private final CategoryService categoryService;
	private final ProductService productService;

	@QueryMapping
	public List<Category> categories() {
		return categoryService.findAll();
	}

	@QueryMapping
	public Category categoryById(@Argument Long id) {
		return categoryService.findById(id);
	}

	@QueryMapping
	public Page<Category> searchCategories(@Argument String keyword, @Argument int page, @Argument int size) {
		return categoryService.search(keyword, page, size);
	}

	@MutationMapping
	public Category createCategory(@Argument CategoryInput input) {
		return categoryService.create(input);
	}

	@MutationMapping
	public Category updateCategory(@Argument Long id, @Argument CategoryInput input) {
		return categoryService.update(id, input);
	}

	@MutationMapping
	public boolean deleteCategory(@Argument Long id) {
		return categoryService.delete(id);
	}

	@SchemaMapping(typeName = "Category", field = "id")
	public Long id(Category category) {
		return category.getCategoryId();
	}

	// shortcut: 1 query/category (N+1), đổi sang @BatchMapping nếu list nhiều category kèm products.
	@SchemaMapping(typeName = "Category", field = "products")
	public List<Product> products(Category category) {
		return productService.findByCategory(category.getCategoryId());
	}
}
