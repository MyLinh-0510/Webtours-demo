package edu.uni.webtours.controller;

import edu.uni.webtours.models.Destination;
import edu.uni.webtours.repository.TourRepository;
import edu.uni.webtours.service.DestinationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private DestinationService destinationService;
    private TourRepository tourRepository;

    @GetMapping("/")
    public String homePage(Model model) {
        System.out.println("HomeController: Đang xử lý request /");

        // Lấy tất cả điểm đến từ database
        List<Destination> destinations = destinationService.findAll();

        // Log để kiểm tra dữ liệu
        if (destinations.isEmpty()) {
            System.out.println("HomeController: Không có điểm đến nào trong database!");
        } else {
            System.out.println("HomeController: Danh sách điểm đến: ");
            destinations.forEach(dest -> System.out.println(dest.getName() + " - Meta: " + dest.getMeta()));
        }

        // Truyền danh sách điểm đến vào model
        model.addAttribute("destinations", destinations);
        return "index"; // Tên file HTML (không cần .html)
    }

    @GetMapping("/register.html")
    public String showRegisterPage() {
        return "register";
    }

    @GetMapping("/login.html")
    public String showLoginPage() {
        return "login";
    }
}

