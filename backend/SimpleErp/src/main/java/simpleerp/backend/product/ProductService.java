package simpleerp.backend.product;



import simpleerp.backend.product.dto.ProductRequest;
import simpleerp.backend.product.dto.ProductResponse;
import simpleerp.backend.exception.ResourceNotFoundException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/*
Classe service per i prodotti
 */
@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    // Dependency Injection tramite costruttore
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Restituisce tutti i prodotti con paginazione
    @Transactional(readOnly = true)
    public Page<ProductResponse> findAll(Pageable pageable) {
        Page<Product> productsPage = productRepository.findAll(pageable);

        return productsPage.map(this::convertToResponse);
    }

    // Cerca un prodotto tramite ID
    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        Product product = getProductOrThrow(id);

        return convertToResponse(product);
    }

    // Crea un nuovo prodotto
    public ProductResponse create(ProductRequest request) {

        Product product = new Product();

        product.setName(request.name());
        product.setDescription(request.description());
        product.setSku(request.sku());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setActive(request.active());

        Product savedProduct = productRepository.save(product);

        return convertToResponse(savedProduct);
    }

    // Modifica un prodotto esistente
    public ProductResponse update(Long id, ProductRequest request) {

        Product product = getProductOrThrow(id);

        product.setName(request.name());
        product.setDescription(request.description());
        product.setSku(request.sku());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setActive(request.active());

        Product updatedProduct = productRepository.save(product);

        return convertToResponse(updatedProduct);
    }

    // Elimina un prodotto
    public void delete(Long id) {

        Product product = getProductOrThrow(id);

        productRepository.delete(product);
    }

    // Ricerca prodotti per nome o SKU
    @Transactional(readOnly = true)
    public Page<ProductResponse> search(
            String name,
            String sku,
            Pageable pageable
    ) {

        Page<Product> productsPage;

        if (name != null && !name.isBlank()) {

            productsPage = productRepository
                    .findByNameContainingIgnoreCase(name, pageable);

        } else if (sku != null && !sku.isBlank()) {

            productsPage = productRepository
                    .findBySkuContainingIgnoreCase(sku, pageable);

        } else {

            productsPage = productRepository.findAll(pageable);
        }

        return productsPage.map(this::convertToResponse);
    }

    // Recupera un prodotto oppure genera un'eccezione 404
    private Product getProductOrThrow(Long id) {

        return productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Prodotto non trovato con ID: " + id
                        )
                );
    }

    // Converte l'entità Product nel DTO di risposta
    private ProductResponse convertToResponse(Product product) {

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getSku(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getActive()
        );
    }
}
