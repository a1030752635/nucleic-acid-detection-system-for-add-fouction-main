package com.qust.service;

import com.qust.pojo.ShouldCheck;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author ykxco
* @description 针对表【should_check】的数据库操作Service
* @createDate 2022-05-04 22:10:06
*/
public interface ShouldCheckService extends IService<ShouldCheck> {
	
	void insertMendCheck(String department);
	
	void removeRepeat(String date);
}
