package vn.edu.hcmute.task.graphql;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.task.dto.ProductInput;
import vn.edu.hcmute.task.entity.Product;
import vn.edu.hcmute.task.service.ProductService;

@Controller
@RequiredArgsConstructor
public class ProductGraphQLController {

	private final ProductService productService;

	@QueryMapping
	public List<Product> productsSortedByPrice() {
		return productService.findAllSortedByPrice();
	}

	@QueryMapping
	public List<Product> productsByCategory(@Argument Long categoryId) {
		return productService.findByCategory(categoryId);
	}

	@QueryMapping
	public Product productById(@Argument Long id) {
		return productService.findById(id);
	}

	@QueryMapping
	public Page<Product> searchProducts(@Argument String keyword, @Argument int page, @Argument int size) {
		return productService.search(keyword, page, size);
	}

	@MutationMapping
	public Product createProduct(@Argument ProductInput input) {
		return productService.create(input);
	}

	@MutationMapping
	public Product updateProduct(@Argument Long id, @Argument ProductInput input) {
		return productService.update(id, input);
	}

	@MutationMapping
	public boolean deleteProduct(@Argument Long id) {
		return productService.delete(id);
	}

	@SchemaMapping(typeName = "Product", field = "id")
	public Long id(Product product) {
		return product.getProductId();
	}
}
