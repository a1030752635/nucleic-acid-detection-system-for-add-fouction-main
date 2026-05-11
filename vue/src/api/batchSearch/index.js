import request from "../../utils/request";


// // 实检数据
// export function getInspectedTableData(data) {
//     return request({
//         url: "/getInspectedTableData",
//         method: "get",
//         data: data,
//     });
// }


// 根据身份证号和时间段查询
export function getSearchFormDataByTime(data) {
    return request({
        url: "/createNoInspectHistoryByIdNumber",
        method: "post",
        data: data,
    });
}

// 表数据
export function batchQueryCompareResults(data) {
    return request({
        url: "/getNoInspectHistoryData",
        method: "post",
        data: data,
    });
}
