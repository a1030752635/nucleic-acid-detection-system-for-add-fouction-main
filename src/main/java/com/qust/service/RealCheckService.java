package com.qust.service;

import com.qust.pojo.RealCheck;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author ykxco
* @description 针对表【real_check】的数据库操作Service
* @createDate 2022-05-04 22:10:02
*/
public interface RealCheckService extends IService<RealCheck> {
	
	void removeRepeat(String date);

}
