package com.qust.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.qust.pojo.BatchCheck;
import com.qust.service.BatchCheckService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

@Slf4j
public class BatchCheckListener extends AnalysisEventListener<BatchCheck> {
    /**
     * 每隔5条存储数据库，实际使用中可以3000条，然后清理list ，方便内存回收
     */
    private static final int BATCH_COUNT = 1000;
    
    private final BatchCheckService batchCheckService;
    
    private final List<BatchCheck> list = new ArrayList<>();

    public BatchCheckListener(BatchCheckService batchCheckService) {
        this.batchCheckService = batchCheckService;
    }
    
    @Override
    public void invoke(BatchCheck data, AnalysisContext context) {
        list.add(data);
        // 达到BATCH_COUNT了，需要去存储一次数据库，防止数据几万条数据在内存，容易OOM
        if (list.size() >= BATCH_COUNT) {
            saveData();
            list.clear();
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        saveData();
    }

    /**
     * 加上存储数据库
     */
    private void saveData() {
        if (!CollectionUtils.isEmpty(list)) {
            batchCheckService.saveBatch(list);
        }
    }
}
