package com.library.task;

import com.library.mapper.BorrowRecordMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 逾期检查定时任务
 * 每天凌晨 1 点执行，将超过应还日期但未归还的借阅记录标记为逾期
 */
@Component
public class OverdueCheckTask {

    private static final Logger logger = LoggerFactory.getLogger(OverdueCheckTask.class);

    @Autowired
    private BorrowRecordMapper borrowRecordMapper;

    /**
     * 每天凌晨 1 点执行逾期检查
     * cron 表达式: 0 0 1 * * ?
     * 含义: 每天 1 点 0 分 0 秒执行
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void checkAndMarkOverdue() {
        logger.info("开始执行逾期借阅记录检查任务");
        try {
            int updatedCount = borrowRecordMapper.markOverdueRecords();
            logger.info("逾期检查任务完成，共更新 {} 条逾期记录", updatedCount);
        } catch (Exception e) {
            logger.error("逾期检查任务执行失败", e);
        }
    }
}
