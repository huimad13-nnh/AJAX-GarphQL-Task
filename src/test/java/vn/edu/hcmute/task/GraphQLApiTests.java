package vn.edu.hcmute.task;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.ExecutionGraphQlService;
import org.springframework.graphql.test.tester.ExecutionGraphQlServiceTester;

@SpringBootTest
class GraphQLApiTests {

	@Autowired
	ExecutionGraphQlService graphQlService;

	ExecutionGraphQlServiceTester tester() {
		return ExecutionGraphQlServiceTester.create(graphQlService);
	}

	@Test
	void productsSortedByPriceAscending() {
		List<Double> prices = tester().document("{ productsSortedByPrice { price category { categoryName } } }")
				.execute().path("productsSortedByPrice[*].price").entityList(Double.class).get();
		assertThat(prices).hasSize(12).isSorted();
	}

	@Test
	void productsByCategoryAndNestedProducts() {
		String id = tester().document("{ categories { id categoryName products { title } } }")
				.execute().path("categories[0].id").entity(String.class).get();
		List<Double> prices = tester().document("query($id: ID!){ productsByCategory(categoryId: $id) { price } }")
				.variable("id", id).execute().path("productsByCategory[*].price").entityList(Double.class).get();
		assertThat(prices).hasSize(4).isSorted();
	}

	@Test
	void searchPaging() {
		tester().document("{ searchProducts(keyword: \"o\", page: 0, size: 5) { content { id title } totalElements totalPages number size } }")
				.execute().path("searchProducts.size").entity(Integer.class).isEqualTo(5)
				.path("searchProducts.content").entityList(Object.class).hasSizeLessThan(6);
	}

	@Test
	void categoryCrudAndValidation() {
		String create = "mutation($in: CategoryInput!){ createCategory(input: $in) { id categoryName } }";
		String id = tester().document(create).variable("in", Map.of("categoryName", "Test <b>"))
				.execute().path("createCategory.id").entity(String.class).get();

		// trùng tên (khác hoa/thường)
		tester().document(create).variable("in", Map.of("categoryName", "test <B>")).execute()
				.errors().expect(e -> e.getMessage().contains("đã tồn tại")).verify();
		// tên rỗng
		tester().document(create).variable("in", Map.of("categoryName", "  ")).execute()
				.errors().expect(e -> e.getMessage().contains("không được rỗng")).verify();

		tester().document("mutation($id: ID!){ updateCategory(id: $id, input: {categoryName: \"Renamed\"}) { categoryName } }")
				.variable("id", id).execute().path("updateCategory.categoryName").entity(String.class).isEqualTo("Renamed");
		tester().document("mutation($id: ID!){ deleteCategory(id: $id) }")
				.variable("id", id).execute().path("deleteCategory").entity(Boolean.class).isEqualTo(true);
	}

	@Test
	void deleteCategoryWithProductsIsBlocked() {
		String id = tester().document("{ categories { id } }").execute().path("categories[0].id").entity(String.class).get();
		tester().document("mutation($id: ID!){ deleteCategory(id: $id) }").variable("id", id).execute()
				.errors().expect(e -> e.getMessage().contains("đang có product")).verify();
	}

	@Test
	void productCrudAndValidation() {
		String catId = tester().document("{ categories { id } }").execute().path("categories[0].id").entity(String.class).get();
		String create = "mutation($in: ProductInput!){ createProduct(input: $in) { id title price category { id } } }";

		String id = tester().document(create)
				.variable("in", Map.of("title", "Sp test", "price", 1000.0, "quantity", 2, "categoryId", catId))
				.execute().path("createProduct.category.id").entity(String.class).isEqualTo(catId)
				.path("createProduct.id").entity(String.class).get();

		tester().document(create).variable("in", Map.of("title", "X", "price", -1.0, "categoryId", catId)).execute()
				.errors().expect(e -> e.getMessage().contains("Giá phải >= 0")).verify();
		tester().document(create).variable("in", Map.of("title", "X", "price", 1.0, "categoryId", "99999")).execute()
				.errors().expect(e -> e.getMessage().contains("không tồn tại")).verify();

		tester().document("mutation($id: ID!, $in: ProductInput!){ updateProduct(id: $id, input: $in) { price } }")
				.variable("id", id).variable("in", Map.of("title", "Sp test 2", "price", 2000.0, "categoryId", catId))
				.execute().path("updateProduct.price").entity(Double.class).isEqualTo(2000.0);
		tester().document("mutation($id: ID!){ deleteProduct(id: $id) }").variable("id", id).execute()
				.path("deleteProduct").entity(Boolean.class).isEqualTo(true);
		tester().document("query($id: ID!){ productById(id: $id) { id } }").variable("id", id).execute()
				.path("productById").valueIsNull();
	}

	@Test
	void invalidInputsGiveReadableErrors() {
		tester().document("{ productById(id: \"abc\") { id } }").execute()
				.errors().expect(e -> e.getMessage().contains("không hợp lệ cho tham số: id")).verify();
		tester().document("mutation($in: CategoryInput!){ createCategory(input: $in) { id } }")
				.variable("in", Map.of("categoryName", "x".repeat(300))).execute()
				.errors().expect(e -> e.getMessage().contains("tối đa 255 ký tự")).verify();
		// page âm / size quá lớn bị chặn
		tester().document("{ searchProducts(page: -3, size: 100000) { number size } }").execute()
				.path("searchProducts.number").entity(Integer.class).isEqualTo(0)
				.path("searchProducts.size").entity(Integer.class).isEqualTo(100);
	}

	@Test
	void htmlInNameIsStoredAsPlainText() {
		String name = "<script>alert(1)</script>";
		String id = tester().document("mutation($in: CategoryInput!){ createCategory(input: $in) { id categoryName } }")
				.variable("in", Map.of("categoryName", name)).execute()
				.path("createCategory.categoryName").entity(String.class).isEqualTo(name)
				.path("createCategory.id").entity(String.class).get();
		tester().document("mutation($id: ID!){ deleteCategory(id: $id) }").variable("id", id).execute()
				.path("deleteCategory").entity(Boolean.class).isEqualTo(true);
	}
}
