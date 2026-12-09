package vn.edu.hcmute.task.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// Chỉ trả view; dữ liệu do Ajax -> /graphql nạp.
@Controller
public class HomeController {

	@GetMapping("/")
	public String home() {
		return "home";
	}
}
