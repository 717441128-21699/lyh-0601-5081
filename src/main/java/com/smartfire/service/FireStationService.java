package com.smartfire.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartfire.entity.FireStation;
import com.smartfire.mapper.FireStationMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
public class FireStationService {

    @Resource
    private FireStationMapper fireStationMapper;

    public FireStation findNearestAvailableStation(Double longitude, Double latitude, Integer warningLevel) {
        List<FireStation> stations = fireStationMapper.selectList(
                new LambdaQueryWrapper<FireStation>().eq(FireStation::getDeleted, 0)
        );

        String preferredType = warningLevel >= 3 ? "standard" : null;

        return stations.stream()
                .filter(s -> s.getCurrentLoad() < s.getMaxCapacity())
                .sorted((a, b) -> {
                    if (preferredType != null) {
                        int aMatch = preferredType.equals(a.getStationType()) ? 0 : 1;
                        int bMatch = preferredType.equals(b.getStationType()) ? 0 : 1;
                        if (aMatch != bMatch) return aMatch - bMatch;
                    }
                    double distA = calculateDistance(longitude, latitude, a.getLongitude(), a.getLatitude());
                    double distB = calculateDistance(longitude, latitude, b.getLongitude(), b.getLatitude());
                    return Double.compare(distA, distB);
                })
                .min(Comparator.comparingDouble(s -> {
                    double loadRatio = (double) s.getCurrentLoad() / s.getMaxCapacity();
                    double distance = calculateDistance(longitude, latitude, s.getLongitude(), s.getLatitude());
                    return loadRatio * 0.4 + distance * 0.6;
                }))
                .orElse(null);
    }

    private double calculateDistance(double lon1, double lat1, double lon2, double lat2) {
        double earthRadius = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadius * c;
    }

    public void incrementLoad(Long stationId) {
        FireStation station = fireStationMapper.selectById(stationId);
        if (station != null) {
            station.setCurrentLoad(station.getCurrentLoad() + 1);
            fireStationMapper.updateById(station);
        }
    }

    public void decrementLoad(Long stationId) {
        FireStation station = fireStationMapper.selectById(stationId);
        if (station != null && station.getCurrentLoad() > 0) {
            station.setCurrentLoad(station.getCurrentLoad() - 1);
            fireStationMapper.updateById(station);
        }
    }
}
