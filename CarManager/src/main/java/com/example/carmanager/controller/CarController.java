package com.example.carmanager.controller;

import com.example.carmanager.mappers.CarMapper;
import com.example.carmanager.pojo.dto.VehicleAddParam;
import com.example.carmanager.pojo.dto.VehicleListQuery;
import com.example.carmanager.pojo.entity.Car;
import com.example.carmanager.pojo.vo.UserVo;
import com.example.carmanager.pojo.vo.VehicleVos;
import com.example.carmanager.response.JsonResult;
import com.example.carmanager.response.StatusCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.w3c.dom.stylesheets.LinkStyle;

import java.util.Date;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/v1/vehicle")
@Tag(name = "车辆模块")
public class CarController {
    @Autowired
    private CarMapper carMapper;

    @Operation(summary = "添加车辆")
    @PostMapping("/add")
    public JsonResult addVehicle(HttpSession session, @RequestBody VehicleAddParam vehicleAddParam) {
//        log.info("vehicleAddParam：{}", vehicleAddParam);
        //校验用户登录状态
        UserVo userVo = (UserVo) session.getAttribute("userInfo");
        if (userVo == null) {
            return new JsonResult(StatusCode.NOT_LOGIN);
        }
        Car car = new Car();
        BeanUtils.copyProperties(vehicleAddParam, car);
        //获取登录的用户id，以及生成创建和更新时间
//        log.info("userId：{}", userVo.getId());
        car.setUserId(userVo.getId());
        car.setCreateTime(new Date());
        car.setUpdateTime(new Date());
        //创建数据
        carMapper.addVehicle(car);
        return JsonResult.ok();
    }

    @Operation(summary = "获取车辆列表")
    @GetMapping("/list")
    public JsonResult getVehicleList(HttpSession session, @ModelAttribute VehicleListQuery vehicleListQuery) {
        log.info("vehicleListQuery：{}", vehicleListQuery);
        //校验用户登录状态
        UserVo userVo = (UserVo) session.getAttribute("userInfo");
        if (userVo == null) {
            return new JsonResult(StatusCode.NOT_LOGIN);
        }
        //获取登录的用户id
         Long userId = userVo.getId();
        //从数据库查出所有车辆信息
        List<VehicleVos> vehicleVos = carMapper.findAllCar(userId,vehicleListQuery);
        return JsonResult.ok(vehicleVos);
    }
}
