package com.david.ecommerce.domain.ports.in.product;

import com.david.ecommerce.domain.model.order.OrderTotalItems;
import com.david.ecommerce.domain.model.cart.CartItem;
import com.david.ecommerce.domain.model.order.OrderItem;
import com.david.ecommerce.domain.model.product.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface ProductUseCase {
    Page<Product> getAllProducts(Pageable pageable);

    Page<Product> getActiveProducts(Pageable pageable);

    Page<Product> searchProducts(String term, Integer categoryId, Pageable pageable);

    Product getProductById(UUID id);

    Product getActiveProductById(UUID id);

    Product getActiveProductBySlug(String slug);

    Product createProduct(Product request);

    void updateProduct(UUID id, Product request);

    Product changeStock(UUID id, int change);

    void changeStatus(UUID id);

    void checkItem(CartItem cartItem);

    OrderTotalItems checkoutCart(List<CartItem> cartItems, UUID orderId);

    void restoreStock(List<OrderItem> items);
}
