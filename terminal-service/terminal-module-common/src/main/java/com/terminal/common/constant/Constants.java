package com.terminal.common.constant;

import java.time.format.DateTimeFormatter;

/**
 * ClassName: Constants
 * Package: com.terminal.weblog.common.constant
 * Description:
 *
 * @Author: Smile
 * @Create: 25-9-1 21:36
 * @Version 1.0
 */
public interface Constants {

    /**
     * æœ?æ—?æ ¼å¼
     */
    DateTimeFormatter MONTH_DAY_FORMATTER = DateTimeFormatter.ofPattern("MM-dd");

    /**
     * å¹?æœ?æ—?å°æ—¶-åˆ†é’Ÿ-ç§?
     */
    DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


}
