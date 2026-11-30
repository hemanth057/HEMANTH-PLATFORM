
package in.stonedelivery.product;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/grocery")
public class GroceryImportController {

    private final GroceryCatalogImportService importService;

    public GroceryImportController(
            GroceryCatalogImportService importService) {
        this.importService = importService;
    }

    @PostMapping("/import")
    public ResponseEntity<Map<String, Object>> importGroceryProducts() {
        try {
            int imported = importService.importProducts();

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "importedProducts", imported,
                    "message", "Grocery catalogue import completed"
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "message", "Grocery import failed: " + e.getMessage()
            ));
        }
    }
}
