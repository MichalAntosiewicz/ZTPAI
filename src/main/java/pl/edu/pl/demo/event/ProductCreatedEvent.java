package pl.edu.pl.demo.event;

public record ProductCreatedEvent(
        Long productId,
        String productName
) {}
