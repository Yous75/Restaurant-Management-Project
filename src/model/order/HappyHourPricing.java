package model.order;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class HappyHourPricing implements PricingStrategy { /**applying a discount everu saturday from 11am to 12am*/

    @Override
    public int apply(int subtotal) {
        LocalDateTime now = LocalDateTime.now();
        boolean isSaturday = now.getDayOfWeek() == DayOfWeek.SATURDAY;
        boolean isHappyHour = !now.toLocalTime().isBefore(LocalTime.of(11, 0)) && now.toLocalTime().isBefore(LocalTime.of(12, 0));
        if (isSaturday && isHappyHour) {
            return (int) (subtotal * 0.80);
        }
        return subtotal;
    }
}