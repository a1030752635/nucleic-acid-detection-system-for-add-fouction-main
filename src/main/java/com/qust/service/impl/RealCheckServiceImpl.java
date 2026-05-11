package com.qust.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qust.mapper.ShouldCheckMapper;
import com.qust.pojo.RealCheck;
import com.qust.service.RealCheckService;
import com.qust.mapper.RealCheckMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;

/**
* @author ykxco
* @description 针对表【real_check】的数据库操作Service实现
* @createDate 2022-05-04 22:10:02
*/
@Service
public class RealCheckServiceImpl extends ServiceImpl<RealCheckMapper, RealCheck>
    implements RealCheckService{
	
	@Resource
	private RealCheckMapper realCheckMapper;
	
	/**
	 * 对某天的应检数据进行去重
	 * @param date
	 */
	@Override
	public void removeRepeat(@NotNull String date){
		realCheckMapper.removeRepeat(date);
	}

}




