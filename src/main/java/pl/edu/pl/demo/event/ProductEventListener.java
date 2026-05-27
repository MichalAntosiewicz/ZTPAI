package pl.edu.pl.demo.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ProductEventListener {
    private static final Logger logger = LoggerFactory.getLogger(ProductEventListener.class);

    @EventListener
    public void onProductCreated(ProductCreatedEvent event) {
        logger.info("Product created: id={}, name={}", event.productId(), event.productName());
    }
}
