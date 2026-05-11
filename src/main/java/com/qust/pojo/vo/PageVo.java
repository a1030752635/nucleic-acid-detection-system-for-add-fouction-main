package com.qust.pojo.vo;

import lombok.Data;

/**
 * @author dpter
 * @createDate 2022/5/8
 * @description
 */
@Data
public class PageVo {
    /**
     * 当前页
     */
    int currentPage;
    /**
     * 每页条数
     */
    int pageSize;
}
