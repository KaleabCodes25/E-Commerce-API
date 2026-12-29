package org.yearup.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setup(){
        productService = new ProductService(productRepository);
    }

    @Test
    void getById_ExistingId_ReturnProduct(){
        // Arrange
        Product product = new Product(2, "God of War", new BigDecimal("49.99"), 1,
                "Epic Norse mythology action-adventure for PlayStation.", "Action",
                40, true, "god-of-war.jpg");
        when(productRepository.findById(2)).thenReturn(Optional.of(product));

        // Act
        Product actual = productService.getById(2);

        // Assert
        assertEquals(2,actual.getProductId());
        assertEquals("God of War", actual.getName());
    }

    @Test
    void getById_UnknownId_ReturnsNull(){
        // Arrange
        when(productRepository.findById(9999)).thenReturn(Optional.empty());

        // Act
        Product actual = productService.getById(9999);

        // Assert
        assertNull(actual);
    }
    @Test
    void search_FilterByCategory_ReturnMatchingProducts() {
        // Arrange
        Product product = new Product(2, "God of War", new BigDecimal("49.99"), 1,
                "Epic Norse mythology action-adventure for PlayStation.", "Action",
                40, true, "god-of-war.jpg");

        when(productRepository.findByCategoryId(1))
                .thenReturn(List.of(product));

        // Act
        List<Product> actual = productService.search(1, null, null, null);

        // Assert
        assertEquals(1, actual.size());
        assertEquals("God of War", actual.get(0).getName());
    }
}