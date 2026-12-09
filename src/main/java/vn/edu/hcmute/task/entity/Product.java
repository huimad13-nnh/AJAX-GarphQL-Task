package vn.edu.hcmute.task.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "products")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long productId;

	@Column(nullable = false)
	private String title;

	@Column(length = 2000)
	private String description;

	@Column(nullable = false)
	private double price;

	private Integer quantity;

	private String images;

	private LocalDateTime createDate;

	@ManyToOne
	@JoinColumn(name = "category_id")
	private Category category;

	@PrePersist
	void onCreate() {
		if (createDate == null) createDate = LocalDateTime.now();
	}
}
