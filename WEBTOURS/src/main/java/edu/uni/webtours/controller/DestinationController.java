package edu.uni.webtours.controller;

import edu.uni.webtours.models.Destination;
import edu.uni.webtours.models.Tour;
import edu.uni.webtours.service.DestinationService;
import edu.uni.webtours.service.TourService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/destinations")
public class DestinationController {
    @Autowired
    private DestinationService destinationService;

    @GetMapping("/{meta}")
    public String getDestinationByMeta(@PathVariable String meta, Model model) {
        List<Destination> destinations = destinationService.findByMeta(meta);
        model.addAttribute("destinations", destinations);

        return "destinations/" + meta; // Tên file HTML phải khớp với tên template
    }

}

