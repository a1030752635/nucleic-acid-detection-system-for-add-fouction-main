package com.qust.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.qust.pojo.ShouldCheck;
import com.qust.service.ShouldCheckService;
import com.qust.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Slf4j
public class ShouldCheckListener extends AnalysisEventListener<ShouldCheck>{
	
	/**
	 * 每隔几条存储一次数据库
	 */
	private static final int BATCH_COUNT = 1000;
	
	private final ShouldCheckService shouldCheckService;
	
	private final List<ShouldCheck> list = new ArrayList<>();
	
	private Date dataDate;
	
	public ShouldCheckListener(ShouldCheckService shouldCheckService){
		this.shouldCheckService = shouldCheckService;
		dataDate = DateUtils.getPastDate(1);
	}
	
	@Override
	public void invoke(ShouldCheck data, AnalysisContext context){
		// 给应检数据添加时间默认为昨天
		if(data.getAtime() == null){
			data.setAtime(dataDate);
		}
		list.add(data);
		// 达到BATCH_COUNT了，需要去存储一次数据库，防止数据几万条数据在内存，容易OOM
		if(list.size() >= BATCH_COUNT){
			saveData();
			list.clear();
		}
	}
	
	@Override
	public void doAfterAllAnalysed(AnalysisContext context){
		saveData();
		// 全部数据存完后进行一次去重
		shouldCheckService.removeRepeat(DateUtils.format(DateUtils.dtSimple, dataDate));
	}
	
	/**
	 * 加上存储数据库
	 */
	private void saveData(){
		if(!CollectionUtils.isEmpty(list)){
			shouldCheckService.saveBatch(list);
			// 存数据的时候记录数据的日期
			dataDate = list.get(0).getAtime();
		}
	}
}
