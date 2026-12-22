package br.com.yourmenu.order.core.exception;

public class OrderException extends RuntimeException {
    public enum Code {
        INVALID_REQUEST, OCCUPANCY_NOT_FOUND, OCCUPANCY_CLOSED, TABLE_OCCUPIED, PHONE_ACTIVE,
        ORDERS_PENDING, TOTAL_UNAVAILABLE, KITCHEN_UNAVAILABLE, TAB_NOT_FOUND,
        MENU_ITEM_NOT_FOUND, ORDER_NOT_FOUND, CUSTOMER_AGE_UNVERIFIED, AGE_REQUIREMENT_NOT_MET,
        ORDER_ITEM_NOT_FOUND, INVALID_STATUS_TRANSITION, ORDER_STORE_UNAVAILABLE, INTERNAL_ERROR
    }

    private final Code code;

    public OrderException(Code code, String message) {
        super(message);
        this.code = code;
    }

    public Code code() {
        return code;
    }
}
