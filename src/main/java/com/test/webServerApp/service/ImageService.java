package com.test.webServerApp.service;

import com.test.webServerApp.model.Image;
import com.test.webServerApp.repository.ImageRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
//import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ImageService {

    private final ImageRepository imageRepository;

    //@Value("${app.upload.dir}")
    //private String uploadDir;

    public List<Image> getAllImages() {
        return imageRepository.findAll();
    }

    public Image getImageById(Long id) {
        return imageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Image not found with id: " + id));
    }

    @Transactional
    public Image postImage(Image image) {
        return imageRepository.save(image);
    }

}
