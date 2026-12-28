package org.yearup.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.yearup.models.Product;
import org.yearup.service.ProductService;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.mockito.Mockito.when;

@WebMvcTest(ProductsController.class)
class ProductsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void getById_ExistingId_Returns200WithProduct() throws Exception{
        // Arrange

        Product product = new Product(2, "God of War", new BigDecimal("49.99"), 1,
                "Epic Norse mythology action-adventure for PlayStation.", "Action",
                40, true, "god-of-war.jpg");

        when(productService.getById(2)).thenReturn(product);

        // Act and Assert
        mockMvc.perform(get("/products/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("God of War"));
    }

    @Test
    void getById_unknownId_returns404() throws Exception{
        // Arrange
        when(productService.getById(999)).thenReturn(null);

        // Act and Assert
        mockMvc.perform(get("/products/999"))
                .andExpect(status().isNotFound());


    }


}