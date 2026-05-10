package com.library.task;

import com.library.mapper.BorrowRecordMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OverdueCheckTask {

    private static final Logger log = LoggerFactory.getLogger(OverdueCheckTask.class);

    @Autowired
    private BorrowRecordMapper borrowRecordMapper;

    @Scheduled(cron = "0 0 1 * * ?")
    public void markOverdueRecords() {
        int count = borrowRecordMapper.markOverdue();
        log.info("逾期状态更新完成，共标记 {} 条逾期记录", count);
    }
}
