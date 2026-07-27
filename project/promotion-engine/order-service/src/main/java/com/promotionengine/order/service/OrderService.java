package com.promotionengine.order.service;

import com.promotionengine.order.dto.CartItemRequest;
import com.promotionengine.order.dto.CheckoutRequest;
import com.promotionengine.order.dto.EvaluationRequest;
import com.promotionengine.order.dto.EvaluationResult;
import com.promotionengine.order.feign.ProductClient;
import com.promotionengine.order.feign.PromotionClient;
import com.promotionengine.order.model.AppliedPromotion;
import com.promotionengine.order.model.Order;
import com.promotionengine.order.model.OrderItem;
import com.promotionengine.order.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    private final ProductClient productClient;
    private final PromotionClient promotionClient;
    private final OrderRepository orderRepository;

    public OrderService(ProductClient productClient, PromotionClient promotionClient, OrderRepository orderRepository) {
        this.productClient = productClient;
        this.promotionClient = promotionClient;
        this.orderRepository = orderRepository;
    }

    public EvaluationResult checkout(CheckoutRequest request) {
        List<CartItemRequest> cartItems = new ArrayList<>();
        for (var item : request.getItems()) {
            Map<String, Object> product = productClient.getProductById(item.getProductId());
            if (product == null) {
                throw new RuntimeException("Product not found: " + item.getProductId());
            }
            CartItemRequest ci = new CartItemRequest();
            ci.setProductId(((Number) product.get("id")).longValue());
            ci.setProductName((String) product.get("name"));
            Object cat = product.get("categoryName");
            ci.setCategoryName(cat != null ? cat.toString() : null);
            ci.setQuantity(item.getQuantity());
            ci.setUnitPrice(((Number) product.get("price")).doubleValue());
            cartItems.add(ci);
        }

        EvaluationRequest evalReq = new EvaluationRequest();
        evalReq.setItems(cartItems);
        evalReq.setCouponCodes(request.getCouponCodes());
        evalReq.setDeliveryCharges(request.getDeliveryCharges());

        EvaluationResult result = promotionClient.evaluate(evalReq);

        Order order = new Order();
        order.setCartTotal(result.getCartTotal());
        order.setTotalDiscount(result.getTotalDiscount());
        order.setCashbackEarned(result.getCashbackEarned());
        order.setDeliveryCharges(result.getDeliveryCharges());
        order.setFinalPayable(result.getFinalPayable());
        if (result.getSelectedPromotion() != null) {
            order.setSelectedPromotionName(result.getSelectedPromotion().getPromotionName());
        }
        order.setSelectionReason(result.getSelectionReason());
        order.setCreatedAt(LocalDateTime.now());
        Order saved = orderRepository.save(order);

        if (result.getEvaluatedPromotions() != null) {
            for (var pe : result.getEvaluatedPromotions()) {
                if (pe.isSelected()) {
                    AppliedPromotion ap = new AppliedPromotion();
                    ap.setPromotionId(pe.getPromotionId());
                    ap.setPromotionName(pe.getPromotionName());
                    ap.setType(pe.getType());
                    ap.setDiscountAmount(pe.getDiscountAmount());
                    ap.setCashbackAmount(pe.getCashbackAmount());
                    ap.setSelected(true);
                    ap.setOrder(saved);
                }
            }
        }

        return result;
    }

    public List<Order> getOrderHistory() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }
}
