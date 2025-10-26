package edu.uni.webtours.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "tours")
@Getter
@Setter
public class Tour {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "maTour", length = 10)
    private String maTour;

    @Column(name = "tenTour", length = 255)
    private String tenTour;

    @Column(name = "moTa", columnDefinition = "TEXT")
    private String moTa;

    @Column(name = "loaiTour", length = 255)
    private String loaiTour;

    @Column(name = "chiPhi", precision = 10, scale = 3)
    private BigDecimal chiPhi;

    @Column(name = "thoiGian", length = 50)
    private String thoiGian;

    @Column(name = "diemXuatPhat", length = 255)
    private String diemXuatPhat;

    @Column(name = "diemDen", length = 255)
    private String diemDen;

    @Column(name = "phuongTien", length = 255)
    private String phuongTien;

    @OneToMany(mappedBy = "tour", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TourImage> images = new ArrayList<>();

    @Column(name = "trangThai", length = 50)
    private String trangThai;

    @Column(name = "ngayKhoiHanh")
    private LocalDate ngayKhoiHanh;

    @Column(name = "ngayKetThuc")
    private LocalDate ngayKetThuc;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "DestinationId") // Khóa ngoại tới bảng `destination`
    private Destination destination;


    @OneToMany(mappedBy = "tour", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TourBooking> bookings = new ArrayList<>();

    @OneToOne(mappedBy = "tour", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private TourDetail detail;

    @OneToMany(mappedBy = "tour", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TourItinerary> itineraries = new ArrayList<>();


    public String getFormattedChiPhi() {
        DecimalFormat formatter = new DecimalFormat("#,###");
        return formatter.format(chiPhi) + " đ";
    }


}

