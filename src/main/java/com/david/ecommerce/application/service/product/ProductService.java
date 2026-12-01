package com.david.ecommerce.application.service.product;

import com.david.ecommerce.application.service.order.OrderTotalItems;
import com.david.ecommerce.domain.exceptions.BusinessRuleViolationException;
import com.david.ecommerce.domain.exceptions.InvalidInputException;
import com.david.ecommerce.domain.exceptions.NotFoundException;
import com.david.ecommerce.domain.model.cart.CartItem;
import com.david.ecommerce.domain.model.order.OrderItem;
import com.david.ecommerce.domain.model.product.Product;
import com.david.ecommerce.domain.ports.in.product.ProductUseCase;
import com.david.ecommerce.domain.ports.out.product.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService implements ProductUseCase {
    private static final String OUT_OF_STOCK = "The stock of this product demanded is not currently available";
    private final ProductRepository repository;

    private static final List<String> SORT_FIELDS = List.of("name", "price", "stock", "createdAt", "updatedAt");

    @Override
    public List<Product> getAllProducts() {
        return repository.getAllProducts();
    }

    @Override
    public List<Product> getProductsOrderBy(String order, String dir) {
        if (!SORT_FIELDS.contains(order)) {
            throw new InvalidInputException("Invalid sort field '" + order + "'. Allowed: " + String.join(", ", SORT_FIELDS));
        }
        if (!"asc".equalsIgnoreCase(dir) && !"desc".equalsIgnoreCase(dir)) {
            throw new InvalidInputException("Invalid sort direction '" + dir + "'. Allowed: asc, desc");
        }
        return repository.getProductsOrderBy(order, dir);
    }

    @Override
    public Page<Product> searchProducts(String term, Integer categoryId, Pageable pageable) {
        return repository.search(term, categoryId, buildSafePageable(pageable));
    }

    @Override
    public Product getProductById(UUID id) {
        return findProductOrThrow(id);
    }

    @Override
    public Product getProductBySlug(String slug) {
        return repository.getProductBySlug(slug)
            .orElseThrow(() -> new NotFoundException("Product with SLUG " + slug + " not found"));
    }

    @Override
    public Product createProduct(Product request) {
        return repository.save(request);
    }

    @Override
    public void updateProduct(UUID id, Product request) {
        int updated = repository.update(id, request);
        if (updated == 0) {
            throw new NotFoundException("Product with id " + id + " not found");
        }
    }

    @Override
    public void changeStatus(UUID id) {
        Product product = findProductOrThrow(id);
        repository.changeStatus(id, !product.getActive());

    }

    @Override
    public void checkItem(CartItem cartItem) {
        Product product = findProductOrThrow(cartItem.getProductId());
        checkProductToCart(product, cartItem);
    }

    @Override
    public OrderTotalItems checkoutCart(List<CartItem> cartItems, UUID orderId) {

        long totalAmount = 0;
        List<OrderItem> items = new ArrayList<>();
        for (CartItem item : cartItems) {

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
    public void restoreStock(List<OrderItem> items) {
        for (OrderItem item : items) {
            repository.increaseStock(item.getProductId(), item.getQuantity());
        }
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

    private Pageable buildSafePageable(Pageable pageable) {
        Sort sort = pageable.getSort();
        if (sort.isUnsorted()) {
            return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(Sort.Direction.ASC, "name"));
        }
        Sort.Order order = sort.iterator().next();
        String property = SORT_FIELDS.contains(order.getProperty()) ? order.getProperty() : "name";
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
            Sort.by(order.getDirection(), property));
    }
}
