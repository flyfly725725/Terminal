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
     * 月份-日期格式
     */
    DateTimeFormatter MONTH_DAY_FORMATTER = DateTimeFormatter.ofPattern("MM-dd");

    /**
     * 月份-日期-时间格式
     */
    DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 年-月-日期格式
     */
    DateTimeFormatter YEAR_MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
}
