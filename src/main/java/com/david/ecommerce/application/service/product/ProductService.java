package com.david.ecommerce.application.service.product;

import com.david.ecommerce.application.service.order.OrderTotalItems;
import com.david.ecommerce.domain.exceptions.BusinessRuleViolationException;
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

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService implements ProductUseCase {
    private final ProductRepository repository;

    private static final Map<String, String> SORT_FIELD_MAP = Map.of(
        "name", "name",
        "price", "price",
        "stock", "stock",
        "createdAt", "created_at",
        "updatedAt", "updated_at"
    );

    @Override
    public List<Product> getAllProducts() {
        return repository.getAllProducts();
    }

    @Override
    public List<Product> getProductsOrderBy(String order, String dir) {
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

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();
        for (CartItem item : cartItems) {

            Product product = findProductOrThrow(item.getProductId());

            checkProductToCart(product, item);

            totalAmount = totalAmount.add(
                product.getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()))
            );

            items.add(new OrderItem(UUID.randomUUID(), orderId, item.getProductId(), product.getName(), item.getUnitPrice(), item.getQuantity(), product.getPrice()
                .multiply(BigDecimal.valueOf(item.getQuantity()))));
            product.setStock(product.getStock() - item.getQuantity());

            repository.updateForStock(item.getProductId(), product);
        }

        return new OrderTotalItems(totalAmount, items);
    }

    private Product findProductOrThrow(UUID id) {
        return repository.getProductById(id)
            .orElseThrow(() -> new NotFoundException("Product with id " + id + " not found"));
    }

    private void checkProductToCart(Product product, CartItem item) {
        if (!product.getActive()) {
            throw new BusinessRuleViolationException("Item currently not available");
        } else if (item.getQuantity() > product.getStock()) {
            throw new BusinessRuleViolationException("The stock of this product demanded is not currently available");
        }
    }

    private Pageable buildSafePageable(Pageable pageable) {
        Sort sort = pageable.getSort();
        if (sort.isUnsorted()) {
            return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(Sort.Direction.ASC, "name"));
        }
        Sort.Order order = sort.iterator().next();
        String column = SORT_FIELD_MAP.getOrDefault(order.getProperty(), "name");
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
            Sort.by(order.getDirection(), column));
    }
}
