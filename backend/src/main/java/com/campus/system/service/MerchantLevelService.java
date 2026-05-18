package com.campus.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.system.entity.MerchantLevel;

import java.util.List;

public interface MerchantLevelService extends IService<MerchantLevel> {

    List<MerchantLevel> listAll();

    void addLevel(MerchantLevel level);

    void updateLevel(MerchantLevel level);

    void deleteLevel(Long id);
}
