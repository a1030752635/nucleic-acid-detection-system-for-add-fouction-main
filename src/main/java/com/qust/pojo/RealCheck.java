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
 * @TableName real_check
 */
@TableName(value = "real_check")
@Data
public class RealCheck implements Serializable{
	/**
	 *
	 */
	@TableId(type = IdType.AUTO)
	@ExcelIgnore
	private Object id;
	
	/**
	 * 姓名
	 */
	@ExcelProperty(value = "姓名")
	private String name;
	
	/**
	 * 身份证号
	 */
	@ExcelProperty(value = "证件号码")
	private String idNumber;
	
	/**
	 * 电话
	 */
	@ExcelProperty(value = "手机号")
	private String phone;
	
	/**
	 * 崂山；四方
	 */
	@ExcelProperty(value = "所在校区")
	private String campus;
	
	/**
	 * 实检时间
	 */
	@ExcelProperty(value = "实检时间")
	private Date atime;
	
	/**
	 * 修改时间
	 */
	@ExcelIgnore
	@ExcelProperty(value = "完善时间")
	private Date mtime;
	
	/**
	 * 最新完善人员
	 */
	@ExcelIgnore
	@ExcelProperty(value = "最新完善人员")
	private String muser;

	
	@TableField(exist = false)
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