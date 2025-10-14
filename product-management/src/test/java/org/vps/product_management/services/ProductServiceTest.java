package org.vps.product_management.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;
import org.vps.product_management.dtos.ProductDto;
import org.vps.product_management.entities.Product;
import org.vps.product_management.exceptions.ResourceNotFoundException;
import org.vps.product_management.mappers.ProductMapper;
import org.vps.product_management.repositories.ProductRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {
    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private ProductService productService;


    @BeforeEach
    void setUp() {
        productService.setRootLocation("target/test-uploads");
    }


    @Test
    void whenGetAllWithNoKeyword_shouldCallFindAll() {
        Product product = new Product();
        product.setId(1L);
        product.setNom("Test Product");

        ProductDto productDto = new ProductDto();
        productDto.setId(1L);
        productDto.setNom("Test Product");

        Page<Product> productPage = new PageImpl<>(List.of(product));
        Pageable pageable = PageRequest.of(0, 5);

        when(productRepository.findAll(any(Pageable.class))).thenReturn(productPage);

        when(productMapper.toDto(any(Product.class))).thenReturn(productDto);

        Page<ProductDto> result = productService.getAll("", pageable);

        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getNom()).isEqualTo("Test Product");

        verify(productRepository, times(1)).findAll(any(Pageable.class));

        verify(productRepository, never()).findByNomContainingIgnoreCase(anyString(), any(Pageable.class));
    }

    @Test
    void whenGetById_andProductExists_shouldReturnProductDto() {

        Product product = new Product();
        product.setId(1L);
        ProductDto productDto = new ProductDto();
        productDto.setId(1L);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productMapper.toDto(product)).thenReturn(productDto);

        ProductDto found = productService.getById(1L);

        assertThat(found).isNotNull();
        assertThat(found.getId()).isEqualTo(1L);
    }

    @Test
    void whenGetById_andProductDoesNotExist_shouldThrowResourceNotFoundException() {

        when(productRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            productService.getById(99L);
        });
    }

    @Test
    void whenCreateProduct_shouldSaveAndSendEmail() {

        ProductDto dtoToCreate = new ProductDto();
        dtoToCreate.setNom("Nouveau Produit");

        Product entityToSave = new Product();
        Product savedEntity = new Product();
        savedEntity.setId(1L);
        savedEntity.setNom("Nouveau Produit");

        ProductDto dtoToReturn = new ProductDto();
        dtoToReturn.setId(1L);
        dtoToReturn.setNom("Nouveau Produit");

        MockMultipartFile file = new MockMultipartFile("file", "test.txt", "text/plain", "some xml".getBytes());


        when(productMapper.toEntity(dtoToCreate)).thenReturn(entityToSave);
        when(productRepository.save(entityToSave)).thenReturn(savedEntity);
        when(productMapper.toDto(savedEntity)).thenReturn(dtoToReturn);


        doNothing().when(emailService).sendConfirmationEmail(any(Product.class), anyString());

        ProductDto result = productService.create(dtoToCreate, file);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);

        verify(productRepository, times(1)).save(entityToSave);
        verify(emailService, times(1)).sendConfirmationEmail(savedEntity, "créé");
    }
}
