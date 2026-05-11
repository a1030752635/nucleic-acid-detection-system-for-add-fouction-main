package com.qust.pojo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName batch_check
 */
@TableName(value = "batch_check")
@Data
public class BatchCheck implements Serializable{
	/**
	 *
	 */
	@TableId(type = IdType.AUTO)
	@ExcelIgnore
	private Object id;
	
	/**
	 * 部门
	 */
	@ExcelProperty(value = "单位", index = 0)
	private String department;
	
	/**
	 * 名字
	 */
	@ExcelProperty(value = "姓名", index = 1)
	private String name;
	
	/**
	 * 班级
	 */
	@ExcelProperty(value = "班级", index = 2)
	private String grade;
	
	/**
	 * 学号
	 */
	@ExcelProperty(value = "学号", index = 3)
	private String studentId;
	
	/**
	 * 身份证号
	 */
	@ExcelProperty(value = "身份证号", index = 4)
	private String idNumber;
	
	/**
	 * 手机号
	 */
	@ExcelProperty(value = "联系电话", index = 5)
	private String phone;
	
	/**
	 * 崂山；四方
	 */
	@ExcelProperty(value = "校区", index = 6)
	private String campus;
	
	/**
	 * 身份
	 */
	@ExcelProperty(value = "人员类别", index = 7)
	private String identity;
	
	/**
	 * 备注
	 */
	@ExcelProperty(value = "备注", index = 8)
	private String note;
	
	/**
	 * 校内核酸次数
	 */
	@ExcelProperty(value = "校内核酸次数")
	private Integer incount;
	
	/**
	 * 校外核酸检测次数
	 */
	@ExcelProperty(value = "校外核酸检测次数")
	private Integer outcount;
	
	/**
	 * 所有应检未检原因
	 */
	@ExcelProperty(value = "所有应检未检原因")
	private String reason;
	
	/**
	 * 总核酸检测次数
	 */
	@ExcelProperty(value = "总核酸检测次数")
	private Integer allcount;
	
	/**
	 * 完善时间
	 */
	@ExcelProperty(value = "完善时间")
	private Date mtime;
	
	/**
	 * 最新完善人员
	 */
	@ExcelProperty(value = "最新完善人员")
	private String muser;
	
	@TableField(exist = false)
	private static final long serialVersionUID = 1L;
	
	public Date getMtime(){
		return mtime;
	}
	
	public void setMtime(Date mtime){
		this.mtime = mtime;
	}
}