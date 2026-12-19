package org.springframework.samples.petclinic.owner;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import org.springframework.samples.petclinic.model.BaseEntity;

import java.math.BigDecimal;

@Entity
@Table(name = "service_catalog")
public class ServiceCatalog extends BaseEntity {

	@Column(nullable = false)
	@NotBlank(message = "Название услуги обязательно")
	private String name;

	@Column(nullable = false, precision = 10, scale = 2)
	@DecimalMin(value = "0.0", message = "Цена не может быть отрицательной")
	private BigDecimal price;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

}
