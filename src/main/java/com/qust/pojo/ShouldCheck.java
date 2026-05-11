package com.qust.pojo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * @TableName should_check
 */
@TableName(value = "should_check")
@Data
public class ShouldCheck implements Serializable{
	/**
	 *
	 */
	@TableId(type = IdType.AUTO)
	@ExcelIgnore
	private Object id;
	
	/**
	 * 部门
	 */
	@ExcelProperty(value = "学院")
	private String department;
	
	/**
	 * 名字
	 */
	@ExcelProperty(value = "姓名")
	private String name;
	
	/**
	 * 班级
	 */
	@ExcelProperty(value = "班级")
	private String grade;
	
	/**
	 * 学号
	 */
	@ExcelProperty(value = "学号")
	private String studentId;
	
	/**
	 * 身份证号
	 */
	@ExcelProperty(value = "身份证号")
	private String idNumber;
	
	/**
	 * 手机号
	 */
	@ExcelProperty(value = "联系电话")
	private String phone;
	
	/**
	 * 崂山；四方
	 */
	@ExcelProperty(value = "校区")
	private String campus;
	
	/**
	 * 身份
	 */
	@ExcelProperty(value = "人员类别")
	private String identity;
	
	/**
	 * 应检时间
	 */
	@ExcelProperty(value = "应检时间")
	private Date atime;
	
	/**
	 * 备注
	 */
	@ExcelProperty(value = "备注")
	private String note;
	
	/**
	 * 状态：[未检 | 已检]
	 */
	@ExcelProperty(value = "核酸状态")
	private String status;
	
	/**
	 * 应检未检原因
	 */
	@ExcelProperty(value = "未检原因")
	private String reason;
	
	/**
	 * 是否应从当日应检库中删除
	 */
	@ExcelIgnore
	@ExcelProperty(value = "是否应从当日应检库中删除")
	private String deleteFlag;
	
	/**
	 * 是否在校外检测
	 */
	@ExcelProperty(value = "是否在校外检测")
	private String isSchool;
	
	/**
	 * 是否次日补检
	 */
	@ExcelProperty(value = "是否次日补检")
	private String isTomorrow;
	
	/**
	 * 跟踪检测情况
	 */
	@ExcelIgnore
	@ExcelProperty(value = "跟踪检测情况")
	private String track;
	
	/**
	 * 修改时间
	 */
	@ExcelProperty(value = "完善时间")
	private Date mtime;
	
	/**
	 * 最新完善人员
	 */
	@ExcelProperty(value = "最新完善人员")
	private String muser;
	
	@TableField(exist = false)
	@ExcelIgnore
	private static final long serialVersionUID = 1L;
	
	@JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
	public Date getAtime(){
		return atime;
	}
	
	public void setAtime(Date atime){
		this.atime = atime;
	}
	
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	public Date getMtime(){
		return mtime;
	}
	
	public void setMtime(Date mtime){
		this.mtime = mtime;
	}
}