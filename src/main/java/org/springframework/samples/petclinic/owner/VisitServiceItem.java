package org.springframework.samples.petclinic.owner;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import org.springframework.samples.petclinic.model.BaseEntity;

import java.math.BigDecimal;

@Entity
@Table(name = "visit_service_items")
public class VisitServiceItem extends BaseEntity {

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "visit_id", nullable = false)
	private Visit visit;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "service_id", nullable = false)
	private ServiceCatalog service;

	@Column(nullable = false)
	@Min(value = 1, message = "Количество должно быть положительным")
	private int quantity;

	@Column(name = "price_at_booking", nullable = false, precision = 10, scale = 2)
	private BigDecimal priceAtBooking;

	// Геттеры и сеттеры
	public Visit getVisit() {
		return visit;
	}

	public void setVisit(Visit visit) {
		this.visit = visit;
	}

	public ServiceCatalog getService() {
		return service;
	}

	public void setService(ServiceCatalog service) {
		this.service = service;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

	public BigDecimal getPriceAtBooking() {
		return priceAtBooking;
	}

	public void setPriceAtBooking(BigDecimal priceAtBooking) {
		this.priceAtBooking = priceAtBooking;
	}

}
