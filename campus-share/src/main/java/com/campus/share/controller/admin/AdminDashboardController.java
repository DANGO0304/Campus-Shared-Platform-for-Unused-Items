package com.campus.share.controller.admin;

import com.campus.share.dto.admin.response.DashboardStatsResponse;
import com.campus.share.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/dashboard")
@RequiredArgsConstructor
@Tag(name = "管理员仪表盘", description = "数据统计接口")
public class AdminDashboardController {
    private final DashboardService dashboardService;

    @GetMapping("/stats")
    @Operation(summary = "获取统计数据")
    public DashboardStatsResponse getStats() {
        return dashboardService.getStats();
    }
}