package com.qust.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

public class DateUtils {

	/** 年月日时分秒(无下划线) yyyyMMddHHmmss */
	public static final String dtLong = "yyyyMMddHHmmss";

	/** 年月日时分秒毫秒(无下划线) yyyyMMddHHmmssSSS */
	public static final String dtVeryLong = "yyyyMMddHHmmssSSS";

	/** 完整时间 yyyy-MM-dd HH:mm */
	public static final String simple = "yyyy-MM-dd HH:mm";
	
	public static final String simpleFull = "yyyy-MM-dd HH:mm:ss.SSS";
	
	/** 完整时间 yyyy/MM/dd HH:mm:ss */
	public static final String simpleALL = "yyyy/MM/dd HH:mm:ss";

	/** 年-月-日 yyyy-MM-dd */
	public static final String dtSimple = "yyyy-MM-dd";

	/** 年月日(无下划线) yyyyMMdd */
	public static final String dtShort = "yyyyMMdd";

	/** 年月日 yyyy.MM.dd */
	public static final String dtShortPoint = "yyyy.MM.dd";
	/** 年月日 yyyy.MM.dd HH:mm */
	public static final String dtLongPoint = "yyyy.MM.dd HH:mm";

	public static void main(String[] args) {
		System.out.println(isIn24Hours(getCurrentDate()));
	}

	/**
	* @MethodName:parse
	* @Description:  字符串转日期
	* @Param: [pattern, text]
	* @return: java.util.Date
	* @Author: coolSeason
	* @Date: 2022/5/6
	* TODO
	*/

	public static Date parse(String pattern, String text) throws ParseException {
		if (text == null && text != "") {
			return null;
		}
		SimpleDateFormat df = new SimpleDateFormat(pattern);
		return df.parse(text);
	}

	/**
	* @MethodName:format
	* @Description: 日期转字符串
	* @Param: [pattern, date]
	* @return: java.lang.String
	* @Author: coolSeason
	* @Date: 2022/5/6
	* TODO
	*/

	public static String format(String pattern, Date date) {
		if (date == null) {
			return "-";
		}
		try{
			SimpleDateFormat df = new SimpleDateFormat(pattern);
			return df.format(date);
		}catch(Exception e){
			return "-";
		}
	}

	/**
	* @MethodName:formatSimple
	* @Description: 获取时间格式为：yyyy-MM-dd
	* @Param: [date]
	* @return: java.lang.String
	* @Author: coolSeason
	* @Date: 2022/5/6
	* TODO
	*/
	public static String formatSimple(Date date) throws ParseException {
		return format(dtSimple, date);
	}

	/**
	* @MethodName:getCurrentDate
	* @Description:  获取当前日期 格式为 yyyy-MM-dd
	* @Param: []
	* @return: java.lang.String
	* @Author: coolSeason
	* @Date: 2022/5/6
	* TODO
	*/
	public static String getCurrentDate() {
		// 获取当前日期
		Calendar calendar = new GregorianCalendar();
		GregorianCalendar today = new GregorianCalendar(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
				calendar.get(Calendar.DATE));
		return format(dtSimple,today.getTime());
	}


	/**
	* @MethodName:getTimeBeforetimes
	* @Description:  判断时间是否是之前某个时间差范围的时间
	* @Param: [time, minute]
	* @return: java.lang.Boolean
	* @Author: coolSeason
	* @Date: 2022/5/6
	* TODO
	*/

	public static Boolean getTimeBeforetimes(Date time, Integer minute) {
		Calendar nowTime = Calendar.getInstance();
		nowTime.add(Calendar.MINUTE, -1* minute);
		return nowTime.getTime().getTime() < time.getTime() ;
	}


	public static Date getTimeBeforetime(Date time, Integer minute) {
		Calendar nowTime = Calendar.getInstance();
		nowTime.setTime(time);
		nowTime.add(Calendar.MINUTE, -1* minute);
		return nowTime.getTime() ;
	}
	
