package com.promotionengine.promotion.dto;

import java.util.List;

public class EvaluationRequest {
    private List<CartItemRequest> items;
    private List<String> couponCodes;
    private double deliveryCharges;

    public EvaluationRequest() {}

    public List<CartItemRequest> getItems() { return items; }
    public void setItems(List<CartItemRequest> items) { this.items = items; }
    public List<String> getCouponCodes() { return couponCodes; }
    public void setCouponCodes(List<String> couponCodes) { this.couponCodes = couponCodes; }
    public double getDeliveryCharges() { return deliveryCharges; }
    public void setDeliveryCharges(double deliveryCharges) { this.deliveryCharges = deliveryCharges; }
}
