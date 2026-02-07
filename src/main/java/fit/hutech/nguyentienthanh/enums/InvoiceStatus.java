package fit.hutech.nguyentienthanh.enums;

public enum InvoiceStatus {
    PENDING("Chờ xác nhận"),
    PROCESSING("Đang xử lý"),
    DELIVERING("Đang giao hàng"),
    DELIVERED("Đã giao hàng"),
    CANCELLED("Đã hủy");

    private final String displayValue;

    InvoiceStatus(String displayValue) {
        this.displayValue = displayValue;
    }

    public String getDisplayValue() {
        return displayValue;
    }
}
