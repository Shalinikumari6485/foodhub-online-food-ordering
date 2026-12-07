package com.foodhub.domain;

public final class Enums {
    private Enums() {}
    public enum Role { CUSTOMER, RESTAURANT_OWNER, DELIVERY_PARTNER, ADMIN }
    public enum OrderStatus { PLACED, CONFIRMED, PREPARING, READY_FOR_PICKUP, OUT_FOR_DELIVERY, DELIVERED, CANCELLED }
    public enum PaymentStatus { PENDING, PAID, FAILED, REFUNDED }
}
