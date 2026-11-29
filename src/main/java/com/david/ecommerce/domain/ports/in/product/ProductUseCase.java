package com.david.ecommerce.domain.ports.in.product;

import com.david.ecommerce.application.service.order.OrderTotalItems;
import com.david.ecommerce.domain.model.cart.CartItem;
import com.david.ecommerce.domain.model.order.OrderItem;
import com.david.ecommerce.domain.model.product.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface ProductUseCase {
    List<Product> getAllProducts();

    List<Product> getProductsOrderBy(String order, String dir);

    Page<Product> searchProducts(String term, Integer categoryId, Pageable pageable);

    Product getProductById(UUID id);

    Product getProductBySlug(String slug);

    Product createProduct(Product request);

    void updateProduct(UUID id, Product request);

    void changeStatus(UUID id);

    void checkItem(CartItem cartItem);

    OrderTotalItems checkoutCart(List<CartItem> cartItems, UUID orderId);

    void restoreStock(List<OrderItem> items);
}
