package simpleerp.backend.product;



import simpleerp.backend.product.dto.ProductRequest;
import simpleerp.backend.product.dto.ProductResponse;
import simpleerp.backend.exception.ResourceNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    private ProductRepository productRepository;
    private ProductService productService;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        productService = new ProductService(productRepository);
    }

    @Test
    void shouldCreateProduct() {

        ProductRequest request = new ProductRequest(
                "Mouse Logitech",
                "Mouse wireless",
                "LOG-MX3S",
                new BigDecimal("99.90"),
                25,
                true
        );

        Product savedProduct = new Product(
                1L,
                request.name(),
                request.description(),
                request.sku(),
                request.price(),
                request.stockQuantity(),
                request.active()
        );

        when(productRepository.save(any(Product.class)))
                .thenReturn(savedProduct);

        ProductResponse response = productService.create(request);

        assertEquals(1L, response.id());
        assertEquals("Mouse Logitech", response.name());
        assertEquals("LOG-MX3S", response.sku());
        assertEquals(new BigDecimal("99.90"), response.price());
        assertEquals(25, response.stockQuantity());

        verify(productRepository).save(any(Product.class));
    }

    @Test
    void shouldFindProductById() {

        Product product = createProduct();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        ProductResponse response = productService.findById(1L);

        assertEquals(1L, response.id());
        assertEquals("Mouse Logitech", response.name());
    }

    @Test
    void shouldThrowExceptionWhenProductDoesNotExist() {

        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.findById(99L)
        );
    }

    @Test
    void shouldUpdateProduct() {

        Product product = createProduct();

        ProductRequest request = new ProductRequest(
                "Mouse Logitech Updated",
                "Updated description",
                "LOG-MX3S",
                new BigDecimal("109.90"),
                30,
                true
        );

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse response = productService.update(1L, request);

        assertEquals("Mouse Logitech Updated", response.name());
        assertEquals(new BigDecimal("109.90"), response.price());
        assertEquals(30, response.stockQuantity());

        verify(productRepository).save(product);
    }

    @Test
    void shouldDeleteProduct() {

        Product product = createProduct();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        productService.delete(1L);

        verify(productRepository).delete(product);
    }

    @Test
    void shouldReturnAllProductsWithPagination() {

        Product product = createProduct();

        Page<Product> productPage = new PageImpl<>(
                List.of(product),
                PageRequest.of(0, 10),
                1
        );

        when(productRepository.findAll(any(PageRequest.class)))
                .thenReturn(productPage);

        Page<ProductResponse> response = productService.findAll(
                PageRequest.of(0, 10)
        );

        assertEquals(1, response.getTotalElements());
        assertEquals("Mouse Logitech", response.getContent().get(0).name());
    }

    @Test
    void shouldSearchProductsByName() {

        Product product = createProduct();

        Page<Product> productPage = new PageImpl<>(
                List.of(product),
                PageRequest.of(0, 10),
                1
        );

        when(productRepository.findByNameContainingIgnoreCase(
                eq("Mouse"),
                any(PageRequest.class)
        )).thenReturn(productPage);

        Page<ProductResponse> response = productService.search(
                "Mouse",
                null,
                PageRequest.of(0, 10)
        );

        assertEquals(1, response.getTotalElements());
        assertEquals("Mouse Logitech", response.getContent().get(0).name());
    }

    @Test
    void shouldSearchProductsBySku() {

        Product product = createProduct();

        Page<Product> productPage = new PageImpl<>(
                List.of(product),
                PageRequest.of(0, 10),
                1
        );

        when(productRepository.findBySkuContainingIgnoreCase(
                eq("LOG"),
                any(PageRequest.class)
        )).thenReturn(productPage);

        Page<ProductResponse> response = productService.search(
                null,
                "LOG",
                PageRequest.of(0, 10)
        );

        assertEquals(1, response.getTotalElements());
        assertEquals("LOG-MX3S", response.getContent().get(0).sku());
    }

    private Product createProduct() {

        return new Product(
                1L,
                "Mouse Logitech",
                "Mouse wireless",
                "LOG-MX3S",
                new BigDecimal("99.90"),
                25,
                true
        );
    }
}
