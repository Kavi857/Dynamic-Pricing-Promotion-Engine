package com.promotionengine.order.dto;

import java.util.List;

public class CheckoutRequest {
    private List<CheckoutItemRequest> items;
    private List<String> couponCodes;
    private double deliveryCharges;

    public CheckoutRequest() {}

    public List<CheckoutItemRequest> getItems() { return items; }
    public void setItems(List<CheckoutItemRequest> items) { this.items = items; }
    public List<String> getCouponCodes() { return couponCodes; }
    public void setCouponCodes(List<String> couponCodes) { this.couponCodes = couponCodes; }
    public double getDeliveryCharges() { return deliveryCharges; }
    public void setDeliveryCharges(double deliveryCharges) { this.deliveryCharges = deliveryCharges; }
}
