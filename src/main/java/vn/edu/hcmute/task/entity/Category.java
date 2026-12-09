package vn.edu.hcmute.task.entity;

import jakarta.persistence.*;
import lombok.*;

// Chỉ map 1 chiều (Product -> Category) để tránh vòng lặp; Category.products resolve ở GraphQL layer.
@Entity
@Table(name = "categories")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Category {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long categoryId;

	@Column(nullable = false, unique = true)
	private String categoryName;

	private String images;
}
