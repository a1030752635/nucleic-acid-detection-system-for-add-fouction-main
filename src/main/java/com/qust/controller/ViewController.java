package com.qust.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * @program: SpringBoot-Easyexcel
 * @ClassName: ViewController
 * @description: 视图控制
 * @description: TODO
 * @author: coolSeason
 * @create: 2022-05-05 06:19
 * @Version: 1.0
 **/

@Controller
public class ViewController {

    //返回主页
    @RequestMapping("/user/toIndex")
    public String toIndex() {
        return "/index";
    }

    //跳转到手机页面
    @RequestMapping("/user/toPhonePage")
    public String toPhonePage() {
        return "/phone";
    }

    //跳转到用户与手机页面
    @RequestMapping("/user/toUpPage")
    public String toUpPage() {
        return "/userphone";
    }

    //跳转到用户表上传页面，上传页面可上传本机excel，将表格里面的数据存储到数据库
    @RequestMapping("/user/toUploadPage")
    public String toUploadPage() {
        return "/userupload";
    }

    //跳转到手机表上传页面
    @RequestMapping("/phone/toUploadPage")
    public String toUploadPagePhone() {
        return "/phoneupload";
    }

    //跳转到用户与手机表上传页面
    @RequestMapping("/up/toUploadPage")
    public String toUploadPageUp() {
        return "/upupload";
    }

}
