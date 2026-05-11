package com.qust.mapper;

import com.qust.pojo.RealCheck;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author ykxco
* @description 针对表【real_check】的数据库操作Mapper
* @createDate 2022-05-04 22:10:02
* @Entity com.qust.pojo.RealCheck
*/
public interface RealCheckMapper extends BaseMapper<RealCheck> {
	
	void removeRepeat(String date);
	
}




