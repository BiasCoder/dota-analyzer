package com.dimas.dotaanalyzer.controller;

import com.dimas.dotaanalyzer.model.ApiHealthStatus;
import com.dimas.dotaanalyzer.model.DashboardViewModel;
import com.dimas.dotaanalyzer.model.PlayerProfileView;
import com.dimas.dotaanalyzer.service.OpenDotaClient;
import com.dimas.dotaanalyzer.service.PlayerAnalyzerService;
import com.dimas.dotaanalyzer.service.PlayerProfileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class DashboardController {

    private static final Logger log = LoggerFactory.getLogger(DashboardController.class);
    private static final long MAX_DOTA_ACCOUNT_ID = 0xFFFF_FFFFL;
    private static final long STEAM_ID64_BASE = 76_561_197_960_265_728L;

    private final PlayerAnalyzerService playerAnalyzerService;
    private final OpenDotaClient openDotaClient;

    private final PlayerProfileService playerProfileService;

    public DashboardController(PlayerAnalyzerService playerAnalyzerService, OpenDotaClient openDotaClient,
                               PlayerProfileService playerProfileService) {
        this.playerAnalyzerService = playerAnalyzerService;
        this.openDotaClient = openDotaClient;
        this.playerProfileService = playerProfileService;
    }

    @GetMapping("/")
    public String home(
            @RequestParam(name = "accountId", required = false) String accountId,
            Model model) {
        if (accountId == null || accountId.isBlank()) {
            return "dashboard";
        }

        String trimmed = accountId.strip();
        try {
            return "redirect:/player/" + parseDotaAccountId(trimmed);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("searchAccountId", trimmed);
            model.addAttribute("errorMessage",
                    "Masukkan Dota ID atau SteamID64 yang valid, misalnya 86745912 atau 76561198047011640.");
            return "dashboard";
        }
    }

    private static long parseDotaAccountId(String input) {
        if (!input.matches("\\d+")) {
            throw new IllegalArgumentException("Expected decimal digits");
        }
        long id = Long.parseLong(input);
        if (id > STEAM_ID64_BASE && id <= STEAM_ID64_BASE + MAX_DOTA_ACCOUNT_ID) {
            return id - STEAM_ID64_BASE;
        }
        if (id > 0 && id <= MAX_DOTA_ACCOUNT_ID) {
            return id;
        }
        throw new IllegalArgumentException("Account ID out of range");
    }

    @GetMapping("/player/{accountId}")
    public String playerProfile(@PathVariable long accountId, Model model) {
        return renderPlayer(accountId, model, false);
    }

    @GetMapping("/player/{accountId}/party")
    public String playerDashboard(@PathVariable long accountId, Model model) {
        return renderPlayer(accountId, model, true);
    }

    private String renderPlayer(long accountId, Model model, boolean partyTab) {
        model.addAttribute("searchAccountId", String.valueOf(accountId));
        if (accountId <= 0 || accountId > MAX_DOTA_ACCOUNT_ID) {
            model.addAttribute("errorMessage", "Steam32 Account ID tidak valid.");
            return "dashboard";
        }
        try {
            if (partyTab) {
                DashboardViewModel dashboard = playerAnalyzerService.analyzePlayer(accountId);
                model.addAttribute("dashboard", dashboard);
                model.addAttribute("player", dashboard.profile());
            } else {
                PlayerProfileView profile = playerProfileService.loadProfile(accountId);
                model.addAttribute("profileStats", profile);
                model.addAttribute("player", profile.profile());
            }
            model.addAttribute("playerId", accountId);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            log.warn("Unable to render dashboard for accountId={}: {}", accountId, ex.getMessage());
            model.addAttribute("errorMessage", ex.getMessage());
        }
        return "dashboard";
    }

    @GetMapping(value = "/api/health/opendota", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<ApiHealthStatus> checkOpenDotaConnection(
            @RequestParam(name = "accountId", required = false) Long accountId,
            @RequestParam(name = "endpoint", required = false) String endpoint) {
        ApiHealthStatus health = openDotaClient.checkApiConnection(accountId, endpoint);
        HttpStatus httpStatus = health.isUp() ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(httpStatus).body(health);
    }
}
