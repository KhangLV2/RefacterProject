package com.sapo.mockproject.shared.domain.exception;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum ExceptionVariable {
    // dinh nghia loi (code, status response, message)
    USER_NOT_FOUND(1000, "User not found", HttpStatus.BAD_REQUEST),
    USERNAME_ALREADY_EXISTS(1001, "Username already exists", HttpStatus.BAD_REQUEST),
    USER_DELETED(1002, "User is deleted", HttpStatus.BAD_REQUEST),
    USERNAME_PASSWORD_INVALID(1003, "Username or password is invalid", HttpStatus.BAD_REQUEST),
    CODE_INVALID(1004, "Code is invalid", HttpStatus.BAD_REQUEST),

    SUPPLIER_NOT_FOUND(1100, "Supplier not found", HttpStatus.BAD_REQUEST),

    // Purchase Order
    PURCHASE_ORDER_CODE_EXISTED(1200, "PurchaseOrder code is existed", HttpStatus.BAD_REQUEST),
    PURCHASE_ORDER_ITEMS_EMPTY(1201, "PurchaseOrderItems are empty", HttpStatus.BAD_REQUEST),
    PURCHASE_ORDER_NOT_FOUND(1202, "PurchaseOrder not found", HttpStatus.BAD_REQUEST),

    // Product,
    PRODUCT_VARIANT_NOT_FOUND(1300, "Product variant not found", HttpStatus.BAD_REQUEST),
    PRODUCT_NOT_FOUND(1301, "Product not found", HttpStatus.BAD_REQUEST),

    CATEGORY_NOT_FOUND(1400, "Category not found", HttpStatus.BAD_REQUEST),

    UNAUTHORIZED(1500, "Unauthorized", HttpStatus.UNAUTHORIZED),
    SERVER_INTERNAL_ERROR(1501, "Internal server error", HttpStatus.INTERNAL_SERVER_ERROR),
    FORBIDDEN(1502, "Not allow access to resource", HttpStatus.FORBIDDEN),

    // Goods Receipt
    GOODS_RECEIPT_NOT_FOUND(1600, "GoodsReceipt not found", HttpStatus.BAD_REQUEST),
    STOCK_CONCURRENT_UPDATE(1601, "Retry receive goods timeout", HttpStatus.INTERNAL_SERVER_ERROR),
    RECEIPT_ALREADY_PAID(1062, "GoodsReceipt is paid", HttpStatus.OK),

    // Transaction,
    AMOUNT_PAYMENT_INVALID(1700, "Amount payment invalid", HttpStatus.BAD_REQUEST),

    // Payment method
    PAYMENT_METHOD_NOT_FOUND(1800, "Payment method not found" , HttpStatus.BAD_REQUEST),

    // Export File
    META_TYPE_OF_FILE_NOT_SUPPORT(1900, "Meta type of file not support", HttpStatus.BAD_REQUEST)
    ;

    Integer code;
    String message;
    HttpStatus status;
}