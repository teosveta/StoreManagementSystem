package com.store.service;

import com.store.enums.ProductCategory;
import com.store.model.Product;
import com.store.utils.DateUtils;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class PricingService {
    private final BigDecimal foodMarkupPercent;
    private final BigDecimal nonFoodMarkupPercent;
    private final int nearExpiryDaysThreshold;
    private final BigDecimal nearExpiryDiscountPercent;

    public PricingService(BigDecimal foodMarkupPercent, BigDecimal nonFoodMarkupPercent,
                          int nearExpiryDaysThreshold, BigDecimal nearExpiryDiscountPercent) {
        this.foodMarkupPercent = foodMarkupPercent;
        this.nonFoodMarkupPercent = nonFoodMarkupPercent;
        this.nearExpiryDaysThreshold = nearExpiryDaysThreshold;
        this.nearExpiryDiscountPercent = nearExpiryDiscountPercent;
    }

    public BigDecimal calculateSellingPrice(Product product) {
        BigDecimal basePrice = product.getDeliveryPrice();
        BigDecimal markupPercent = (product.getCategory() == ProductCategory.FOOD)
                ? foodMarkupPercent : nonFoodMarkupPercent;

        BigDecimal sellingPrice = basePrice.multiply(
                BigDecimal.ONE.add(markupPercent.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP))
        );

        // Прилага отстъпка за близо изтичащи продукти (само ако има дата на годност)
        if (product.getExpirationDate().isPresent() &&
                DateUtils.isNearExpiry(product.getExpirationDate().get(), nearExpiryDaysThreshold)) {
            sellingPrice = sellingPrice.multiply(
                    BigDecimal.ONE.subtract(nearExpiryDiscountPercent.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP))
            );
        }

        return sellingPrice.setScale(2, RoundingMode.HALF_UP);
    }
}
