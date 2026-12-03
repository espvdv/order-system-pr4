package com.shop.products;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString(callSuper = true)
public class Clothing extends Product {
    private final String size;
    private final String color;

    /**
     * Патерн Builder (Lombok @Builder). Анотація стоїть на конструкторі, а не на класі,
     * щоб білдер містив і поля батьківського класу Product (name, price).
     */
    @Builder
    public Clothing(String name, double price, String size, String color) {
        super(name, price);
        this.size = size;
        this.color = color;
    }

    @Override
    public String getCategory() {
        return "Одяг";
    }
}
