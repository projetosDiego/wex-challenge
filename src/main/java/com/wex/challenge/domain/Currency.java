package com.wex.challenge.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "currencies")
public class Currency {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "country_currency_desc", unique = true, nullable = false)
    private String countryCurrencyDesc;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    public Currency() {}

    public Currency(String countryCurrencyDesc, String displayName) {
        this.countryCurrencyDesc = countryCurrencyDesc;
        this.displayName = displayName;
    }

    public UUID getId() {
        return id;
    }

    public String getCountryCurrencyDesc() {
        return countryCurrencyDesc;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Currency currency = (Currency) o;
        return Objects.equals(id, currency.id) && Objects.equals(countryCurrencyDesc, currency.countryCurrencyDesc) && Objects.equals(displayName, currency.displayName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, countryCurrencyDesc, displayName);
    }
}
