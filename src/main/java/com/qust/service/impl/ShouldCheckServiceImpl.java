package com.qust.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qust.common.RoleDetect;
import com.qust.mapper.ShouldCheckMapper;
import com.qust.pojo.ShouldCheck;
import com.qust.service.ShouldCheckService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;

/**
* @author ykxco
* @description 针对表【should_check】的数据库操作Service实现
* @createDate 2022-05-04 22:10:06
*/
@Service
public class ShouldCheckServiceImpl extends ServiceImpl<ShouldCheckMapper, ShouldCheck> implements ShouldCheckService{
	
	@Resource
	private ShouldCheckMapper shouldCheckMapper;
	
	/**
	 * 插入补检数据，有权限设置
	 * @param department
	 */
	@Override
	public void insertMendCheck(String department){
		// 前端上传的时候加了个头 (eg. Bearer 信息学院) 这里把他切掉
		department = department.split(" ")[1];
		
		String college = null;
		String identity = null;
		if(RoleDetect.ADMINISTRATOR.equals(department)){
		
		}else if(RoleDetect.POSTGRADUATE.equals(department)){
			identity = "研究生";
		}else if(RoleDetect.STAFF.equals(department)){
			identity = "教职工";
		}else if(RoleDetect.UNDERGRADUATE.equals(department)){
			identity = "本专科生";
		}else if(RoleDetect.HIGH_EXPOSURE.equals(department)){
			identity = "高暴露";
		}else{
			college = department;
		}
		
		shouldCheckMapper.insertMendCheck(identity, college);
	}
	
	/**
	 * 对某天的应检数据进行去重
	 * @param date
	 */
	@Override
	public void removeRepeat(@NotNull String date){
		shouldCheckMapper.removeRepeat(date);
	}
	
}




