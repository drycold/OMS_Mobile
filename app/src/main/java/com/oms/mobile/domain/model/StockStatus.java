package com.oms.mobile.domain.model;

/**
 * StockStatus: Ürünlerin stok durumlarını temsil eden enum (sabitler kümesi).
 * Arama ve filtreleme işlemlerinde "Stokta Var" veya "Stokta Yok" ayrımı yapmak için kullanılır.
 */
public enum StockStatus {
    IN_STOCK,     // Ürün stokta mevcut
    OUT_OF_STOCK  // Ürün tükendi
}
