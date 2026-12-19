CREATE DATABASE IF NOT EXISTS petclinic
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE petclinic;

CREATE TABLE IF NOT EXISTS service_catalog (
    id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS visit_service_items (
    id INT NOT NULL AUTO_INCREMENT,
    visit_id INT UNSIGNED NOT NULL,
    service_id INT NOT NULL,
    quantity INT NOT NULL,
    price_at_booking DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_vsi_visit FOREIGN KEY (visit_id) REFERENCES visits(id),
    CONSTRAINT fk_vsi_service FOREIGN KEY (service_id) REFERENCES service_catalog(id)
);

INSERT IGNORE INTO service_catalog (id, name, price) VALUES
(1, 'Осмотр', 500.00),
(2, 'Вакцинация', 1200.00),
(3, 'УЗИ', 1500.00);
```

Также создай test-data/test-cases.md:

```markdown
# Тестовые данные

## Корректные
- Услуга «Осмотр», цена 500.00, количество 2 → 1000.00.
- Услуга «Вакцинация», цена 1200.00, количество 1 → 1200.00.

## Граничные
- Количество 1 → минимально допустимое.
- Цена 0.00 → допустима (не отрицательная).

## Ошибочные
- Цена -100.00 → должна быть отклонена.
- Количество 0 → должно быть отклонено.
- Количество -1 → должно быть отклонено.
