package com.dimas.dotaanalyzer.model;

import java.util.List;

public record PlayerProfileView(PlayerProfile profile, PlayerWinLoss winLoss, List<FavoriteHero> favoriteHeroes) {

    public record FavoriteHero(HeroInfo hero, int games) {}
}
