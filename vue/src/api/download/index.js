import request from "./response";
import {ElMessage} from "element-plus";

// 下载成功
function downloadCommonSuccess(response) {
    // 把中文解码
    const fileName = decodeURI(response.headers['content-disposition'].split(';')[1].split('=')[1])
    //下载文件
    let blob = new Blob([response.data], {type: "application/vnd.ms-excel"})
    let objectUrl = URL.createObjectURL(blob) // 创建URL
    const link = document.createElement('a')
    link.href = objectUrl
    //这里是获取后台传过来的文件名
    link.setAttribute("download", fileName)
    link.click() // 下载文件
    URL.revokeObjectURL(objectUrl) // 释放内存
}
// 下载失败
function downloadCommonFail(error) {
    console.log(error);
    ElMessage.error("下载失败")
}

// 今日实检下载 —— 都是走一个接口 但是传入 json标识 ： 已检
export function DownloadInspectionReport(data) {
    return request({
        url: "/exportShouldCheckToday",
        method: "post",
        responseType: 'blob',
        data: data,
    }).then((response) => {
        downloadCommonSuccess(response);
    }).catch((error) => {
        downloadCommonFail(error)
    });
}


// 今日应检下载 —— 都是走一个接口 但是传入 json标识 ： 应检
export function DownloadShouldInspectionReport(data) {
    return request({
        url: "/exportShouldCheckToday",
        method: "post",
        responseType: 'blob',
        data: data,
    }).then((response) => {
        downloadCommonSuccess(response);
    }).catch((error) => {
        downloadCommonFail(error)
    });
}

// 今日未检下载 —— 都是走一个接口 但是传入 json标识 ： 未检
export function DownloadNoInspectionReport(data) {
    return request({
        url: "/exportShouldCheckToday",
        method: "post",
        responseType: 'blob',
        data: data,
    }).then((response) => {
        downloadCommonSuccess(response);
    }).catch((error) => {
        downloadCommonFail(error)
    });
}

// 阶段对比-阶段检测情况-下载报告
export function downloadBatchCheckReport(data) {
    return request({
        url: "/downloadBatchCheck",
        method: "post",
        responseType: 'blob',
        data: data,
    }).then((response) => {
        downloadCommonSuccess(response);
    }).catch((error) => {
        downloadCommonFail(error)
    });
}

// 阶段对比-阶段检测情况-下载报告
export function downloadHistoryStageReport(data) {
    return request({
        url: "/exportShouldCheckHistory",
        method: "post",
        responseType: 'blob',
        data: data,
    }).then((response) => {
        downloadCommonSuccess(response);
    }).catch((error) => {
        downloadCommonFail(error)
    });
}

// 日检比对 - 应检数据上传 - 模板下载
export function DownloadShouldInspectionTemplate(data) {
    return request({
        url: "/getShoudCheckTemplate",
        method: "get",
        responseType: 'blob',
        data: data,
    }).then((response) => {
        downloadCommonSuccess(response);
    }).catch((error) => {
        downloadCommonFail(error)
    });
}

// 阶段比对 - 阶段应检上传 - 模板下载
export function DownloadStageTemplate(data) {
    return request({
        url: "/getBatchCheckTemplate",
        method: "get",
        responseType: 'blob',
        data: data,
    }).then((response) => {
        downloadCommonSuccess(response);
    }).catch((error) => {
        downloadCommonFail(error)
    });
}


// 历史查询 - 批量查询 - 模板下载
export function DownloadHistoryForManyTemplate(data) {
    return request({
        url: "/getBatchCheckTemplate",
        method: "get",
        responseType: 'blob',
        data: data,
    }).then((response) => {
        downloadCommonSuccess(response);
    }).catch((error) => {
        downloadCommonFail(error)
    });
}


// // 个人查询报告下载
// export function DownloadHistoryForOneReport(data) {
//     return request({
//         url: "/exportBatchCheck-不实现",
//         method: "post",
//         responseType: 'blob',
//         data: data,
//     }).then((response) => {
//         downloadCommonSuccess(response);
//     }).catch((error) => {
//         downloadCommonFail(error)
//     });
// }

// 批量查询报告下载
// export function DownloadHistoryForManyReport(data) {
//     return request({
//         url: "/exportBatchCheck-不实现",
//         method: "post",
//         responseType: 'blob',
//         data: data,
//     }).then((response) => {
//         downloadCommonSuccess(response);
//     }).catch((error) => {
//         downloadCommonFail(error)
//     });
// }