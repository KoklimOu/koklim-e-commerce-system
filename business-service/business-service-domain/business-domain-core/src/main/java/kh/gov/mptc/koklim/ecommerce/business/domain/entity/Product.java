package kh.gov.mptc.koklim.ecommerce.business.domain.entity;

import kh.gov.mptc.koklim.ecommerce.business.domain.exception.BusinessDomainException;
import kh.gov.mptc.koklim.ecommerce.domain.entity.BaseEntity;
import kh.gov.mptc.koklim.ecommerce.domain.valueobject.Money;
import kh.gov.mptc.koklim.ecommerce.domain.valueobject.ProductId;

public class Product extends BaseEntity<ProductId> {
    private String name;
    private Money price;
    private int quantity;
    private boolean available;

    private Product(Builder builder) {
        super.setId(builder.id);
        name = builder.name;
        price = builder.price;
        quantity = builder.quantity;
        available = builder.available;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getName() {
        return name;
    }

    public Money getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public boolean isAvailable() {
        return available;
    }

    public void updateWithConfirmedNamePriceAndAvailability(String name, Money price, boolean available) {
        this.name = name;
        this.price = price;
        this.available = available;
    }

    public void reduceStock(int requestedQuantity) {
        if (!available) {
            throw new BusinessDomainException("Product " + getId().value() + " is not available");
        }
        if (requestedQuantity <= 0) {
            throw new BusinessDomainException("Requested quantity must be positive");
        }
        if (quantity < requestedQuantity) {
            throw new BusinessDomainException(
                    "Insufficient stock for product " + getId().value()
                            + ": available=" + quantity + ", requested=" + requestedQuantity);
        }
        this.quantity -= requestedQuantity;
        this.available = this.quantity > 0;
    }

    public void restoreStock(int restoredQuantity) {
        if (restoredQuantity <= 0) {
            throw new BusinessDomainException("Restored quantity must be positive");
        }
        this.quantity += restoredQuantity;
        this.available = true;
    }

    public static final class Builder {
        private ProductId id;
        private String name;
        private Money price;
        private int quantity;
        private boolean available;

        private Builder() {
        }

        public Builder id(ProductId val) {
            id = val;
            return this;
        }

        public Builder name(String val) {
            name = val;
            return this;
        }

        public Builder price(Money val) {
            price = val;
            return this;
        }

        public Builder quantity(int val) {
            quantity = val;
            return this;
        }

        public Builder available(boolean val) {
            available = val;
            return this;
        }

        public Product build() {
            return new Product(this);
        }
    }
}
