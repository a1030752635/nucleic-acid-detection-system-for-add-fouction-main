import request from "../../utils/request";


// 实检数据
export function getInspectedTableData(data) {
    return request({
        url: "/getInspectedTableData",
        method: "get",
        data: data,
    });
}


// 根据身份证号和时间段查询14
export function getSearchFormDataByTime(data) {
    return request({
        url: "/createNoInspectHistoryByIdNumber",
        method: "post",
        data: data,
    });
}

