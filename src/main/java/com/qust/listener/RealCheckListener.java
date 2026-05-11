package com.qust.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.qust.pojo.RealCheck;
import com.qust.service.RealCheckService;
import com.qust.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Slf4j
public class RealCheckListener extends AnalysisEventListener<RealCheck>{
	/**
	 * 每隔5条存储数据库，实际使用中可以3000条，然后清理list ，方便内存回收
	 */
	private static final int BATCH_COUNT = 1000;
	
	private final RealCheckService realCheckService;
	
	private final List<RealCheck> list = new ArrayList<>();
	
	private Date dataDate;
	
	public RealCheckListener(RealCheckService realCheckService){
		this.realCheckService = realCheckService;
		dataDate = new Date();
		
	}
	
	@Override
	public void invoke(RealCheck data, AnalysisContext context){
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
		realCheckService.removeRepeat(DateUtils.format(DateUtils.dtSimple, dataDate));
	}
	
	/**
	 * 加上存储数据库
	 */
	private void saveData(){
		if(!CollectionUtils.isEmpty(list)){
			realCheckService.saveBatch(list);
			// 存数据的时候记录数据的日期
			dataDate = list.get(0).getAtime();
		}
	}
}
