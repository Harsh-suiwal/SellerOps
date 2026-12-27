package com.sellerops.stock;

/** A number of units taken from one batch. */
public record StockPick(StockBatch batch, int quantity) {
}
