package com.dimas.dotaanalyzer.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PlayerHeroStats(@JsonProperty("hero_id") int heroId, int games) {}
