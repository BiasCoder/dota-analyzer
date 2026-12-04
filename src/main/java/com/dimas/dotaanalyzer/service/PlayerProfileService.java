package com.dimas.dotaanalyzer.service;

import com.dimas.dotaanalyzer.model.HeroInfo;
import com.dimas.dotaanalyzer.model.PlayerHeroStats;
import com.dimas.dotaanalyzer.model.PlayerProfile;
import com.dimas.dotaanalyzer.model.PlayerProfileView;
import com.dimas.dotaanalyzer.model.PlayerProfileView.FavoriteHero;
import com.dimas.dotaanalyzer.model.PlayerWinLoss;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.springframework.stereotype.Service;

@Service
public class PlayerProfileService {

    private final OpenDotaClient client;
    private final HeroService heroService;

    public PlayerProfileService(OpenDotaClient client, HeroService heroService) {
        this.client = client;
        this.heroService = heroService;
    }

    PlayerProfile requireProfile(long accountId) {
        PlayerProfile profile = client.fetchPlayerProfile(accountId);
        if (profile == null || !profile.hasProfile()) {
            throw new IllegalArgumentException(
                    "Pemain dengan Dota ID " + accountId
                            + " tidak ditemukan atau profil Match Data belum dibuka (Expose Public Match Data).");
        }
        return profile;
    }

    public PlayerProfileView loadProfile(long accountId) {
        PlayerProfile profile = requireProfile(accountId);
        PlayerWinLoss winLoss = loadOptional(() -> client.fetchPlayerWinLoss(accountId));
        List<PlayerHeroStats> stats = loadOptional(() -> client.fetchPlayerHeroStats(accountId));
        return new PlayerProfileView(profile, winLoss, selectFavoriteHeroes(stats));
    }

    private List<FavoriteHero> selectFavoriteHeroes(List<PlayerHeroStats> stats) {
        if (stats == null) {
            return null;
        }
        int mostGames = stats.stream().mapToInt(PlayerHeroStats::games).max().orElse(0);
        if (mostGames <= 0) {
            return List.of();
        }
        Map<Integer, HeroInfo> metadata = loadOptional(heroService::getAllHeroes);
        Map<Integer, HeroInfo> heroes = metadata != null ? metadata : Map.of();
        return stats.stream()
                .filter(hero -> hero.games() == mostGames)
                .sorted(Comparator.comparingInt(PlayerHeroStats::heroId))
                .map(hero -> new FavoriteHero(
                        heroes.getOrDefault(hero.heroId(), HeroInfo.unknown(hero.heroId())), hero.games()))
                .toList();
    }

    private static <T> T loadOptional(Supplier<T> fetch) {
        try {
            return fetch.get();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return null;
        }
    }
}
