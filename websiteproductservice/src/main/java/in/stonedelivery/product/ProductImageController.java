package in.stonedelivery.product;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/sellers/{sellerId}/products/{productId}/images")
public class ProductImageController {

    private final SellerRepository sellerRepository;
    private final ProductRepository productRepository;

    private final Path uploadDirectory;

    public ProductImageController(
            SellerRepository sellerRepository,
            ProductRepository productRepository,
            @org.springframework.beans.factory.annotation.Value(
                    "${app.product-assets.storage-dir:/var/data/product-assets}") String storageDirectory) {

        this.sellerRepository = sellerRepository;
        this.productRepository = productRepository;
        this.uploadDirectory = Paths.get(storageDirectory)
                .toAbsolutePath()
                .normalize();
    }

    // =========================================================
    // GET PRODUCT IMAGES
    // =========================================================

    @GetMapping("/files/{fileName:.+}")
    public ResponseEntity<org.springframework.core.io.Resource> readImage(
            @PathVariable String sellerId,
            @PathVariable String productId,
            @PathVariable String fileName) {
        if (!sellerRepository.existsById(sellerId)) {
            return ResponseEntity.notFound().build();
        }
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null || !sellerId.equals(product.getSellerId())) {
            return ResponseEntity.notFound().build();
        }
        Path productDirectory = uploadDirectory.resolve(productId).normalize();
        Path imagePath = productDirectory.resolve(fileName).normalize();
        if (!imagePath.startsWith(productDirectory) || !Files.isRegularFile(imagePath)) {
            return ResponseEntity.notFound().build();
        }
        org.springframework.core.io.Resource resource =
                new org.springframework.core.io.FileSystemResource(imagePath);
        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        try {
            String contentType = Files.probeContentType(imagePath);
            if (contentType != null && contentType.startsWith("image/")) {
                mediaType = MediaType.parseMediaType(contentType);
            }
        } catch (IOException ignored) {
            // Fall back to application/octet-stream if the image type cannot be detected.
        }
        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(resource);
    }

    @GetMapping
    public ResponseEntity<List<String>> getImages(
            @PathVariable String sellerId,
            @PathVariable String productId) {

        if (!sellerRepository.existsById(sellerId)) {
            return ResponseEntity.notFound().build();
        }

        Product product =
                productRepository.findById(productId)
                        .orElse(null);

        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        if (!sellerId.equals(product.getSellerId())) {
            return ResponseEntity.status(
                    HttpStatus.FORBIDDEN)
                    .build();
        }

        List<String> images =
                product.getImages();

        if (images == null) {
            images = new ArrayList<>();
        }

        return ResponseEntity.ok(images);
    }

    // =========================================================
    // UPLOAD MULTIPLE PRODUCT IMAGES
    // =========================================================

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadImages(
            @PathVariable String sellerId,
            @PathVariable String productId,
            @RequestPart("images")
            MultipartFile[] files) {

        if (!sellerRepository.existsById(sellerId)) {
            return ResponseEntity.notFound().build();
        }

        Product product =
                productRepository.findById(productId)
                        .orElse(null);

        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        if (!sellerId.equals(product.getSellerId())) {
            return ResponseEntity.status(
                    HttpStatus.FORBIDDEN)
                    .body("Seller does not own this product.");
        }

        if (files == null || files.length == 0) {
            return ResponseEntity.badRequest()
                    .body("Please select at least one image.");
        }

        try {

            Path productDirectory =
                    uploadDirectory.resolve(productId);

            Files.createDirectories(
                    productDirectory);

            List<String> images =
                    product.getImages();

            if (images == null) {
                images = new ArrayList<>();
            }

            for (MultipartFile file : files) {

                if (file == null
                        || file.isEmpty()) {
                    continue;
                }

                String contentType =
                        file.getContentType();

                if (contentType == null
                        || !contentType.startsWith(
                                "image/")) {

                    return ResponseEntity
                            .badRequest()
                            .body(
                                "Only image files are allowed.");
                }

                        String originalName = file.getOriginalFilename();
                String extension = getExtension(originalName);
                String fileName = UUID.randomUUID().toString() + extension;
                if (file.getSize() > 8L * 1024L * 1024L) {
                    return ResponseEntity.badRequest()
                            .body("Each product image must be 8 MB or smaller.");
                }

                Path target =
                        productDirectory
                                .resolve(fileName)
                                .normalize();

                if (!target.startsWith(
                        productDirectory
                                .toAbsolutePath()
                                .normalize())) {

                    return ResponseEntity
                            .badRequest()
                            .body(
                                "Invalid image file.");
                }

                Files.copy(
                        file.getInputStream(),
                        target,
                        StandardCopyOption.REPLACE_EXISTING);

                String imageUrl =
                        "/api/sellers/"
                        + sellerId
                        + "/products/"
                        + productId
                        + "/images/files/"
                        + fileName;

                images.add(imageUrl);
            }

            product.setImages(images);

            Product savedProduct =
                    productRepository.save(product);

            return ResponseEntity.ok(
                    savedProduct);

        } catch (IOException exception) {

            return ResponseEntity
                    .status(
                        HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(
                        "Unable to save product images.");
        }
    }

    // =========================================================
    // DELETE IMAGE
    // =========================================================

    @DeleteMapping
    public ResponseEntity<?> deleteImage(
            @PathVariable String sellerId,
            @PathVariable String productId,
            @RequestPart("imageUrl")
            String imageUrl) {

        if (!sellerRepository.existsById(sellerId)) {
            return ResponseEntity.notFound().build();
        }

        Product product =
                productRepository.findById(productId)
                        .orElse(null);

        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        if (!sellerId.equals(product.getSellerId())) {
            return ResponseEntity.status(
                    HttpStatus.FORBIDDEN)
                    .body("Seller does not own this product.");
        }

        if (imageUrl == null
                || imageUrl.trim().isEmpty()) {

            return ResponseEntity.badRequest()
                    .body("Image URL is required.");
        }

        List<String> images =
                product.getImages();

        if (images == null
                || !images.remove(
                        imageUrl.trim())) {

            return ResponseEntity.notFound().build();
        }

        product.setImages(images);

        // Remove the corresponding file only when the URL points to this product's own storage path.
        String prefix = "/api/sellers/" + sellerId + "/products/" + productId + "/images/files/";
        if (imageUrl.trim().startsWith(prefix)) {
            String fileName = imageUrl.trim().substring(prefix.length());
            if (!fileName.contains("/") && !fileName.contains("\\")) {
                try {
                    Files.deleteIfExists(uploadDirectory.resolve(productId).resolve(fileName).normalize());
                } catch (IOException ignored) {
                    // Metadata removal succeeds even if the old file is already absent.
                }
            }
        }

        Product savedProduct =
                productRepository.save(product);

        return ResponseEntity.ok(
                savedProduct);
    }

    // =========================================================
    // FILE EXTENSION
    // =========================================================

    private String getExtension(
            String originalName) {

        if (originalName == null
                || !originalName.contains(".")) {

            return ".jpg";
        }

        String extension =
                originalName.substring(
                        originalName.lastIndexOf("."))
                        .toLowerCase();

        if (!extension.equals(".jpg")
                && !extension.equals(".jpeg")
                && !extension.equals(".png")
                && !extension.equals(".webp")) {

            return ".jpg";
        }

        return extension;
    }
}