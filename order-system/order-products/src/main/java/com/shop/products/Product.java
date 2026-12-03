package com.shop.products;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

/**
 * Базовий товар. Гетери і protected-конструктор (name, price) генерує Lombok;
 * підкласи викликають його через super(...) у своїх конструкторах з @Builder.
 */
@Getter
@ToString
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class Product {
    protected final String name;
    protected final double price;

    /** Тип товару для виводу (Електроніка, Одяг...). */
    public abstract String getCategory();
}
