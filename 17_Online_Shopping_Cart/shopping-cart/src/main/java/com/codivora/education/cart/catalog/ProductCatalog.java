package com.codivora.education.cart.catalog;

import com.codivora.education.cart.domain.Product;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class ProductCatalog {
  private final ConcurrentHashMap<String, Product> products = new ConcurrentHashMap<>();

  public void save(Product product) {
    products.put(product.id(), product);
  }

  public Optional<Product> find(String productId) {
    return Optional.ofNullable(products.get(productId));
  }

  public Product require(String productId) {
    return find(productId)
        .orElseThrow(() -> new IllegalArgumentException("unknown product: " + productId));
  }
}
