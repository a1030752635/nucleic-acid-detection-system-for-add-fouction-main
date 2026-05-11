package com.qust.common;

/**
 * 设置回复模板
 */
public enum BizCodeEnum {

    SUCCEED(200, "成功"),
    
    REQUEST_ERROR(201, "用户名或账号错误"),
    
    PRIVILEGE_ERROR(202, "权限不足"),

    FAILE(500, "操作失败"),
    
    VAILD_EXCEPTION(10001,"参数格式校验失败"),
    
    EMPTY_DATA(10002,"查询数据为空"),

    ROLE_ERROR(10004, "您无权对比或查询当日的数据，请调整查询时间范围"),

    FILE_ERROR(10003,"核酸实检表或核酸应检表未上传，无法生成应检未检信息"),
    
    NO_SHOULD_CHECK_DATA(10005, "核酸应检表未上传，无法生成应检未检信息"),

    NO_REAL_CHECK_DATA(10006, "校医院实检表未上传，无法生成应检未检信息"),

    NO_WORK_TIME(10007, "未到操作时间，等稍后操作");


    private final Integer code;
    
    private final String msg;
    
    BizCodeEnum(Integer code,String msg){
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

}
