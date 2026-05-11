import request from "../../utils/request";

// 实检数据
export function getTodayAllRealCheckData(data) {
  return request({
    // 后端好了改为这个请求 /getSearchFormDataToday
    url: "/getInspectedTableDataToday",
    method: "post",
    data: data,
  });
}
// 根据身份证号查询
export function getSearchFormData(data) {
  return request({
    url: "/realCheck/getRealCheckData",
    method: "post",
    data: data,
  });
}


