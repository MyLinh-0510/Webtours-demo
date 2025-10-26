package edu.uni.webtours.controller;

import edu.uni.webtours.models.Servicee;
import edu.uni.webtours.service.ServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.Optional;

@Controller
@RequestMapping("/service")
public class ServiceController {
    @Autowired
    private ServiceService serviceService;

    @GetMapping
    public String getAllServices(Model model) {
        model.addAttribute("services", serviceService.getAllServices());
        model.addAttribute("serviceTypes", serviceService.getAllServiceTypes());
        model.addAttribute("pageTitle", "Danh sách dịch vụ");
        return "service";
    }

    @GetMapping("/{id}")
    public String getServiceDetail(@PathVariable Integer id, Model model) {
        Optional<Servicee> service = serviceService.getServiceById(id);
        if (service.isEmpty()) {
            return "redirect:/service";
        }

        model.addAttribute("service", service.get());
        model.addAttribute("otherServices", serviceService.getOtherServices(id));
        model.addAttribute("pageTitle", service.get().getClass() + " | Chi tiết");

        return "service-detail";
    }
}