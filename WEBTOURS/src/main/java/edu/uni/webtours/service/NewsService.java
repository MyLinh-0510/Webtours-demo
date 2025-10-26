package edu.uni.webtours.service;

import edu.uni.webtours.models.New;
import edu.uni.webtours.repository.NewsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class NewsService {
    @Autowired
    private NewsRepository newsRepository;
//    @Autowired
//    private NewsDetailRepository newsDetailRepository; // Thêm Repository mới


    public List<New> getAllNews() {
        return newsRepository.findAll();
    }

    public Optional<New> getNewsById(Long id) {
        return newsRepository.findById(id);
    }

    public void saveNews(New news) {
        newsRepository.save(news);
    }

//    public Optional<NewsDetail> getNewsDetailById(Long id) {
//        return newsDetailRepository.findById(id);
//    }

    public List<New> getRelatedNews(Long mainNewsId) {
        return newsRepository.findByIdNot(mainNewsId); // Sử dụng phương thức tùy chỉnh từ repository
    }


}
