package model.order;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class HappyHourPricing implements PricingStrategy { /**applying a discount every saturday from 11am to 12pm*/

    /** Decided once, when the order is created. */
    private final boolean active;

    public HappyHourPricing() {
        LocalDateTime now = LocalDateTime.now();
        active = now.getDayOfWeek() == DayOfWeek.SATURDAY
                && !now.toLocalTime().isBefore(LocalTime.of(11, 0))
                && now.toLocalTime().isBefore(LocalTime.of(12, 0));
    }

    @Override
    public int apply(int subtotal) {
        return active ? (int) (subtotal * 0.80) : subtotal;
    }
}
