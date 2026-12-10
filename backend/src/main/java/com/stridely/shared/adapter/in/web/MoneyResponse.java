package com.stridely.shared.adapter.in.web;

/** {@code amount} là chuỗi để JavaScript không đọc thành số thực. */
public record MoneyResponse(String amount, String currency) {

    public static MoneyResponse vnd(long amount) {
        return new MoneyResponse(Long.toString(amount), "VND");
    }
}
