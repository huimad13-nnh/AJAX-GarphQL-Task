package vn.edu.hcmute.task.service.impl;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

final class Pages {

	private Pages() {
	}

	// Chặn page âm / size quá lớn từ client.
	static PageRequest of(int page, int size, String sortBy) {
		return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by(sortBy).descending());
	}

	static String keyword(String keyword) {
		return keyword == null ? "" : keyword.trim();
	}

	static String maxLength(String value, int max, String field) {
		if (value != null && value.length() > max)
			throw new IllegalArgumentException(field + " tối đa " + max + " ký tự");
		return value;
	}

	static String requireText(String value, String message) {
		if (value == null || value.isBlank()) throw new IllegalArgumentException(message);
		return value.trim();
	}
}
