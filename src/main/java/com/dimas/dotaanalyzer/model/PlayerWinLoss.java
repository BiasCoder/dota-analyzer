package com.dimas.dotaanalyzer.model;

import java.util.Locale;

public record PlayerWinLoss(int win, int lose) {

    public long games() {
        return (long) win + lose;
    }

    public String formattedWinRate() {
        return String.format(Locale.forLanguageTag("id-ID"), "%.1f%%", 100.0 * win / games());
    }
}
