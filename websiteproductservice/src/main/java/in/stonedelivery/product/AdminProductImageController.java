
package in.stonedelivery.product;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.imageio.ImageIO;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/products/{productId}/images")
public class AdminProductImageController {

    private static final long MAX_FILE_SIZE = 5L * 1024L * 1024L;
    private static final int MAX_FILES_PER_REQUEST = 8;
    private static final long MAX_IMAGE_PIXELS = 20_000_000L;

    private static final String IMAGE_URL_PREFIX = "/uploads/products/";

    private final ProductRepository productRepository;

    private final Path uploadRoot = Paths.get("uploads", "products")
            .toAbsolutePath()
            .normalize();

    public AdminProductImageController(
            ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /*
     * Upload product images.
     *
     * POST /api/admin/products/{productId}/images/upload
     *
     * Request type: multipart/form-data
     * Form field: images
     */
    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadImages(
            @PathVariable String productId,
            @RequestPart("images") MultipartFile[] files) {

        if (!isSafeProductId(productId)) {
            return ResponseEntity.badRequest()
                    .body("Invalid product ID.");
        }

        Product product = productRepository.findById(productId)
                .orElse(null);

        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        if (files == null || files.length == 0) {
            return ResponseEntity.badRequest()
                    .body("Please select at least one image.");
        }

        if (files.length > MAX_FILES_PER_REQUEST) {
            return ResponseEntity.badRequest()
                    .body("You can upload a maximum of 8 images at a time.");
        }

        Path productDirectory = uploadRoot.resolve(productId).normalize();

        if (!productDirectory.startsWith(uploadRoot)) {
            return ResponseEntity.badRequest()
                    .body("Invalid image storage path.");
        }

        List<Path> savedFiles = new ArrayList<>();

        try {
            Files.createDirectories(productDirectory);

            List<String> imageUrls = product.getImages() == null
                    ? new ArrayList<>()
                    : new ArrayList<>(product.getImages());

            for (MultipartFile file : files) {

                if (file == null || file.isEmpty()) {
                    continue;
                }

                // Validate file size.
                if (file.getSize() > MAX_FILE_SIZE) {
                    cleanup(savedFiles);

                    return ResponseEntity.badRequest()
                            .body("Each image must be 5 MB or smaller.");
                }

                // Validate image content type.
                String contentType = file.getContentType();

                boolean isPng = MediaType.IMAGE_PNG_VALUE
                        .equalsIgnoreCase(contentType);

                boolean isJpeg = MediaType.IMAGE_JPEG_VALUE
                        .equalsIgnoreCase(contentType);

                if (!isPng && !isJpeg) {
                    cleanup(savedFiles);

                    return ResponseEntity.badRequest()
                            .body("Only JPEG and PNG images are supported.");
                }

                // Verify that the uploaded file is a readable image.
                BufferedImage image;

                try (var inputStream = file.getInputStream()) {
                    image = ImageIO.read(inputStream);
                }

                if (image == null) {
                    cleanup(savedFiles);

                    return ResponseEntity.badRequest()
                            .body("The uploaded file is not a valid image.");
                }

                // Prevent excessively large images.
                long pixels = (long) image.getWidth() * image.getHeight();

                if (pixels <= 0 || pixels > MAX_IMAGE_PIXELS) {
                    cleanup(savedFiles);

                    return ResponseEntity.badRequest()
                            .body("Image dimensions are too large.");
                }

                // Generate a unique filename.
                String extension = isPng ? ".png" : ".jpg";

                String fileName = UUID.randomUUID() + extension;

                Path target = productDirectory.resolve(fileName).normalize();

                if (!target.startsWith(productDirectory)) {
                    cleanup(savedFiles);

                    return ResponseEntity.badRequest()
                            .body("Invalid image filename.");
                }

                // Save image to uploads/products/{productId}/
                try (var inputStream = file.getInputStream()) {
                    Files.copy(inputStream, target);
                }

                savedFiles.add(target);

                // Save public image URL.
                String imageUrl = IMAGE_URL_PREFIX
                        + productId
                        + "/"
                        + fileName;

                imageUrls.add(imageUrl);
            }

            if (savedFiles.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("No valid images were selected.");
            }

            // Update product image gallery.
            product.setImages(imageUrls);

            Product updatedProduct = productRepository.save(product);

            return ResponseEntity.ok(updatedProduct);

        } catch (IOException exception) {

            cleanup(savedFiles);

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unable to save product images.");

        } catch (RuntimeException exception) {

            cleanup(savedFiles);

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unable to update the product image gallery.");
        }
    }

    /*
     * Delete a product image.
     *
     * DELETE /api/admin/products/{productId}/images?imageUrl=...
     */
    @DeleteMapping
    public ResponseEntity<?> deleteImage(
            @PathVariable String productId,
            @RequestParam("imageUrl") String imageUrl) {

        if (!isSafeProductId(productId)
                || imageUrl == null
                || imageUrl.isBlank()) {

            return ResponseEntity.badRequest()
                    .body("A valid product ID and image URL are required.");
        }

        Product product = productRepository.findById(productId)
                .orElse(null);

        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        String productImagePrefix = IMAGE_URL_PREFIX + productId + "/";

        // Ensure the image belongs to this product.
        if (!imageUrl.startsWith(productImagePrefix)
                || imageUrl.contains("..")
                || imageUrl.contains("\\")
                || imageUrl.contains("?")
                || imageUrl.contains("#")) {

            return ResponseEntity.badRequest()
                    .body("Image URL does not belong to this product.");
        }

        List<String> imageUrls = product.getImages() == null
                ? new ArrayList<>()
                : new ArrayList<>(product.getImages());

        if (!imageUrls.remove(imageUrl)) {
            return ResponseEntity.notFound().build();
        }

        Path productDirectory = uploadRoot.resolve(productId).normalize();

        Path imagePath = uploadRoot.resolve(
                imageUrl.substring(IMAGE_URL_PREFIX.length())
        ).normalize();

        if (!imagePath.startsWith(productDirectory)) {
            return ResponseEntity.badRequest()
                    .body("Invalid image storage path.");
        }

        try {
            product.setImages(imageUrls);

            Product updatedProduct = productRepository.save(product);

            Files.deleteIfExists(imagePath);

            return ResponseEntity.ok(updatedProduct);

        } catch (IOException exception) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Image was removed from the gallery, but its file could not be deleted.");
        }
    }

    /*
     * Validate product ID before using it in a filesystem path.
     */
    private boolean isSafeProductId(String productId) {

        return productId != null
                && productId.matches("[A-Za-z0-9_-]{1,100}");
    }

    /*
     * Remove uploaded files if an upload operation fails.
     */
    private void cleanup(List<Path> paths) {

        for (Path path : paths) {
            try {
                Files.deleteIfExists(path);
            } catch (IOException ignored) {
                // Best-effort cleanup.
            }
        }
    }
}
