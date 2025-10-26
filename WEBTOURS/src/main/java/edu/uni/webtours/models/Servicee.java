package edu.uni.webtours.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.text.DecimalFormat;

@Entity
@Table(name = "servicee")
@Getter
@Setter
public class Servicee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "detail_title", nullable = false)
    private String detailTitle;

    @Column(name = "detail_description", nullable = false, columnDefinition = "TEXT")
    private String detailDescription;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal price;

    @Column(nullable = false)
    private String availability;

    @Column(nullable = false)
    private String image;

    public String getFormattedPrice() {
        DecimalFormat formatter = new DecimalFormat("#,###");
        return formatter.format(price) + " đ";
    }

}