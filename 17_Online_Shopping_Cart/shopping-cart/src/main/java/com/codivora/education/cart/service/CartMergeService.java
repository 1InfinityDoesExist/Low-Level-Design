package com.codivora.education.cart.service;

import com.codivora.education.cart.domain.Cart;
import com.codivora.education.cart.domain.CartStatus;
import com.codivora.education.cart.domain.Product;
import org.springframework.stereotype.Service;

@Service
public class CartMergeService {
  public Cart merge(Cart guestCart, Cart accountCart) {
    if (guestCart.status() == CartStatus.MERGED) {
      return accountCart;
    }
    guestCart
        .items()
        .forEach(
            item -> {
              Product asProduct =
                  new Product(
                      item.productId(), item.name(), item.category(), item.unitPriceAtAdd());
              accountCart.addItem(asProduct, item.quantity());
            });
    guestCart.markMerged();
    return accountCart;
  }
}
