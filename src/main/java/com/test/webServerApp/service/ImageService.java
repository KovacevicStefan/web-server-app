package com.test.webServerApp.service;

import com.test.webServerApp.exception.ResourceNotFoundException;
import com.test.webServerApp.model.Image;
import com.test.webServerApp.repository.ImageRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Stream;

@Service
public class ImageService {

    private static final long MAX_IMAGE_SIZE_BYTES = 10L * 1024 * 1024;
    private static final long MAX_IMAGE_PIXELS = 50_000_000L;

    private final ImageRepository imageRepository;
    private final Path uploadDirectory;

    public ImageService(
            ImageRepository imageRepository,
            @Value("${app.images.directory:/var/www/site-images}") String uploadDirectory) {
        this.imageRepository = imageRepository;
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }

    public List<Image> getAllImages() {
        return imageRepository.findAll();
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void registerImagesAlreadyOnDisk() {
        try {
            Files.createDirectories(uploadDirectory);
            List<Image> unregisteredImages = new ArrayList<>();

            try (Stream<Path> files = Files.list(uploadDirectory)) {
                for (Path file : files.sorted().toList()) {
                    if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
                        continue;
                    }

                    String filename = file.getFileName().toString();
                    if (!isSupportedImageFilename(filename)) {
                        continue;
                    }

                    String imageUrl = "/images/" + filename;
                    if (imageRepository.existsByUrl(imageUrl)) {
                        continue;
                    }

                    Image image = new Image();
                    image.setUrl(imageUrl);
                    image.setCreationDate(Files.getLastModifiedTime(file, LinkOption.NOFOLLOW_LINKS)
                            .toInstant()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime());
                    unregisteredImages.add(image);
                }
            }

            imageRepository.saveAll(unregisteredImages);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not register existing image files in " + uploadDirectory, exception);
        }
    }

    public Image getImageById(Long id) {
        return imageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Image not found with id: " + id));
    }

    @Transactional
    public Image uploadImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An image file is required");
        }
        if (file.getSize() > MAX_IMAGE_SIZE_BYTES) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Image must be 10 MB or smaller");
        }

        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not read uploaded image", exception);
        }
        if (content.length > MAX_IMAGE_SIZE_BYTES) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Image must be 10 MB or smaller");
        }

        ImageFormat format = validateImage(content);
        String filename = UUID.randomUUID() + format.extension();
        Path destination = uploadDirectory.resolve(filename).normalize();
        if (!destination.startsWith(uploadDirectory)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid image filename");
        }

        try {
            Files.createDirectories(uploadDirectory);
            Files.write(destination, content, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Could not store uploaded image", exception);
        }

        Image image = new Image();
        image.setUrl("/images/" + filename);
        image.setCreationDate(LocalDateTime.now());

        try {
            return imageRepository.saveAndFlush(image);
        } catch (DataAccessException exception) {
            try {
                Files.deleteIfExists(destination);
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            throw exception;
        }
    }

    private ImageFormat validateImage(byte[] content) {
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(content))) {
            if (input == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uploaded file is not a supported image");
            }

            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uploaded file is not a supported image");
            }

            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                String formatName = reader.getFormatName().toLowerCase(Locale.ROOT);
                ImageFormat format = switch (formatName) {
                    case "jpeg", "jpg" -> new ImageFormat(".jpg");
                    case "png" -> new ImageFormat(".png");
                    case "gif" -> new ImageFormat(".gif");
                    default -> throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Only JPEG, PNG, and GIF images are supported");
                };

                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0 || (long) width * height > MAX_IMAGE_PIXELS) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Image dimensions are too large");
                }
                return format;
            } finally {
                reader.dispose();
            }
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uploaded file is not a valid image", exception);
        }
    }

    private boolean isSupportedImageFilename(String filename) {
        int extensionIndex = filename.lastIndexOf('.');
        if (extensionIndex < 0) {
            return false;
        }

        return switch (filename.substring(extensionIndex).toLowerCase(Locale.ROOT)) {
            case ".jpg", ".jpeg", ".png", ".gif" -> true;
            default -> false;
        };
    }

    private record ImageFormat(String extension) {
    }
}
