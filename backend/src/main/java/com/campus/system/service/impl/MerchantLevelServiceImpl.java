package com.campus.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.system.common.exception.BusinessException;
import com.campus.system.entity.MerchantLevel;
import com.campus.system.mapper.MerchantLevelMapper;
import com.campus.system.service.MerchantLevelService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MerchantLevelServiceImpl extends ServiceImpl<MerchantLevelMapper, MerchantLevel> implements MerchantLevelService {

    @Override
    public List<MerchantLevel> listAll() {
        return list();
    }

    @Override
    public void addLevel(MerchantLevel level) {
        save(level);
    }

    @Override
    public void updateLevel(MerchantLevel level) {
        if (getById(level.getId()) == null) {
            throw new BusinessException("等级不存在");
        }
        updateById(level);
    }

    @Override
    public void deleteLevel(Long id) {
        if (getById(id) == null) {
            throw new BusinessException("等级不存在");
        }
        removeById(id);
    }
}
