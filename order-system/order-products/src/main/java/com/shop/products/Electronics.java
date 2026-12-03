package com.shop.products;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString(callSuper = true)
public class Electronics extends Product {
    private final String model;
    private final int warrantyMonths;

    /**
     * Патерн Builder (Lombok @Builder). Анотація стоїть на конструкторі, а не на класі,
     * щоб білдер містив і поля батьківського класу Product (name, price).
     */
    @Builder
    public Electronics(String name, double price, String model, int warrantyMonths) {
        super(name, price);
        this.model = model;
        this.warrantyMonths = warrantyMonths;
    }

    @Override
    public String getCategory() {
        return "Електроніка";
    }
}
