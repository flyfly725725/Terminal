package com.terminal.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author smile
 * @create 26-5-26 14:47
 */

@Getter
@AllArgsConstructor
public enum MemoryTypeEnum {

    TIME(1, "时光小记"),
    KITCHEN(2, "厨神记");


    private Integer value;

    private String description;
}
