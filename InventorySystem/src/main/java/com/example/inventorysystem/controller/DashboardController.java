package com.example.inventorysystem.controller;

import com.example.inventorysystem.response.Result;
import com.example.inventorysystem.service.DashboardService;
import com.example.inventorysystem.vo.DashboardVo;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public Result<DashboardVo> getDashboard() {
        return Result.success(dashboardService.getDashboardData());
    }
}
