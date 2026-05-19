package com.campus.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.system.entity.PointRecord;
import com.campus.system.entity.Points;

import java.util.List;

public interface PointsService extends IService<Points> {

    Points getByUserId(Long userId);

    /** 添加积分（购物奖励等） */
    void addPoints(Long userId, int points, int type, String description);

    /** 积分抵扣，返回实际抵扣金额（100积分=1元） */
    int deductPoints(Long userId, int points, Long orderId);

    List<PointRecord> getRecords(Long userId);
}
