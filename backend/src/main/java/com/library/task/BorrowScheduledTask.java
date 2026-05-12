package com.library.task;

import com.library.mapper.BorrowRecordMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 借阅相关定时任务
 */
@Component
public class BorrowScheduledTask {

    private static final Logger logger = LoggerFactory.getLogger(BorrowScheduledTask.class);

    @Autowired
    private BorrowRecordMapper borrowRecordMapper;

    /**
     * 每天凌晨1点执行，更新逾期记录状态
     * 将 status=0 且 due_date < 当前时间 的记录更新为 status=2（逾期）
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void updateOverdueRecords() {
        logger.info("开始执行逾期记录更新任务");
        try {
            int updatedCount = borrowRecordMapper.updateOverdueRecords();
            logger.info("逾期记录更新完成，共更新 {} 条记录", updatedCount);
        } catch (Exception e) {
            logger.error("逾期记录更新任务执行失败", e);
        }
    }
}
