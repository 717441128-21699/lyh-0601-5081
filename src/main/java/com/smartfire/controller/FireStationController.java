package com.smartfire.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartfire.common.Result;
import com.smartfire.entity.FireStation;
import com.smartfire.mapper.FireStationMapper;
import com.smartfire.service.FireStationService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/fire-station")
public class FireStationController {

    @Resource
    private FireStationMapper fireStationMapper;

    @Resource
    private FireStationService fireStationService;

    @GetMapping("/list")
    public Result<List<FireStation>> listStations(
            @RequestParam(required = false) String stationType,
            @RequestParam(required = false) String area) {
        LambdaQueryWrapper<FireStation> wrapper = new LambdaQueryWrapper<FireStation>()
                .eq(FireStation::getDeleted, 0)
                .eq(stationType != null, FireStation::getStationType, stationType)
                .eq(area != null, FireStation::getArea, area);
        return Result.ok(fireStationMapper.selectList(wrapper));
    }

    @GetMapping("/{id}")
    public Result<FireStation> getStation(@PathVariable Long id) {
        return Result.ok(fireStationMapper.selectById(id));
    }

    @GetMapping("/nearest")
    public Result<FireStation> findNearestStation(
            @RequestParam Double longitude,
            @RequestParam Double latitude,
            @RequestParam(defaultValue = "1") Integer warningLevel) {
        return Result.ok(fireStationService.findNearestAvailableStation(longitude, latitude, warningLevel));
    }

    @PostMapping
    public Result<String> addStation(@RequestBody FireStation station) {
        fireStationMapper.insert(station);
        return Result.ok("Fire station added");
    }

    @PutMapping
    public Result<String> updateStation(@RequestBody FireStation station) {
        fireStationMapper.updateById(station);
        return Result.ok("Fire station updated");
    }
}
