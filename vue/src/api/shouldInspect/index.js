import request from "../../utils/request";

// 根据身份证查询应检数据
export function getShouldInspectFormDataByIdnumber(data) {
    return request({
        url: "/getShouldInspectFormDataByIdnumber",
        method: "post",
        data: data,
    });
}
// 查询应检数据
export function getShouldInspectTableData(data) {
    return request({
        url: "/getShouldInspectTableData",
        method: "post",
        data: data,
    });
}
// 根据身份证删除数据
export function deleteShouldInspectByIdnumber(data) {
    return request({
        url: "/deleteSaveNoInspect",
        method: "post",
        data: data,
    });
}
// 应检未检编辑原因提交
export function editSaveNoInspect(data) {
    return request({
        url: "/editSaveNoInspect",
        method: "post",
        data: data,
    });
}
// 核查信息
export function informationVerification(data){
    return request({
        url: "/createNoInspectToday",
        method: "get",
        data: data,
    });
}
// 删除今日上传所有的应检数据
export function deleteErrorInspect(data){
    return request({
        url: "/deleteErrorInspect",
        method: "get",
        data: data,
    });
}


