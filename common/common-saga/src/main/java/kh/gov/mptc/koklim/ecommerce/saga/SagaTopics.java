package kh.gov.mptc.koklim.ecommerce.saga;

public final class SagaTopics {
    private SagaTopics() {}

    public static final String BUSINESS_REDUCE_STOCK  = "saga-business-reduce-stock";
    public static final String BUSINESS_RESTORE_STOCK = "saga-business-restore-stock";
    public static final String PAYMENT_PAY            = "saga-payment-pay";
    public static final String PAYMENT_REFUND         = "saga-payment-refund";
}
