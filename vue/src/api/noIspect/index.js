import request from "../../utils/request";

// 根据身份证查询应检数据
export function getNoInspectFormDataByIdNumber(data) {
    return request({
        url: "/getNoInspectFormDataByIdNumber",
        method: "post",
        data: data,
    });
}
// 查询应检未检数据
export function getNoInspectTableData(data) {
    return request({
        url: "/getNoInspectTableData",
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