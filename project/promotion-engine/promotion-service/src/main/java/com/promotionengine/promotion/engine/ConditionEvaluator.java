package com.promotionengine.promotion.engine;

import com.promotionengine.promotion.dto.CartItemRequest;
import com.promotionengine.promotion.model.PromotionCondition;

import java.util.List;

public class ConditionEvaluator {

    public static boolean evaluate(List<PromotionCondition> conditions, EvaluationContext ctx) {
        for (PromotionCondition c : conditions) {
            if (!evaluateSingle(c, ctx)) {
                return false;
            }
        }
        return true;
    }

    private static boolean evaluateSingle(PromotionCondition c, EvaluationContext ctx) {
        Object actual = resolveField(c.getField(), ctx);
        if (actual == null) return false;
        return compare(actual, c.getOperator(), c.getValue());
    }

    private static Object resolveField(String field, EvaluationContext ctx) {
        switch (field) {
            case "cartTotal": return ctx.getCartTotal();
            case "itemCount": return ctx.getItemCount();
            case "category": return ctx.getCategories();
            case "productName": return ctx.getProductNames();
            case "minQuantity": return ctx.getMaxQuantity();
            case "couponCode": return ctx.getCouponCodes();
            default: return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static boolean compare(Object actual, String operator, String expected) {
        if (actual instanceof Number) {
            double a = ((Number) actual).doubleValue();
            double e = Double.parseDouble(expected);
            return switch (operator) {
                case "==" -> a == e;
                case ">" -> a > e;
                case ">=" -> a >= e;
                case "<" -> a < e;
                case "<=" -> a <= e;
                case "!=" -> a != e;
                default -> false;
            };
        }
        if (actual instanceof List<?> list) {
            List<String> items = (List<String>) actual;
            return switch (operator) {
                case "contains" -> items.stream().anyMatch(i -> i.equalsIgnoreCase(expected));
                case "not_contains" -> items.stream().noneMatch(i -> i.equalsIgnoreCase(expected));
                case "in" -> items.stream().anyMatch(i -> i.equalsIgnoreCase(expected));
                default -> false;
            };
        }
        String a = String.valueOf(actual);
        return switch (operator) {
            case "==" -> a.equalsIgnoreCase(expected);
            case "!=" -> !a.equalsIgnoreCase(expected);
            case "contains" -> a.contains(expected);
            default -> false;
        };
    }
}
