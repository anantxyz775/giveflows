package com.giveflow.controller;

import com.giveflow.dto.response.ApiResponse;
import com.giveflow.dto.response.DonorLeaderboardResponse;
import com.giveflow.service.DonationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
@RequiredArgsConstructor
public class LeaderboardController {

    private final DonationService donationService;

    @GetMapping("/donors")
    public ResponseEntity<ApiResponse<List<DonorLeaderboardResponse>>> getDonorLeaderboard() {
        return ResponseEntity.ok(ApiResponse.ok(donationService.getDonorLeaderboard()));
    }
}
