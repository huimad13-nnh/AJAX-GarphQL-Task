package vn.edu.hcmute.task.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

// Chỉ trả view; dữ liệu do Ajax -> /graphql nạp.
@Controller
@RequestMapping("/admin")
public class AdminController {

	@GetMapping("/categories")
	public String categories() {
		return "admin/categories";
	}

	@GetMapping("/products")
	public String products() {
		return "admin/products";
	}
}
