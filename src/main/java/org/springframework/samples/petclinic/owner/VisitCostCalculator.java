package org.springframework.samples.petclinic.owner;

import java.util.Collection;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class VisitCostCalculator {

	public BigDecimal calculateLineCost(VisitServiceItem item) {
		if (item.getPriceAtBooking() == null || item.getQuantity() <= 0) {
			return BigDecimal.ZERO;
		}
		return item.getPriceAtBooking().multiply(BigDecimal.valueOf(item.getQuantity()));
	}

	public BigDecimal calculateTotal(Collection<VisitServiceItem> items) {
		if (items == null) {
			return BigDecimal.ZERO;
		}
		return items.stream().map(this::calculateLineCost).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

}
