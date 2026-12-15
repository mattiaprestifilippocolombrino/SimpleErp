package simpleerp.backend.product;



import simpleerp.backend.product.dto.ProductRequest;
import simpleerp.backend.product.dto.ProductResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/*
Controller REST che espone gli endpoint per effettuare le operazioni crud sui prodotti
 */
@RestController
@RequestMapping("/api/products")
@Tag(name = "Products", description = "API per la gestione dei prodotti")
public class ProductController {

    private final ProductService productService;

    // Dependency Injection tramite costruttore
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Recupera tutti i prodotti oppure applica una ricerca filtrando per nome o per sku
    @GetMapping
    @Operation(summary = "Recupera e cerca i prodotti")
    public Page<ProductResponse> getProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String sku,
            @PageableDefault(
                    size = 10,
                    sort = "name",
                    direction = Sort.Direction.ASC
            ) Pageable pageable
    ) {
        return productService.search(name, sku, pageable);
    }

    // Recupera un prodotto tramite ID
    @GetMapping("/{id}")
    @Operation(summary = "Recupera un prodotto tramite ID")
    public ProductResponse getProductById(@PathVariable Long id) {
        return productService.findById(id);
    }

    // Crea un nuovo prodotto
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un nuovo prodotto")
    public ProductResponse createProduct(
            @Valid @RequestBody ProductRequest request
    ) {
        return productService.create(request);
    }

    // Modifica un prodotto esistente
    @PutMapping("/{id}")
    @Operation(summary = "Modifica un prodotto")
    public ProductResponse updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request
    ) {
        return productService.update(id, request);
    }

    // Elimina un prodotto
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un prodotto")
    public void deleteProduct(@PathVariable Long id) {
        productService.delete(id);
    }
}
