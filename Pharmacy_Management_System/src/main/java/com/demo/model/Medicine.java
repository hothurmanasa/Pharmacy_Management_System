package com.demo.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Medicine {

	public static final int LOW_STOCK_LIMIT = 10;
	public static final int EXPIRY_ALERT_DAYS = 30;

	private int id;
	private String name;
	private String manufacturer;
	private BigDecimal price;
	private int stockQuantity;
	private LocalDate expiryDate;

	public Medicine() {
	}

	public Medicine(String name, String manufacturer, BigDecimal price, int stockQuantity, LocalDate expiryDate) {
		this.name = name;
		this.manufacturer = manufacturer;
		this.price = price;
		this.stockQuantity = stockQuantity;
		this.expiryDate = expiryDate;
	}

	public int getId() { return id; }
	public void setId(int id) { this.id = id; }

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }

	public String getManufacturer() { return manufacturer; }
	public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }

	public BigDecimal getPrice() { return price; }
	public void setPrice(BigDecimal price) { this.price = price; }

	public int getStockQuantity() { return stockQuantity; }
	public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }

	public LocalDate getExpiryDate() { return expiryDate; }
	public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

	// ---- derived status flags (used by JSP as ${m.expired}, ${m.lowStock} ...) ----
	public boolean isExpired() {
		return expiryDate != null && expiryDate.isBefore(LocalDate.now());
	}

	public boolean isExpiringSoon() {
		if (expiryDate == null || isExpired()) return false;
		return ChronoUnit.DAYS.between(LocalDate.now(), expiryDate) <= EXPIRY_ALERT_DAYS;
	}

	public boolean isLowStock() {
		return stockQuantity < LOW_STOCK_LIMIT;
	}
}
