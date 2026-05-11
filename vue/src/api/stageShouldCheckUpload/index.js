import request from "../../utils/request";


// 得到上传的数据
export function getNoInspectHistoryData(data) {
    return request({
        url: "/getNoInspectHistoryData",
        method: "post",
        data: data,
    });
}
// 进行比对
export function createNoInspectHistory(data) {
    return request({
        url: "/createNoInspectHistory",
        method: "post",
        data: data,
    });
}
// 删除
export function deleteStageShouldCheckTable(data) {
    return request({
        url: "/deleteStateShouldCheckById",
        method: "post",
        data: data,
    });
}
// 编辑一条数据
export function updateStateShouldCheckById(data) {
    return request({
        url: "/updateStateShouldCheckById",
        method: "post",
        data: data,
    });
}


