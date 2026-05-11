import request from "../../utils/request";

// // 实检数据
// export function getInspectedTableDataToday(data) {
//     return request({
//         url: "/getInspectedTableDataToday",
//         method: "get",
//         data: data,
//     });
// }
// 判断是否可以上传
export function getIsAllowUpload(data) {
    return request({
        // 后端好了改为这个请求 /getSearchFormDataToday
        url: "/getIsAllowUpload",
        method: "get",
        data: data,
    });
}