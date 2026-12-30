package com.david.ecommerce.application.service.product;

import com.david.ecommerce.application.service.PageableSanitizer;
import com.david.ecommerce.domain.exceptions.BusinessRuleViolationException;
import com.david.ecommerce.domain.exceptions.InvalidInputException;
import com.david.ecommerce.domain.exceptions.NotFoundException;
import com.david.ecommerce.domain.model.cart.CartItem;
import com.david.ecommerce.domain.model.order.OrderItem;
import com.david.ecommerce.domain.model.order.OrderTotalItems;
import com.david.ecommerce.domain.model.product.Product;
import com.david.ecommerce.domain.ports.in.product.ProductUseCase;
import com.david.ecommerce.domain.ports.out.product.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class ProductService implements ProductUseCase {
    private static final String OUT_OF_STOCK = "The stock of this product demanded is not currently available";
    private static final Set<String> SORT_FIELDS = Set.of("name", "price", "stock", "createdAt", "updatedAt");

    private final ProductRepository repository;

    @Override
    public Page<Product> getAllProducts(Pageable pageable) {
        return repository.getAllProducts(sanitize(pageable));
    }

    @Override
    public Page<Product> getActiveProducts(Pageable pageable) {
        return repository.getActiveProducts(sanitize(pageable));
    }

    @Override
    public Page<Product> searchProducts(String term, Integer categoryId, Pageable pageable) {
        return repository.search(term, categoryId, sanitize(pageable));
    }

    @Override
    public Product getProductById(UUID id) {
        return findProductOrThrow(id);
    }

    @Override
    public Product getActiveProductById(UUID id) {
        return repository.getProductById(id)
            .filter(product -> Boolean.TRUE.equals(product.getActive()))
            .orElseThrow(() -> new NotFoundException("Product with id " + id + " not found"));
    }

    @Override
    public Product getActiveProductBySlug(String slug) {
        return repository.getProductBySlug(slug)
            .filter(product -> Boolean.TRUE.equals(product.getActive()))
            .orElseThrow(() -> new NotFoundException("Product with SLUG " + slug + " not found"));
    }

    @Override
    @Transactional
    public Product createProduct(Product product) {
        Instant now = Instant.now();
        product.setId(UUID.randomUUID());
        product.setCreatedAt(now);
        product.setUpdatedAt(now);
        return repository.save(product);
    }

    @Override
    @Transactional
    public void updateProduct(UUID id, Product product) {
        int updated = repository.update(id, product);
        if (updated == 0) {
            throw new NotFoundException("Product with id " + id + " not found");
        }
    }

    @Override
    @Transactional
    public Product changeStock(UUID id, int change) {
        if (change == 0) {
            throw new InvalidInputException("Stock change must not be 0");
        }
        int updated = change > 0 ? repository.increaseStock(id, change) : repository.decreaseStock(id, -change);
        Product product = findProductOrThrow(id);
        if (updated == 0) {
            throw new BusinessRuleViolationException(
                "Cannot remove " + -change + " units, current stock is " + product.getStock());
        }
        return product;
    }

    @Override
    @Transactional
    public void changeStatus(UUID id) {
        if (repository.toggleStatus(id) == 0) {
            throw new NotFoundException("Product with id " + id + " not found");
        }
    }

    @Override
    public void checkItem(CartItem cartItem) {
        Product product = findProductOrThrow(cartItem.getProductId());
        checkProductToCart(product, cartItem);
    }

    @Override
    @Transactional
    public OrderTotalItems checkoutCart(List<CartItem> cartItems, UUID orderId) {

        long totalAmount = 0;
        List<OrderItem> items = new ArrayList<>();
        for (CartItem item : sortedByProduct(cartItems, CartItem::getProductId)) {

            Product product = findProductOrThrow(item.getProductId());

            checkProductToCart(product, item);

            long lineTotal = Math.multiplyExact(product.getPrice(), item.getQuantity().longValue());
            totalAmount = Math.addExact(totalAmount, lineTotal);

            items.add(new OrderItem(UUID.randomUUID(), orderId, item.getProductId(), product.getName(), product.getPrice(), item.getQuantity(), lineTotal));
            if (repository.decreaseStock(item.getProductId(), item.getQuantity()) == 0) {
                throw new BusinessRuleViolationException(OUT_OF_STOCK);
            }
        }

        return new OrderTotalItems(totalAmount, items);
    }

    @Override
    @Transactional
    public void restoreStock(List<OrderItem> items) {
        sortedByProduct(items, OrderItem::getProductId)
            .forEach(item -> repository.increaseStock(item.getProductId(), item.getQuantity()));
    }

    // Always lock the products in the same order, so that two orders cannot block each other
    private <T> List<T> sortedByProduct(List<T> items, Function<T, UUID> productId) {
        return items.stream().sorted(Comparator.comparing(productId)).toList();
    }

    private Product findProductOrThrow(UUID id) {
        return repository.getProductById(id)
            .orElseThrow(() -> new NotFoundException("Product with id " + id + " not found"));
    }

    private void checkProductToCart(Product product, CartItem item) {
        if (!product.getActive()) {
            throw new BusinessRuleViolationException("Item currently not available");
        } else if (item.getQuantity() > product.getStock()) {
            throw new BusinessRuleViolationException(OUT_OF_STOCK);
        }
    }

    private Pageable sanitize(Pageable pageable) {
        return PageableSanitizer.sanitize(pageable, SORT_FIELDS, "name", Sort.Direction.ASC);
    }
}
