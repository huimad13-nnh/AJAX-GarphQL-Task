package vn.edu.hcmute.task.dto;

public record ProductInput(String title, String description, Double price, Integer quantity,
		String images, Long categoryId) {
}
