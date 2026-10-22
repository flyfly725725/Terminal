package com.terminal.common.enums.memory;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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


    /**
     * 获取所有枚举。
     *
     * @return 所有枚举集合
     */
    public static List<Map<Integer, String>> getAllMemoryType() {
        List<Map<Integer, String>> list = new ArrayList<>();
        for (MemoryTypeEnum value : MemoryTypeEnum.values()) {
            HashMap<Integer, String> map = new HashMap<>();
            map.put(value.getValue(), value.getDescription());
            list.add(map);
        }
        return list;
    }
}

