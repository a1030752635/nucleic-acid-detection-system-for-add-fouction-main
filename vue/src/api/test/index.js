import request from "../../utils/request";

// 获取表数据
export function getInfo(data) {
    return request({
        url: "/test/getInfo",
        method: "get",
        data: data,
    });
}