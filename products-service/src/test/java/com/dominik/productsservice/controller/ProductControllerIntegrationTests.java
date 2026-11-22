package com.dominik.productsservice.controller;

import com.dominik.productsservice.exception.ProductNotFoundException;
import com.dominik.productsservice.model.dto.CreateProductRequest;
import com.dominik.productsservice.model.dto.ProductResponse;
import com.dominik.productsservice.model.dto.ProductSort;
import com.dominik.productsservice.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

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
    @Autowired
    private ObjectMapper objectMapper;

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

        mockMvc.perform(get("/products/{id}", id))
                .andExpect(status().isNotFound());

        Mockito.verify(productService).getProductById(id);
    }
    @Test
    public void addProduct_WithValidCreateProductRequest_ReturnProductResponse() throws Exception{
        CreateProductRequest request = new CreateProductRequest("Water", BigDecimal.TWO);
        Mockito.when(productService.addProduct(request))
                .thenReturn(new ProductResponse(UUID.randomUUID(),
                                                request.name(),
                                                request.price()));
        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value(request.name()))
                .andExpect(jsonPath("$.price").value(request.price()));

        Mockito.verify(productService).addProduct(request);
    }
    @Test
    void addProduct_withValidRequest_returnsCreatedAndBody() throws Exception {
        CreateProductRequest request = new CreateProductRequest("Water", BigDecimal.TWO);
        when(productService.addProduct(request))
                .thenReturn(new ProductResponse(UUID.randomUUID(), "Water", BigDecimal.TWO));

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Water"))
                .andExpect(jsonPath("$.price").value(2));

        verify(productService).addProduct(request);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            """
            {"name": "", "price": 2}
            """,
            """
            {"name": "   ", "price": 2}
            """,
            """
            {"price": 2}
            """,
            """
            {"name": "Water", "price": 0}
            """,
            """
            {"name": "Water", "price": -1}
            """,
            """
            {"name": "Water"}
            """
    })
    void addProduct_withInvalidRequest_returnsBadRequestAndDoesNotCallService(String body) throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").exists());

        verifyNoInteractions(productService);
    }

    @Test
    void addProduct_withBlankName_returnsNameErrorMessage() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "price": 2}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("Name cannot be blank"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "-0.01"})
    void addProduct_withNonPositivePrice_returnsPriceErrorMessage(String price) throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Water\", \"price\": " + price + "}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.price").value("Price needs to be greater than zero"));
    }

    @Test
    void addProduct_withMissingPrice_returnsPriceError() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Water"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.price").exists());
    }

    @Test
    void addProduct_withMalformedJson_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ not a json"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @Test
    void addProduct_withPriceAsText_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Water", "price": "abc"}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @Test
    void addProduct_withoutContentType_returnsUnsupportedMediaType() throws Exception {
        mockMvc.perform(post("/products")
                        .content("""
                                {"name": "Water", "price": 2}
                                """))
                .andExpect(status().isUnsupportedMediaType());

        verifyNoInteractions(productService);
    }


    @Test
    void deleteProductById_withExistingId_returnsAcceptedAndMessage() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/products/{id}", id))
                .andExpect(status().isAccepted())
                .andExpect(content().string("Deleted product"));

        verify(productService).deleteProductById(id);
    }

    @Test
    void deleteProductById_whenProductDoesNotExist_returnsNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ProductNotFoundException(id)).when(productService).deleteProductById(id);

        mockMvc.perform(delete("/products/{id}", id))
                .andExpect(status().isNotFound());

        verify(productService).deleteProductById(id);
    }

    @Test
    void deleteProductById_withMalformedId_returnsBadRequest() throws Exception {
        mockMvc.perform(delete("/products/{id}", "not-a-uuid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }
}
