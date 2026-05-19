package com.campus.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.system.common.exception.BusinessException;
import com.campus.system.entity.PointRecord;
import com.campus.system.entity.Points;
import com.campus.system.mapper.PointRecordMapper;
import com.campus.system.mapper.PointsMapper;
import com.campus.system.service.PointsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service
public class PointsServiceImpl extends ServiceImpl<PointsMapper, Points> implements PointsService {

    @Resource
    private PointRecordMapper pointRecordMapper;

    @Override
    public Points getByUserId(Long userId) {
        return getOrCreate(userId);
    }

    private Points getOrCreate(Long userId) {
        Points p = getOne(new LambdaQueryWrapper<Points>().eq(Points::getUserId, userId));
        if (p == null) {
            p = new Points();
            p.setUserId(userId);
            p.setBalance(0);
            p.setTotalEarned(0);
            save(p);
        }
        return p;
    }

    @Override
    @Transactional
    public void addPoints(Long userId, int points, int type, String description) {
        Points p = getOrCreate(userId);
        p.setBalance(p.getBalance() + points);
        p.setTotalEarned(p.getTotalEarned() + points);
        updateById(p);

        PointRecord record = new PointRecord();
        record.setUserId(userId);
        record.setType(type);
        record.setPoints(points);
        record.setDescription(description);
        pointRecordMapper.insert(record);
    }

    @Override
    @Transactional
    public int deductPoints(Long userId, int points, Long orderId) {
        Points p = getByUserId(userId);
        if (p == null) {
            throw new BusinessException("积分账户不存在");
        }
        if (p.getBalance() < points) {
            throw new BusinessException("积分不足");
        }
        p.setBalance(p.getBalance() - points);
        updateById(p);

        PointRecord record = new PointRecord();
        record.setUserId(userId);
        record.setType(4);
        record.setPoints(-points);
        record.setDescription("积分抵扣，订单#" + orderId);
        pointRecordMapper.insert(record);

        // 100积分 = 1元，向下取整
        return points / 100;
    }

    @Override
    public List<PointRecord> getRecords(Long userId) {
        return pointRecordMapper.selectList(
                new LambdaQueryWrapper<PointRecord>()
                        .eq(PointRecord::getUserId, userId)
                        .orderByDesc(PointRecord::getCreateTime)
        );
    }
}
