package com.qust.pojo.vo;

import com.alibaba.fastjson.JSONArray;
import lombok.Data;

import java.util.List;

/**
 * @author dpter
 * @createDate 2022/5/15
 * @description
 */
@Data
public class LineVo {

    List<String> labels;

    JSONArray datasets;

}
