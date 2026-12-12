package com.codivora.education.cart;

import com.codivora.education.cart.catalog.ProductCatalog;
import com.codivora.education.cart.domain.Cart;
import com.codivora.education.cart.domain.Money;
import com.codivora.education.cart.domain.Product;
import com.codivora.education.cart.domain.Region;
import com.codivora.education.cart.exception.EmptyCartException;
import com.codivora.education.cart.exception.OutOfStockException;
import com.codivora.education.cart.exception.PriceChangedException;
import com.codivora.education.cart.inventory.InMemoryInventoryService;
import com.codivora.education.cart.inventory.InventoryService;
import com.codivora.education.cart.order.Order;
import com.codivora.education.cart.pricing.BuyXGetY;
import com.codivora.education.cart.pricing.FlatOff;
import com.codivora.education.cart.pricing.FlatRateShipping;
import com.codivora.education.cart.pricing.PercentOff;
import com.codivora.education.cart.pricing.PriceBreakdown;
import com.codivora.education.cart.pricing.PricingPipeline;
import com.codivora.education.cart.pricing.PricingRule;
import com.codivora.education.cart.pricing.RegionTax;
import com.codivora.education.cart.pricing.RuleConstraints;
import com.codivora.education.cart.pricing.ShippingStrategy;
import com.codivora.education.cart.pricing.TaxStrategy;
import com.codivora.education.cart.service.CartMergeService;
import com.codivora.education.cart.service.CheckoutService;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public final class CartDemo {
  private CartDemo() {}

  public static void main(String[] args) throws InterruptedException {
    stackingOrderDrill();
    clampAtZeroDrill();
    priceChangedDrill();
    oversellRaceDrill();
    idempotentCheckoutDrill();
    guestMergeDrill();
    emptyCartDrill();
  }

  private static void stackingOrderDrill() {
    section("1. Stacking ORDER is a revenue decision (same rules, different total)");
    ProductCatalog catalog = catalog();
    Cart cart = Cart.forOwner("c1", "u1", Region.KARNATAKA, 10);
    cart.addItem(catalog.require("p-shirt"), 3);
    cart.addItem(catalog.require("p-jeans"), 1);
    cart.applyCoupon("SAVE10");
    PricingRule b2g1 = new BuyXGetY("B2G1", "p-shirt", 2, 1, RuleConstraints.none());
    PricingRule save10 = new PercentOff("SAVE10", "10", RuleConstraints.minSpend(Money.of(500)));
    ShippingStrategy shipping = new FlatRateShipping(Money.of(99), Money.of(2000));
    TaxStrategy tax = RegionTax.standard();
    PricingPipeline bogoFirst = new PricingPipeline(List.of(b2g1, save10), shipping, tax);
    PricingPipeline couponFirst = new PricingPipeline(List.of(save10, b2g1), shipping, tax);
    print("subtotal = " + cart.subtotal());
    PriceBreakdown a = bogoFirst.price(cart);
    PriceBreakdown b = couponFirst.price(cart);
    print(
        "[B2G1 then SAVE10] discounts "
            + a.discountTotal()
            + " -> pre-tax base "
            + a.discountedBase());
    print(
        "[SAVE10 then B2G1] discounts "
            + b.discountTotal()
            + " -> pre-tax base "
            + b.discountedBase());
    print(
        "order flip changes pre-tax base by "
            + b.discountedBase().minus(a.discountedBase())
            + " (declared policy, not accident)");
  }

  private static void clampAtZeroDrill() {
    section("2. Discounts exceeding subtotal clamp at zero");
    ProductCatalog catalog = catalog();
    Cart cart = Cart.forOwner("c2", "u1", Region.KARNATAKA, 10);
    cart.addItem(catalog.require("p-shirt"), 3);
    cart.applyCoupon("MEGA");
    PricingRule mega = new FlatOff("MEGA", Money.of(5000), RuleConstraints.none());
    PricingPipeline pipeline =
        new PricingPipeline(
            List.of(mega),
            new FlatRateShipping(Money.of(99), Money.of(2000)),
            RegionTax.standard());
    PriceBreakdown breakdown = pipeline.price(cart);
    print(
        "subtotal "
            + breakdown.subtotal()
            + ", flat off 5000 applied "
            + breakdown.discountTotal());
    print("pre-tax base clamped to " + breakdown.discountedBase() + ", tax " + breakdown.tax());
  }

  private static void priceChangedDrill() {
    section("3. Snapshot at add + revalidate at checkout surfaces price drift");
    ProductCatalog catalog = catalog();
    InventoryService inventory = inventory();
    Cart cart = Cart.forOwner("c3", "u1", Region.KARNATAKA, 10);
    cart.addItem(catalog.require("p-shirt"), 2);
    catalog.save(new Product("p-shirt", "Cotton Shirt", "APPAREL", Money.of(450)));
    CheckoutService checkout = new CheckoutService(catalog, inventory, simplePipeline());
    try {
      checkout.checkout(cart, "key-3");
    } catch (PriceChangedException e) {
      print("checkout blocked -> " + e.getMessage());
      e.changes()
          .forEach(
              change ->
                  print(
                      "  "
                          + change.productId()
                          + " snapshot "
                          + change.snapshotPrice()
                          + " now "
                          + change.currentPrice()));
    }
  }

  private static void oversellRaceDrill() throws InterruptedException {
    section("4. Oversell: last unit, two buyers, atomic claim picks exactly one");
    ProductCatalog catalog = catalog();
    InventoryService inventory = inventory();
    CheckoutService checkout = new CheckoutService(catalog, inventory, simplePipeline());
    Cart buyerA = cartWithPhone(catalog, "A");
    Cart buyerB = cartWithPhone(catalog, "B");
    AtomicInteger winners = new AtomicInteger();
    AtomicInteger losers = new AtomicInteger();
    CountDownLatch start = new CountDownLatch(1);
    Runnable a = attempt(checkout, buyerA, "key-A", start, winners, losers);
    Runnable b = attempt(checkout, buyerB, "key-B", start, winners, losers);
    Thread ta = new Thread(a);
    Thread tb = new Thread(b);
    ta.start();
    tb.start();
    start.countDown();
    ta.join();
    tb.join();
    print(
        "phone stock was 1 -> winners " + winners.get() + ", out-of-stock losers " + losers.get());
    print("remaining phone stock = " + inventory.available("p-phone"));
  }

  private static void idempotentCheckoutDrill() {
    section("5. Idempotent checkout: double-click Pay returns the SAME order");
    ProductCatalog catalog = catalog();
    InventoryService inventory = inventory();
    CheckoutService checkout = new CheckoutService(catalog, inventory, simplePipeline());
    Cart cart = cartWithPhone(catalog, "IDEM");
    Order first = checkout.checkout(cart, "same-key");
    Order second = checkout.checkout(cart, "same-key");
    print("first  order id = " + first.id());
    print("second order id = " + second.id() + " (same, stock claimed once)");
    print("remaining phone stock = " + inventory.available("p-phone"));
  }

  private static void guestMergeDrill() {
    section("6. Guest cart merge on login (union, summed qty, idempotent)");
    ProductCatalog catalog = catalog();
    Cart guest = Cart.forGuest("g1", "tok", Region.KARNATAKA, 5);
    guest.addItem(catalog.require("p-shirt"), 2);
    guest.addItem(catalog.require("p-mug"), 1);
    Cart account = Cart.forOwner("a1", "u1", Region.KARNATAKA, 5);
    account.addItem(catalog.require("p-shirt"), 1);
    account.addItem(catalog.require("p-jeans"), 1);
    CartMergeService merge = new CartMergeService();
    merge.merge(guest, account);
    print(
        "after merge -> shirt "
            + qty(account, "p-shirt")
            + ", mug "
            + qty(account, "p-mug")
            + ", jeans "
            + qty(account, "p-jeans")
            + "; guest status "
            + guest.status());
    merge.merge(guest, account);
    print("retried merge -> shirt still " + qty(account, "p-shirt") + " (no double count)");
  }

  private static void emptyCartDrill() {
    section("7. Empty cart cannot check out");
    ProductCatalog catalog = catalog();
    CheckoutService checkout = new CheckoutService(catalog, inventory(), simplePipeline());
    Cart cart = Cart.forOwner("c7", "u1", Region.KARNATAKA, 5);
    try {
      checkout.checkout(cart, "key-7");
    } catch (EmptyCartException e) {
      print("checkout blocked -> " + e.getMessage());
    }
  }

  private static Runnable attempt(
      CheckoutService checkout,
      Cart cart,
      String key,
      CountDownLatch start,
      AtomicInteger winners,
      AtomicInteger losers) {
    return () -> {
      await(start);
      try {
        checkout.checkout(cart, key);
        winners.incrementAndGet();
      } catch (OutOfStockException e) {
        losers.incrementAndGet();
      }
    };
  }

  private static Cart cartWithPhone(ProductCatalog catalog, String suffix) {
    Cart cart = Cart.forOwner("cart-" + suffix, "u-" + suffix, Region.KARNATAKA, 5);
    cart.addItem(catalog.require("p-phone"), 1);
    return cart;
  }

  private static int qty(Cart cart, String productId) {
    return cart.item(productId).map(item -> item.quantity()).orElse(0);
  }

  private static PricingPipeline simplePipeline() {
    return new PricingPipeline(
        List.of(), new FlatRateShipping(Money.of(99), Money.of(2000)), RegionTax.standard());
  }

  private static ProductCatalog catalog() {
    ProductCatalog catalog = new ProductCatalog();
    catalog.save(new Product("p-shirt", "Cotton Shirt", "APPAREL", Money.of(400)));
    catalog.save(new Product("p-jeans", "Denim Jeans", "APPAREL", Money.of(1200)));
    catalog.save(new Product("p-mug", "Coffee Mug", "HOME", Money.of(250)));
    catalog.save(new Product("p-phone", "Budget Phone", "ELECTRONICS", Money.of(9999)));
    return catalog;
  }

  private static InventoryService inventory() {
    InMemoryInventoryService inventory = new InMemoryInventoryService();
    inventory.restock("p-shirt", 100);
    inventory.restock("p-jeans", 100);
    inventory.restock("p-mug", 100);
    inventory.restock("p-phone", 1);
    return inventory;
  }

  private static void await(CountDownLatch latch) {
    try {
      latch.await();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
