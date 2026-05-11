package com.qust.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * 
 * @TableName out_check
 */
@TableName(value ="out_check")
@Data
public class OutCheck implements Serializable {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Object id;

    /**
     * 名字
     */
    private String name;

    /**
     * 身份证号
     */
    private String idNumber;

    /**
     * 实检时间
     */
    private Date atime;

    /**
     * 修改时间
     */
    private Date mtime;

    /**
     * 电话
     */
    private String phone;

    /**
     * 崂山；四方
     */
    private String campus;

    /**
     * 最新完善人员
     */
    private String muser;
    
    /**
     * 未检原因
     */
    private String reason;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    
    @JsonFormat(pattern="yyyy-MM-dd", timezone = "GMT+8")
    public Date getAtime(){
        return atime;
    }
    
    public void setAtime(Date atime){
        this.atime = atime;
    }
    
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    public Date getMtime(){
        return mtime;
    }
    
    public void setMtime(Date mtime){
        this.mtime = mtime;
    }
}