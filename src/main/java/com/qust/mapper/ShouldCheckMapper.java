package com.qust.mapper;

import com.qust.pojo.ShouldCheck;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author ykxco
* @description 针对表【should_check】的数据库操作Mapper
* @createDate 2022-05-04 22:10:06
* @Entity com.qust.pojo.ShouldCheck
*/
public interface ShouldCheckMapper extends BaseMapper<ShouldCheck> {
	
	void insertMendCheck(String identity, String department);
	
	void removeRepeat(String date);
	
}




