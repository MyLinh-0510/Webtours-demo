package edu.uni.webtours.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "tour_images")
@Getter
@Setter
public class TourImage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "image_path", length = 255)
    private String imagePath; // Đường dẫn hoặc tên file ảnh (ví dụ: "image1.jpg")

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tour_id", nullable = false)
    private Tour tour; // Quan hệ nhiều-một với Tour

    @Column(name = "is_main_image")
    private boolean isMainImage; // Cờ để xác định ảnh chính (ảnh lớn)
}