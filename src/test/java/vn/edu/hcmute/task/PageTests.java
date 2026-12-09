package vn.edu.hcmute.task;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PageTests {

	@Autowired
	Environment env;

	final HttpClient http = HttpClient.newHttpClient();

	HttpResponse<String> send(HttpRequest.Builder req) throws Exception {
		return http.send(req.build(), HttpResponse.BodyHandlers.ofString());
	}

	URI url(String path) {
		return URI.create("http://localhost:" + env.getProperty("local.server.port") + path);
	}

	@Test
	void homePageRendersLayoutWithoutData() throws Exception {
		HttpResponse<String> res = send(HttpRequest.newBuilder(url("/")));
		assertThat(res.statusCode()).isEqualTo(200);
		assertThat(res.body()).contains("/js/graphql.js", "/js/home.js", "id=\"productGrid\"", "Admin Category")
				.doesNotContain("iPhone"); // dữ liệu không render server-side
	}

	@Test
	void adminCategoryPageRenders() throws Exception {
		HttpResponse<String> res = send(HttpRequest.newBuilder(url("/admin/categories")));
		assertThat(res.statusCode()).isEqualTo(200);
		assertThat(res.body()).contains("/js/graphql.js", "/js/admin-category.js", "id=\"categoryModal\"", "id=\"pagination\"");
	}

	@Test
	void adminProductPageRenders() throws Exception {
		HttpResponse<String> res = send(HttpRequest.newBuilder(url("/admin/products")));
		assertThat(res.statusCode()).isEqualTo(200);
		assertThat(res.body()).contains("/js/graphql.js", "/js/admin-product.js", "id=\"productModal\"", "id=\"categorySelect\"");
	}

	@Test
	void staticJsServed() throws Exception {
		assertThat(send(HttpRequest.newBuilder(url("/js/home.js"))).statusCode()).isEqualTo(200);
		assertThat(send(HttpRequest.newBuilder(url("/js/graphql.js"))).statusCode()).isEqualTo(200);
		assertThat(send(HttpRequest.newBuilder(url("/js/admin-category.js"))).statusCode()).isEqualTo(200);
		assertThat(send(HttpRequest.newBuilder(url("/js/admin-product.js"))).statusCode()).isEqualTo(200);
	}

	@Test
	void graphqlOverHttp() throws Exception {
		HttpResponse<String> res = send(HttpRequest.newBuilder(url("/graphql"))
				.header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString("{\"query\":\"{ productsSortedByPrice { title price } }\"}")));
		assertThat(res.statusCode()).isEqualTo(200);
		assertThat(res.body()).contains("\"productsSortedByPrice\"").doesNotContain("\"errors\"");
	}
}
