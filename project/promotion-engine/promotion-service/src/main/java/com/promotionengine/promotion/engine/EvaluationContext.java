package com.promotionengine.promotion.engine;

import com.promotionengine.promotion.dto.CartItemRequest;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EvaluationContext {
    private double cartTotal;
    private int itemCount;
    private int maxQuantity;
    private List<String> categories = new ArrayList<>();
    private List<String> productNames = new ArrayList<>();
    private List<String> couponCodes = new ArrayList<>();

    public EvaluationContext(List<CartItemRequest> items, List<String> coupons) {
        for (CartItemRequest item : items) {
            this.cartTotal += item.getUnitPrice() * item.getQuantity();
            this.itemCount += item.getQuantity();
            this.maxQuantity = Math.max(this.maxQuantity, item.getQuantity());
            if (item.getCategoryName() != null) this.categories.add(item.getCategoryName());
            if (item.getProductName() != null) this.productNames.add(item.getProductName());
            if (item.getCouponCodes() != null) this.couponCodes.addAll(item.getCouponCodes());
        }
        if (coupons != null) this.couponCodes.addAll(coupons);
        this.couponCodes = new ArrayList<>(new HashSet<>(this.couponCodes));
    }

    public double getCartTotal() { return cartTotal; }
    public int getItemCount() { return itemCount; }
    public int getMaxQuantity() { return maxQuantity; }
    public List<String> getCategories() { return categories; }
    public List<String> getProductNames() { return productNames; }
    public List<String> getCouponCodes() { return couponCodes; }
}
