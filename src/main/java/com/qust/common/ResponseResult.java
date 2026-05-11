package com.qust.common;

import java.util.List;

public class ResponseResult<T>{
 
	/**
	 * 状态码
	 */
	private Integer code;
 
	/**
	 * 提示信息，如果有错误时，前端可以获取该字段进行提示
	 */
	private String msg;
 
	/**
	 * 查询到的结果数据，
	 */
	private T data;
    
    public ResponseResult(){
    
    }
    
	public ResponseResult(Integer code, String msg){
		this.code = code;
		this.msg = msg;
	}
    
    public ResponseResult(Integer code, String msg, T data){
        this.code = code;
        this.msg = msg;
        this.data = data;
    }
	
	public ResponseResult(BizCodeEnum biz){
		this.code = biz.getCode();
		this.msg = biz.getMsg();
	}
	
    public ResponseResult(BizCodeEnum biz, T data){
        this.code = biz.getCode();
        this.msg = biz.getMsg();
        this.data = data;
    }

	public ResponseResult(BizCodeEnum biz, List<T> data){
		this.code = biz.getCode();
		this.msg = biz.getMsg();
		this.data = (T) data;
	}
    
	public Integer getCode(){
		return code;
	}
	
	public void setCode(Integer code){
		this.code = code;
	}
	
	public String getMsg(){
		return msg;
	}
	
	public void setMsg(String msg){
		this.msg = msg;
	}
	
	public T getData(){
		return data;
	}
	
	public void setData(T data){
		this.data = data;
	}
}