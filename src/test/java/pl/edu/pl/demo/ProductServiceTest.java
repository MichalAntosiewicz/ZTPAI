package pl.edu.pl.demo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import pl.edu.pl.demo.exception.ResourceNotFoundException;
import pl.edu.pl.demo.model.Product;
import pl.edu.pl.demo.repository.ProductRepository;
import pl.edu.pl.demo.service.ProductService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private ProductService service;

    @Test
    void shouldReturnAllProducts() {
        when(repository.findAll()).thenReturn(List.of(new Product(), new Product()));

        List<Product> result = service.findAll();

        assertEquals(2, result.size());
        verify(repository, times(1)).findAll();
    }

    @Test
    void shouldThrowExceptionWhenProductIsMissing() {
        when(repository.findById(100L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(100L));
    }

    @Test
    void shouldSaveAndPublishEvent() {
        Product input = new Product();
        input.setName("Laptop");
        input.setPrice(new BigDecimal("2000.00"));

        Product saved = new Product();
        saved.setId(1L);
        saved.setName("Laptop");
        saved.setPrice(new BigDecimal("2000.00"));
        when(repository.save(input)).thenReturn(saved);

        Product result = service.save(input);

        assertEquals(1L, result.getId());
        verify(repository, times(1)).save(input);
        verify(eventPublisher, times(1)).publishEvent(any(pl.edu.pl.demo.event.ProductCreatedEvent.class));
    }

}
