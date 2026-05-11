import request from "../../utils/request";

// 备用，使用vuex通路
export function getCollegeSubmitted(data) {
    return request({
        url: "/getCollegeSubmitted",
        method: "get",
        data: data,
    });
}

export function getCollegeSubmittedData(data) {
    return request({
        url: "/getCollegeSubmittedData",
        method: "get",
        data: data,
    });
}

// 获取首页分栏3值
export function getThreeValue(data) {
    return request({
        url: "/getThreeValue",
        method: "get",
        data: data,
    });
}

