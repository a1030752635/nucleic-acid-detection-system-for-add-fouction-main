package com.qust.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qust.common.BizCodeEnum;
import com.qust.common.ResponseResult;
import com.qust.common.RoleDetect;
import com.qust.listener.RealCheckListener;
import com.qust.pojo.RealCheck;
import com.qust.pojo.ShouldCheck;
import com.qust.pojo.vo.PageVo;
import com.qust.service.RealCheckService;
import com.qust.service.ShouldCheckService;
import com.qust.util.Custemhandler;
import com.qust.util.DateUtils;
import com.qust.util.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.Map;

/**
 * @program: SpringBoot-Easyexcel
 * @ClassName: RealCheckController
 * @description: 实检表的表示层
 * @description: TODO
 * @author: coolSeason
 * @create: 2022-05-04 22:21
 * @Version: 1.0
 **/
@Slf4j
@RestController
public class RealCheckController{
	
	@Resource
	RealCheckService realCheckService;
	
	@Resource
	ShouldCheckService shouldCheckService;
	
	/**
	 * 上传当日实检数据
	 * 只有超级管理员可以上传
	 */
	@PostMapping("/uploadRealCheckToday")
	public ResponseResult<Void> upload(MultipartFile file){
		// 只有超级管理员可以上传
		if(!"Bearer 超级管理员".equals(ThreadLocalUtil.get("department"))){
			return new ResponseResult<>(BizCodeEnum.PRIVILEGE_ERROR);
		}
		
		try{
			EasyExcel.read(file.getInputStream(), RealCheck.class, new RealCheckListener(realCheckService)).sheet().doRead();
		}catch(IOException e){
			log.error("实检数据上传异常:", e);
			return new ResponseResult<>(BizCodeEnum.FAILE.getCode(), "文件上传失败");
		}
		return new ResponseResult<>(BizCodeEnum.SUCCEED);
	}
	
	/**
	 * 管理员进行实检数据导出（现阶段不要用，后期再说）
	 */
	@GetMapping("/exportRealCheckToday")
	public void export2Web(HttpServletResponse response){
		try{
			if("超级管理员".equals(ThreadLocalUtil.get("department"))){
				String excelName = URLEncoder.encode(DateUtils.getCurrentDate() + "实检表", "UTF-8");
				response.setCharacterEncoding("utf-8");
				response.setContentType("application/vnd.ms-excel");
				response.setHeader("Content-Disposition", "attachment;filename=" + excelName + ExcelTypeEnum.XLSX.getValue());
				response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
				ExcelWriter excelWriter = EasyExcel.write(response.getOutputStream()).registerWriteHandler(new Custemhandler()).build();
				WriteSheet writeSheet = EasyExcel.writerSheet(0, "实检信息").head(RealCheck.class).build();
				excelWriter.write(realCheckService.list(), writeSheet);
				excelWriter.finish();
			}
		}catch(Exception e){
			log.error("报表导出异常:", e);
		}
	}
	
	/**
	 * 分页获取当日实检数据
	 * 超级管理员可以查看最后一次上传的检数据
	 * 各部门上传了昨日的应检对比后可查看实检
	 */
	@PostMapping("/getInspectedTableDataToday")
	public Object getInspectedTableDataToday(@RequestBody PageVo query){
		int currentPage = query.getCurrentPage();
		int pageSize = query.getPageSize();
		String department = ThreadLocalUtil.get("department");
		if(RoleDetect.ADMINISTRATOR.equals(department)){
			QueryWrapper<RealCheck> queryWrapper = new QueryWrapper<>();
			queryWrapper.inSql("atime", "(SELECT MAX(atime) FROM real_check)");
			return realCheckService.page(new Page<>(currentPage, pageSize), queryWrapper);
		}else{
			QueryWrapper<ShouldCheck> queryWrapper = RoleDetect.roleDetect(new QueryWrapper<ShouldCheck>(), department, "today", DateUtils.getPastDateStr(1), null);
			queryWrapper.eq("status", "已检");
			return shouldCheckService.page(new Page<>(currentPage, pageSize), queryWrapper);
		}
	}
	
}
