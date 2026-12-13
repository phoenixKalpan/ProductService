package org.phoenix13.productservice25.controller;

import org.junit.jupiter.api.Test;
import org.phoenix13.productservice25.dto.ProductResponseDTO;
import org.phoenix13.productservice25.security.SecurityConfig;
import org.phoenix13.productservice25.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import(SecurityConfig.class)
class ProductControllerSecurityTest {

    private static final String BODY =
            "{\"name\":\"Phone\",\"category\":\"Electronics\",\"price\":19999.00}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void anyoneCanReadProducts() throws Exception {
        when(productService.getProduct(1L)).thenReturn(
                new ProductResponseDTO(1L, "Phone", null, "Electronics", null, new BigDecimal("19999.00")));

        mockMvc.perform(get("/products/1")).andExpect(status().isOk());
    }

    @Test
    void creatingWithoutTokenIsUnauthorized() throws Exception {
        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void creatingWithoutAdminRoleIsForbidden() throws Exception {
        mockMvc.perform(post("/products").with(jwt())
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanCreate() throws Exception {
        when(productService.createProduct(any())).thenReturn(
                new ProductResponseDTO(1L, "Phone", null, "Electronics", null, new BigDecimal("19999.00")));

        mockMvc.perform(post("/products").with(jwt().authorities(new SimpleGrantedAuthority("ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated());
    }

    @Test
    void invalidRequestIsRejected() throws Exception {
        mockMvc.perform(post("/products").with(jwt().authorities(new SimpleGrantedAuthority("ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\",\"price\":-1}"))
                .andExpect(status().isBadRequest());
    }
}
