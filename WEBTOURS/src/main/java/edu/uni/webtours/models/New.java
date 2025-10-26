package edu.uni.webtours.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "news")
public class New {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String discription;
    @Column(columnDefinition = "TEXT")
    private String detail;
    private String image; // Tên file ảnh (vd: pho_co_hoi_an.jpg)
}
