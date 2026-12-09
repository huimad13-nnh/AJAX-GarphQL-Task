package vn.edu.hcmute.task.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import vn.edu.hcmute.task.entity.Category;
import vn.edu.hcmute.task.entity.Product;
import vn.edu.hcmute.task.repository.CategoryRepository;
import vn.edu.hcmute.task.repository.ProductRepository;

// Seed dữ liệu test, chỉ chạy khi DB trống (ddl-auto=update giữ dữ liệu giữa các lần chạy).
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

	private final CategoryRepository categoryRepository;
	private final ProductRepository productRepository;

	@Override
	public void run(String... args) {
		if (categoryRepository.count() > 0) return;

		Category phone = categoryRepository.save(Category.builder().categoryName("Điện thoại").build());
		Category laptop = categoryRepository.save(Category.builder().categoryName("Laptop").build());
		Category acc = categoryRepository.save(Category.builder().categoryName("Phụ kiện").build());

		Object[][] data = {
			{ "iPhone 15", 22990000d, phone }, { "Samsung Galaxy S24", 19990000d, phone },
			{ "Xiaomi Redmi Note 13", 4890000d, phone }, { "OPPO Reno 11", 10490000d, phone },
			{ "MacBook Air M3", 27990000d, laptop }, { "Dell Inspiron 15", 15490000d, laptop },
			{ "ASUS TUF Gaming F15", 18990000d, laptop }, { "Lenovo IdeaPad Slim 3", 11990000d, laptop },
			{ "Tai nghe AirPods Pro 2", 5490000d, acc }, { "Sạc dự phòng Anker 10000mAh", 690000d, acc },
			{ "Chuột Logitech M331", 350000d, acc }, { "Bàn phím cơ AKKO 3068", 1490000d, acc },
		};
		for (Object[] d : data) {
			productRepository.save(Product.builder()
					.title((String) d[0]).price((Double) d[1]).quantity(10)
					.description("Mô tả " + d[0]).category((Category) d[2]).build());
		}
	}
}
