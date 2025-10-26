package edu.uni.webtours.controller;

import edu.uni.webtours.models.New;
import edu.uni.webtours.repository.NewsRepository;
import edu.uni.webtours.service.NewsService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/news")

public class NewsController {

    private final NewsRepository newsRepository;
    private final NewsService newsService;

    public NewsController(NewsRepository newsRepository, NewsService newsService) {
        this.newsRepository = newsRepository;
        this.newsService = newsService;
    }

    @GetMapping
    public String getNewsPage(Model model) {
        List<New> newsList = newsRepository.findAll();// Lấy danh sách tin tức từ database
        model.addAttribute("newsList", newsList); // Gửi danh sách tới Thymeleaf
        return "news"; // Trả về trang news.html
    }
    @GetMapping("/images/{imageName}")
    public ResponseEntity<Resource> getImage(@PathVariable String imageName) {
        Path path = Paths.get("src/main/resources/static/images/", imageName);
        Resource resource = new FileSystemResource(path);

        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG) // Hoặc MediaType.IMAGE_PNG nếu ảnh PNG
                .body(resource);
    }


    @GetMapping("/{id}")
    public String getNewsDetail(@PathVariable Long id, Model model) {
        Optional<New> news = newsService.getNewsById(id);
        List<New> relatedNews = newsService.getRelatedNews(id);
        if (news.isEmpty()) { // Kiểm tra nếu không tìm thấy tin tức
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tin tức không tồn tại");
        }

        model.addAttribute("news", news.get());
        model.addAttribute("relatedNews", relatedNews);
        return "news-detail";
    }
}