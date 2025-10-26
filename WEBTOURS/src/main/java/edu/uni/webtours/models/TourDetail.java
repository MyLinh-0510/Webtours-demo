package edu.uni.webtours.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "tour_details")
@Getter
@Setter
public class TourDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "tour_id")
    private Tour tour;

    private String amThuc;
    private String doiTuongPhuHop;
    private String suitableFor;
    private String khuyenMai;
}
