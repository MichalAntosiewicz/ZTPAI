package pl.edu.pl.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.context.ApplicationEventPublisher;
import pl.edu.pl.demo.event.ProductCreatedEvent;
import pl.edu.pl.demo.exception.ForbiddenException;
import pl.edu.pl.demo.exception.ResourceNotFoundException;
import pl.edu.pl.demo.model.Product;
import pl.edu.pl.demo.repository.ProductRepository;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository repository;
    private final ApplicationEventPublisher eventPublisher;

    public ProductService(ProductRepository repository, ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    public List<Product> findAll() {
        return repository.findAll();
    }

    public Product findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono produktu o ID: " + id));
    }

    public Product save(Product product) {
        Product saved = repository.save(product);
        eventPublisher.publishEvent(new ProductCreatedEvent(saved.getId(), saved.getName()));
        return saved;
    }

    public Product update(Long id, Product updateRequest) {
        Product existing = findById(id);
        existing.setName(updateRequest.getName());
        existing.setPrice(updateRequest.getPrice());
        existing.setDescription(updateRequest.getDescription());
        return repository.save(existing);
    }

    public void delete(Long id, String username, boolean isAdmin) {
        Product product = findById(id);
        if (!isAdmin && (product.getCreatedBy() == null || !product.getCreatedBy().equals(username))) {
            throw new ForbiddenException("Brak uprawnien do usuniecia tego produktu");
        }
        repository.deleteById(id);
    }
}