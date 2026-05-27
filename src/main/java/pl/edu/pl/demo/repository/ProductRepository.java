package pl.edu.pl.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.pl.demo.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}