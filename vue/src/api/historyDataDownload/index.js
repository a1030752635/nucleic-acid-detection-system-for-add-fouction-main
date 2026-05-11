import request from "../../utils/request";

// 获取最近一周核酸检测折线图信息
export function getWeekStatistics(data) {
    return request({
        url: "/getWeekStatistics",
        method: "get",
        data: data,
    });
}
