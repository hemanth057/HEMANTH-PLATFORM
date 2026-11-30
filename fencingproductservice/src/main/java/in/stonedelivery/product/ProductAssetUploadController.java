
package in.stonedelivery.product;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class ProductAssetUploadController {

    private static final long MAX_IMAGE_SIZE = 10L * 1024L * 1024L;
    private static final long MAX_MODEL_SIZE = 50L * 1024L * 1024L;
    private static final int MAX_360_IMAGES = 8;

    private final SellerRepository sellerRepository;
    private final ProductRepository productRepository;
    private final Path storageRoot;

    public ProductAssetUploadController(
            SellerRepository sellerRepository,
            ProductRepository productRepository,
            @Value("${app.product-assets.storage-dir:./data/product-assets}")
            String storageDirectory) {

        this.sellerRepository = sellerRepository;
        this.productRepository = productRepository;
        this.storageRoot = Paths.get(storageDirectory)
                .toAbsolutePath().normalize();
    }

    @PostMapping(
            value = "/sellers/{sellerId}/products/{productId}/assets/photo",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadPhoto(
            @PathVariable String sellerId,
            @PathVariable String productId,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        return uploadImage(sellerId, productId, file,
                authentication, false);
    }

    @PostMapping(
            value = "/sellers/{sellerId}/products/{productId}/assets/360",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> upload360Image(
            @PathVariable String sellerId,
            @PathVariable String productId,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        return uploadImage(sellerId, productId, file,
                authentication, true);
    }

    @PostMapping(
            value = "/sellers/{sellerId}/products/{productId}/assets/model",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadModel(
            @PathVariable String sellerId,
            @PathVariable String productId,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        if (getAuthenticatedSeller(sellerId, authentication) == null) {
            return error(HttpStatus.FORBIDDEN,
                    "Seller account is not authorized.");
        }

        Product product = getOwnedProduct(sellerId, productId);
        if (product == null) {
            return error(HttpStatus.NOT_FOUND,
                    "Product not found or not owned by seller.");
        }

        if (file == null || file.isEmpty()) {
            return error(HttpStatus.BAD_REQUEST,
                    "Please select a GLB model file.");
        }

        if (file.getSize() > MAX_MODEL_SIZE) {
            return error(HttpStatus.PAYLOAD_TOO_LARGE,
                    "3D model must not exceed 50 MB.");
        }

        try {
            byte[] bytes = file.getBytes();

            if (!isValidGlb(bytes)) {
                return error(HttpStatus.BAD_REQUEST,
                        "Invalid GLB file. Upload a valid binary GLB model.");
            }

            String filename = UUID.randomUUID() + ".glb";
            Path destination = prepareDestination(
                    sellerId, productId, filename);

            Files.write(destination, bytes);

            String url = assetUrl(sellerId, productId, filename);
            product.setModel3dUrl(url);
            product.setUpdatedAt(LocalDateTime.now());
            productRepository.save(product);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("message", "3D model uploaded.");
            result.put("productId", productId);
            result.put("model3dUrl", url);
            result.put("format", "GLB");
            result.put("sizeBytes", bytes.length);

            return ResponseEntity.status(HttpStatus.CREATED).body(result);

        } catch (IOException ex) {
            return error(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to save the 3D model.");
        }
    }

    @GetMapping(
            "/product-assets/files/{sellerId}/{productId}/{filename}")
    public ResponseEntity<Resource> getAsset(
            @PathVariable String sellerId,
            @PathVariable String productId,
            @PathVariable String filename) {

        if (!safeSegment(sellerId)
                || !safeSegment(productId)
                || !safeFilename(filename)) {
            return ResponseEntity.badRequest().build();
        }

        try {
            Path file = productDirectory(sellerId, productId)
                    .resolve(filename).normalize();

            if (!file.startsWith(storageRoot)
                    || !Files.isRegularFile(file)
                    || !Files.isReadable(file)) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new FileSystemResource(file);

            return ResponseEntity.ok()
                    .contentType(contentTypeFor(filename))
                    .contentLength(Files.size(file))
                    .cacheControl(CacheControl.noCache())
                    .header("X-Content-Type-Options", "nosniff")
                    .body(resource);

        } catch (IOException ex) {
            return ResponseEntity.status(
                    HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    private ResponseEntity<?> uploadImage(
            String sellerId,
            String productId,
            MultipartFile file,
            Authentication authentication,
            boolean gallery360) {

        if (getAuthenticatedSeller(sellerId, authentication) == null) {
            return error(HttpStatus.FORBIDDEN,
                    "Seller account is not authorized.");
        }

        Product product = getOwnedProduct(sellerId, productId);
        if (product == null) {
            return error(HttpStatus.NOT_FOUND,
                    "Product not found or not owned by seller.");
        }

        if (file == null || file.isEmpty()) {
            return error(HttpStatus.BAD_REQUEST,
                    "Please select an image.");
        }

        if (file.getSize() > MAX_IMAGE_SIZE) {
            return error(HttpStatus.PAYLOAD_TOO_LARGE,
                    "Image must not exceed 10 MB.");
        }

        try {
            byte[] bytes = file.getBytes();
            String extension = imageExtension(bytes);

            if (extension == null) {
                return error(HttpStatus.BAD_REQUEST,
                        "Only valid JPEG, PNG and WEBP images are accepted.");
            }

            List<String> gallery = product.getGallery360Images() == null
                    ? new ArrayList<>()
                    : new ArrayList<>(product.getGallery360Images());

            List<String> images = product.getImages() == null
                    ? new ArrayList<>()
                    : new ArrayList<>(product.getImages());

            if (gallery360 && gallery.size() >= MAX_360_IMAGES) {
                return error(HttpStatus.BAD_REQUEST,
                        "Maximum of 8 360-degree gallery images allowed.");
            }

            String filename = UUID.randomUUID() + "." + extension;
            Path destination = prepareDestination(
                    sellerId, productId, filename);

            Files.write(destination, bytes);

            String url = assetUrl(sellerId, productId, filename);

            if (gallery360) {
                gallery.add(url);
                product.setGallery360Images(gallery);
            } else {
                images.add(url);
                product.setImages(images);
            }

            product.setUpdatedAt(LocalDateTime.now());
            productRepository.save(product);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("message", gallery360
                    ? "360-degree gallery image uploaded."
                    : "Product photograph uploaded.");
            result.put("productId", productId);
            result.put("assetUrl", url);
            result.put("format", extension.toUpperCase());
            result.put("sizeBytes", bytes.length);

            return ResponseEntity.status(HttpStatus.CREATED).body(result);

        } catch (IOException ex) {
            return error(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to save the product image.");
        }
    }

    private Seller getAuthenticatedSeller(
            String sellerId,
            Authentication authentication) {

        if (!safeSegment(sellerId)
                || authentication == null
                || authentication.getName() == null
                || authentication.getName().trim().isEmpty()) {
            return null;
        }

        Seller seller = sellerRepository.findById(sellerId).orElse(null);
        if (seller == null) {
            return null;
        }

        String loginEmail = authentication.getName()
                .trim().toLowerCase();
        String sellerEmail = seller.getEmail();

        if (sellerEmail == null
                || sellerEmail.trim().isEmpty()
                || !loginEmail.equals(sellerEmail.trim().toLowerCase())
                || !seller.isActive()) {
            return null;
        }

        return seller;
    }

    private Product getOwnedProduct(String sellerId, String productId) {
        Product product = productRepository.findById(productId).orElse(null);

        if (product == null || !sellerId.equals(product.getSellerId())) {
            return null;
        }

        return product;
    }

    private Path productDirectory(String sellerId, String productId) {
        return storageRoot.resolve(sellerId)
                .resolve(productId).normalize();
    }

    private Path prepareDestination(
            String sellerId, String productId, String filename)
            throws IOException {

        Path directory = productDirectory(sellerId, productId);
        Files.createDirectories(directory);

        Path destination = directory.resolve(filename).normalize();

        if (!destination.startsWith(storageRoot)) {
            throw new IOException("Invalid asset storage path.");
        }

        return destination;
    }

    private String assetUrl(
            String sellerId, String productId, String filename) {
        return "/api/product-assets/files/"
                + sellerId + "/" + productId + "/" + filename;
    }

    private boolean safeSegment(String value) {
        return value != null
                && value.matches("[a-zA-Z0-9_-]{1,100}");
    }

    private boolean safeFilename(String filename) {
        return filename != null
                && filename.matches(
                        "[a-fA-F0-9-]{36}\\.(jpg|png|webp|glb)");
    }

    private boolean isValidGlb(byte[] bytes) {
        if (bytes == null || bytes.length < 12) {
            return false;
        }

        if (bytes[0] != 'g' || bytes[1] != 'l'
                || bytes[2] != 'T' || bytes[3] != 'F') {
            return false;
        }

        long version = readUnsignedInt(bytes, 4);
        long declaredLength = readUnsignedInt(bytes, 8);

        return version == 2 && declaredLength == bytes.length;
    }

    private long readUnsignedInt(byte[] bytes, int offset) {
        return ((long) bytes[offset] & 0xFF)
                | (((long) bytes[offset + 1] & 0xFF) << 8)
                | (((long) bytes[offset + 2] & 0xFF) << 16)
                | (((long) bytes[offset + 3] & 0xFF) << 24);
    }

    private String imageExtension(byte[] bytes) {
        if (bytes == null || bytes.length < 12) {
            return null;
        }

        if ((bytes[0] & 0xFF) == 0xFF
                && (bytes[1] & 0xFF) == 0xD8
                && (bytes[2] & 0xFF) == 0xFF) {
            return "jpg";
        }

        if ((bytes[0] & 0xFF) == 0x89
                && bytes[1] == 'P'
                && bytes[2] == 'N'
                && bytes[3] == 'G'
                && bytes[4] == 0x0D
                && bytes[5] == 0x0A
                && bytes[6] == 0x1A
                && bytes[7] == 0x0A) {
            return "png";
        }

        if (bytes[0] == 'R' && bytes[1] == 'I'
                && bytes[2] == 'F' && bytes[3] == 'F'
                && bytes[8] == 'W' && bytes[9] == 'E'
                && bytes[10] == 'B' && bytes[11] == 'P') {
            return "webp";
        }

        return null;
    }

    private MediaType contentTypeFor(String filename) {
        if (filename.endsWith(".jpg")) {
            return MediaType.IMAGE_JPEG;
        }
        if (filename.endsWith(".png")) {
            return MediaType.IMAGE_PNG;
        }
        if (filename.endsWith(".webp")) {
            return MediaType.parseMediaType("image/webp");
        }
        if (filename.endsWith(".glb")) {
            return MediaType.parseMediaType("model/gltf-binary");
        }
        return MediaType.APPLICATION_OCTET_STREAM;
    }

    private ResponseEntity<Map<String, String>> error(
            HttpStatus status, String message) {

        Map<String, String> body = new LinkedHashMap<>();
        body.put("error", message);

        return ResponseEntity.status(status).body(body);
    }
}
