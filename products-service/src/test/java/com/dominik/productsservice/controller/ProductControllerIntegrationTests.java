package com.dominik.productsservice.controller;

import com.dominik.productsservice.exception.ProductNotFoundException;
import com.dominik.productsservice.model.dto.ProductResponse;
import com.dominik.productsservice.model.dto.ProductSort;
import com.dominik.productsservice.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@ExtendWith(SpringExtension.class)
@WebMvcTest(ProductController.class)
public class ProductControllerIntegrationTests {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void getProducts_withoutParams_usesDefaultsAndReturnsOk() throws Exception {
        Page<ProductResponse> page = new PageImpl<>(List.of(
                new ProductResponse(UUID.randomUUID(), "Laptop", new BigDecimal("3499.00")),
                new ProductResponse(UUID.randomUUID(), "Mouse", new BigDecimal("59.90"))));
        when(productService.getProducts(eq(0), eq(5), any(ProductSort.class))).thenReturn(page);

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].name").value("Laptop"));

        verify(productService).getProducts(eq(0), eq(5), any(ProductSort.class));
    }

    @Test
    void getProducts_withPaginationParams_passesThemToService() throws Exception {
        when(productService.getProducts(anyInt(), anyInt(), any(ProductSort.class)))
                .thenReturn(Page.empty());

        mockMvc.perform(get("/products")
                        .param("page_number", "2")
                        .param("page_size", "10"))
                .andExpect(status().isOk());

        verify(productService).getProducts(eq(2), eq(10), any(ProductSort.class));
    }

    @Test
    void getProducts_withSortParams_bindsThemToProductSort() throws Exception {
        when(productService.getProducts(anyInt(), anyInt(), any(ProductSort.class)))
                .thenReturn(Page.empty());

        mockMvc.perform(get("/products")
                        .param("name", "price")
                        .param("direction", "desc"))
                .andExpect(status().isOk());

        ArgumentCaptor<ProductSort> captor = ArgumentCaptor.forClass(ProductSort.class);
        verify(productService).getProducts(eq(0), eq(5), captor.capture());
        assertEquals("price", captor.getValue().name());
        assertEquals("desc", captor.getValue().direction());
    }

    @Test
    void getProducts_whenNoProducts_returnsOkWithEmptyContent() throws Exception {
        when(productService.getProducts(anyInt(), anyInt(), any(ProductSort.class)))
                .thenReturn(Page.empty());

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    void getProducts_withNonNumericPageNumber_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/products").param("page_number", "abc"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @Test
    public void getProductById_WithValidId_ReturnsResponseEntityOk() throws Exception{
        UUID id = UUID.randomUUID();
        Mockito.when(productService.getProductById(id)).thenReturn(new ProductResponse(id,"", BigDecimal.ONE));

        mockMvc.perform(MockMvcRequestBuilders.get("/products/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()));

        Mockito.verify(productService).getProductById(id);
    }
    @Test
    public void getProductById_WithInvalidId_ReturnNotFound() throws Exception{
        UUID id = UUID.randomUUID();
        Mockito.when(productService.getProductById(id)).thenThrow(new ProductNotFoundException(id));

        mockMvc.perform(MockMvcRequestBuilders.get("/products/{id}", id))
                .andExpect(status().isNotFound());

        Mockito.verify(productService).getProductById(id);
    }
}
