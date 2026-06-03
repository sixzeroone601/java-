package com.example.carmanager.mappers;

import com.example.carmanager.pojo.dto.VehicleListQuery;
import com.example.carmanager.pojo.entity.Car;
import com.example.carmanager.pojo.vo.VehicleVos;

import java.util.List;


public interface CarMapper {

    void addVehicle(Car car);

    List<VehicleVos> findAllCar(Long userId, VehicleListQuery vehicleListQuery);
}
