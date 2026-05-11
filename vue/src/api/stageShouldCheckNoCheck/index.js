import request from "../../utils/request";


// 分页获取数据
export function getNoInspectHistoryData(data) {
    return request({
        url: "/getNoInspectHistoryData",
        method: "post",
        data: data,
    });
}
// 根据身份证查询阶段应检未检信息
export function getNoInspectHistoryByIdNumber(data) {
    return request({
        url: "/getNoInspectHistoryByIdNumber",
        method: "post",
        data: data,
    });
}

// 更新指定角色数据
export function updateStateShouldNoCheckById(data) {
    return request({
        url: "/updateStateShouldNoCheckById",
        method: "post",
        data: data,
    });
}