package com.example.crm.controller;

import com.example.crm.dto.FollowUpsDto;
import com.example.crm.response.Result;
import com.example.crm.service.FollowUpsService;
import com.example.crm.vo.FollowUpsVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/follow-ups")
@RequiredArgsConstructor
public class FollowUpsController {

    private final FollowUpsService followUpsService;

    @GetMapping
    public Result<List<FollowUpsVo>> list(@RequestParam(required = false) Integer customerId,
                                           @RequestParam(required = false) Integer salesId) {
        List<FollowUpsVo> data;
        if (customerId != null) {
            data = followUpsService.findByCustomerId(customerId);
        } else if (salesId != null) {
            data = followUpsService.findBySalesId(salesId);
        } else {
            data = followUpsService.findAll();
        }
        return Result.success(data);
    }

    @GetMapping("/{id}")
    public Result<FollowUpsVo> get(@PathVariable Integer id) {
        return Result.success(followUpsService.findById(id));
    }

    @PostMapping
    public Result<FollowUpsVo> create(@Valid @RequestBody FollowUpsDto dto) {
        return Result.success("创建成功", followUpsService.create(dto));
    }

    @PutMapping("/{id}")
    public Result<FollowUpsVo> update(@PathVariable Integer id, @Valid @RequestBody FollowUpsDto dto) {
        return Result.success("更新成功", followUpsService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        followUpsService.delete(id);
        return Result.success("删除成功", null);
    }
}
