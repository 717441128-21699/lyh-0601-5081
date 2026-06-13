package com.smartfire.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartfire.common.Result;
import com.smartfire.entity.Building;
import com.smartfire.mapper.BuildingMapper;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/building")
public class BuildingController {

    @Resource
    private BuildingMapper buildingMapper;

    @GetMapping("/list")
    public Result<List<Building>> listBuildings(
            @RequestParam(required = false) String area,
            @RequestParam(required = false) Boolean isKeyUnit) {
        LambdaQueryWrapper<Building> wrapper = new LambdaQueryWrapper<Building>()
                .eq(Building::getDeleted, 0)
                .eq(area != null, Building::getArea, area)
                .eq(isKeyUnit != null, Building::getIsKeyUnit, isKeyUnit);
        return Result.ok(buildingMapper.selectList(wrapper));
    }

    @GetMapping("/{id}")
    public Result<Building> getBuilding(@PathVariable Long id) {
        return Result.ok(buildingMapper.selectById(id));
    }

    @PostMapping
    public Result<String> addBuilding(@RequestBody Building building) {
        buildingMapper.insert(building);
        return Result.ok("Building added");
    }

    @PutMapping
    public Result<String> updateBuilding(@RequestBody Building building) {
        buildingMapper.updateById(building);
        return Result.ok("Building updated");
    }
}