	/**
	 * 获取过去第几天的日期
	 */
	public static Date getPastDate(int past) {
		Calendar calendar = Calendar.getInstance();
		calendar.set(Calendar.DAY_OF_YEAR, calendar.get(Calendar.DAY_OF_YEAR) - past);
		return calendar.getTime();
	}
	
	/**
	* 获取过去第几天的日期字符串
	*/
	public static String getPastDateStr(int past) {
		Calendar calendar = Calendar.getInstance();
		calendar.set(Calendar.DAY_OF_YEAR, calendar.get(Calendar.DAY_OF_YEAR) - past);
		return new SimpleDateFormat("yyyy-MM-dd").format(calendar.getTime());
	}


	/**
	* @MethodName:getFutureDate
	* @Description: 获取未来第几天的日期
	* @Param: [past]
	* @return: java.lang.String
	* @Author: coolSeason
	* @Date: 2022/5/6
	* TODO
	*/

	public static String getFutureDate(int past) {
		Calendar calendar = Calendar.getInstance();
		calendar.set(Calendar.DAY_OF_YEAR, calendar.get(Calendar.DAY_OF_YEAR) + past);
		Date today = calendar.getTime();
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
		String result = format.format(today);
		return result;
	}

	/**
	* @MethodName:getDays
	* @Description: 获取过去7天内的日期数组
	* @Param: [intervals]
	* @return: java.util.ArrayList<java.lang.String>
	* @Author: coolSeason
	* @Date: 2022/5/6
	* TODO
	*/
	public static ArrayList<String> getDays(int intervals) {
		ArrayList<String> pastDaysList = new ArrayList<>();
		for (int i = intervals -1; i >= 0; i--) {
			pastDaysList.add(getPastDateStr(i));
		}
		return pastDaysList;
	}

	/**
	 * @description: 是否是24小时内
	 * @param: null
	 * @return:
	 * @author
	 * @date: 2022/3/14 15:43
	 */
	public static boolean isIn24Hours(String time){
		Date date = null;
		try {
			date = parse(dtSimple,time);
		} catch (ParseException e) {
			e.printStackTrace();
		}
		Date yesterday = DateUtils.getBeforeOneDateTime(new Date());
		if(date.after(yesterday)){
			return true;
		}
		return false;
	}

