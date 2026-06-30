package com.terminal.common.enums.wiki;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * ClassName: WikiCatalogLevelEnum
 * Package: com.terminal.common.enums
 * Description:
 *
 * @Author: Smile
 * @Create: 25-12-16 13:47
 * @Version 1.0
 */
@Getter
@AllArgsConstructor
public enum WikiCatalogLevelEnum {

    // 一级目录
    ONE(1),
    // 二级目录
    TWO(2);

    private Integer value;

}