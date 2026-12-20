package com.example.gamedetails.dto;

import com.example.gamedetails.entity.GameDetails;

public record GameComparison(Long appid, String gameName, GameDetails details) {
}