	/**
	* 获取不同时间
	*/
	public static Date getDate(int type) {
		Date date = null;
		try {
			switch (type) {
			case 1:
				// 当天12:00
				date = DateUtils.parse(DateUtils.simple, DateUtils.format(DateUtils.dtSimple, new Date()) + " 12:00");
				break;
			case 2:
				// 明天12:00
				date = DateUtils.parse(DateUtils.simple,
						DateUtils.format(DateUtils.dtSimple, DateUtils.getAfterOneDateTime(new Date())) + " 12:00");
				break;
			case 3:
				// 后天12:00
				date = DateUtils
						.parse(DateUtils.simple,
								DateUtils.format(DateUtils.dtSimple,
										DateUtils.getAfterOneDateTime(DateUtils.getAfterOneDateTime(new Date())))
										+ " 12:00");
				break;
			case 4:
				// 当天09:00
				date = DateUtils.parse(DateUtils.simple, DateUtils.format(DateUtils.dtSimple, new Date()) + " 09:00");
				break;
			case 5:
				// 当天00:00
				date = DateUtils.parse(DateUtils.simple, DateUtils.format(DateUtils.dtSimple, new Date()) + " 00:00");
				break;

			case 6:
				// 明天00:00
				date = DateUtils.parse(DateUtils.simple,
						DateUtils.format(DateUtils.dtSimple, DateUtils.getAfterOneDateTime(new Date())) + " 00:00");
				break;
			case 7:
				// 昨天00:00
				date = DateUtils.parse(DateUtils.simple,
						DateUtils.format(DateUtils.dtSimple, DateUtils.getBeforeOneDateTime(new Date())) + " 00:00");
				break;
			case 8:
				// 本周一00:00
				//
				date = DateUtils.parse(DateUtils.simple,
						DateUtils.format(DateUtils.dtSimple, getMondayOfThisWeek()) + " 00:00");
				break;
			case 9:
				// 本周日23:59
				//
				date = DateUtils.parse(DateUtils.simple,
						DateUtils.format(DateUtils.dtSimple, getSundayOfThisWeek()) + " 23:59");
				break;
			case 10:
				// 当天23:59
				//
				date = DateUtils.parse(DateUtils.simple,
						DateUtils.format(DateUtils.dtSimple, new Date()) + " 23:59");
				break;
			case 11:
				// 当月第1天 00:00
				//
				date = DateUtils.parse(DateUtils.simple,
						DateUtils.format(DateUtils.dtSimple, getFirstDayOfThisMonth()) + " 00:00");
				break;
			case 12:
				// 当月最后一天 23:59
				//
				date = DateUtils.parse(DateUtils.simple,
						DateUtils.format(DateUtils.dtSimple, getLastDayOfThisMonth()) + " 23:59");
				break;
			case 13:
				// 当天23:59
				date = DateUtils.parse(DateUtils.simple, DateUtils.format(DateUtils.dtSimple, new Date()) + " 23:59");
				break;
			default:
				break;
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
		return date;
	}


	/**
	* @MethodName:getBeforeOneDateTime
	* @Description: 获取当前时间的前一天
	* @Param: [day]
	* @return: java.util.Date
	* @Author: coolSeason
	* @Date: 2022/5/6
	* TODO
	*/
	public static Date getBeforeOneDateTime(Date day) {

		Calendar calendar = Calendar.getInstance();

		calendar.setTime(day);

		int dateday = calendar.get(Calendar.DATE);

		calendar.set(Calendar.DATE, dateday - 1);

		return calendar.getTime();
	}


	/**
	* 获取当前时间的后一天
	*/
	public static Date getAfterOneDateTime(Date day) {

		Calendar calendar = Calendar.getInstance();

		calendar.setTime(day);

		int dateday = calendar.get(Calendar.DATE);

		calendar.set(Calendar.DATE, dateday + 1);

		return calendar.getTime();
	}

	/**
	* @MethodName:getMondayOfThisWeek
	* @Description:  得到本周周一
	* @Param: []
	* @return: java.util.Date
	* @Author: coolSeason
	* @Date: 2022/5/6
	* TODO
	*/
	public static Date getMondayOfThisWeek() {
		Calendar c = Calendar.getInstance();
		int day_of_week = c.get(Calendar.DAY_OF_WEEK) - 1;
		if (day_of_week == 0)
			day_of_week = 7;
		c.add(Calendar.DATE, -day_of_week + 1);
		return c.getTime();
	}

	/**
	* @MethodName:getSundayOfThisWeek
	* @Description: 得到本周周日
	* @Param: []
	* @return: java.util.Date
	* @Author: coolSeason
	* @Date: 2022/5/6
	* TODO
	*/
	public static Date getSundayOfThisWeek() {
		Calendar c = Calendar.getInstance();
		int day_of_week = c.get(Calendar.DAY_OF_WEEK) - 1;
		if (day_of_week == 0)
			day_of_week = 7;
		c.add(Calendar.DATE, -day_of_week + 7);
		return c.getTime();
	}


	/**
	* @MethodName:getFirstDayOfThisMonth
	* @Description:  当月第一天
	* @Param: []
	* @return: java.util.Date
	* @Author: coolSeason
	* @Date: 2022/5/6
	* TODO
	*/
    private static Date getFirstDayOfThisMonth() {
    	Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, calendar
                .getActualMinimum(Calendar.DAY_OF_MONTH));
//        calendar.setTime(getDate(5));
        return calendar.getTime();
    }

	/**
	* @MethodName:getLastDayOfThisMonth
	* @Description: 当月最后一天
	* @Param: []
	* @return: java.util.Date
	* @Author: coolSeason
	* @Date: 2022/5/6
	* TODO
	*/
    private static Date getLastDayOfThisMonth() {
    	Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, calendar
                .getActualMaximum(Calendar.DAY_OF_MONTH));
        return calendar.getTime();
    }

}


