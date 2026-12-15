package simpleerp.backend.product;

import org.springframework.dao.DataIntegrityViolationException;



import simpleerp.backend.product.dto.ProductRequest;
import simpleerp.backend.product.dto.ProductResponse;
import simpleerp.backend.exception.GlobalExceptionHandler;
import simpleerp.backend.exception.ResourceNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProductControllerTest {

    private ProductService productService;
    private ProductController productController;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        productService = mock(ProductService.class);
        productController = new ProductController(productService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(productController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(
                        new PageableHandlerMethodArgumentResolver()
                )
                .build();
    }

    @Test
    void shouldReturnAllProducts() throws Exception {

        ProductResponse product = createProductResponse();

        Page<ProductResponse> productPage = new PageImpl<>(
                List.of(product),
                PageRequest.of(0, 10),
                1
        );

        when(productService.search(
                isNull(),
                isNull(),
                any(Pageable.class)
        )).thenReturn(productPage);

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Mouse Logitech"))
                .andExpect(jsonPath("$.content[0].sku").value("LOG-MX3S"));

        verify(productService).search(
                isNull(),
                isNull(),
                any(Pageable.class)
        );
    }

    @Test
    void shouldReturnProductById() throws Exception {

        ProductResponse product = createProductResponse();

        when(productService.findById(1L))
                .thenReturn(product);

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Mouse Logitech"))
                .andExpect(jsonPath("$.price").value(99.90));
    }

    @Test
    void shouldCreateProduct() throws Exception {

        ProductResponse product = createProductResponse();

        when(productService.create(any(ProductRequest.class)))
                .thenReturn(product);

        String requestBody = """
                {
                    "name": "Mouse Logitech",
                    "description": "Mouse wireless",
                    "sku": "LOG-MX3S",
                    "price": 99.90,
                    "stockQuantity": 25,
                    "active": true
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Mouse Logitech"));
    }

    @Test
    void shouldUpdateProduct() throws Exception {

        ProductResponse product = createProductResponse();

        when(productService.update(
                eq(1L),
                any(ProductRequest.class)
        )).thenReturn(product);

        String requestBody = """
                {
                    "name": "Mouse Logitech",
                    "description": "Mouse wireless",
                    "sku": "LOG-MX3S",
                    "price": 99.90,
                    "stockQuantity": 25,
                    "active": true
                }
                """;

        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sku").value("LOG-MX3S"));
    }

    @Test
    void shouldReturnConflictWhenProductIsUsedInAnOrder() throws Exception {
        doThrow(new DataIntegrityViolationException("Foreign key violation"))
                .when(productService).delete(1L);

        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void shouldDeleteProduct() throws Exception {

        doNothing().when(productService).delete(1L);

        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isNoContent());

        verify(productService).delete(1L);
    }

    @Test
    void shouldReturnNotFoundWhenProductDoesNotExist() throws Exception {

        when(productService.findById(99L))
                .thenThrow(new ResourceNotFoundException(
                        "Prodotto non trovato con ID: 99"
                ));

        mockMvc.perform(get("/api/products/99"))
                .andExpect(status().isNotFound());
    }

    private ProductResponse createProductResponse() {

        return new ProductResponse(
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
