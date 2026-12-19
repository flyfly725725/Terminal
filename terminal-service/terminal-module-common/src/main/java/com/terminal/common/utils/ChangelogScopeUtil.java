package com.terminal.common.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 统一更新日志影响范围的写入和展示格式。
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ChangelogScopeUtil {

    /**
     * 将中英文逗号分隔的影响范围拆分成可展示的非空标签。
     *
     * @param scope 影响范围原文
     * @return 去掉首尾空白、空项和重复项的范围标签列表
     */
    public static List<String> split(String scope) {
        if (scope == null) {
            return List.of();
        }
        return Arrays.stream(scope.split("[,，]"))
                .map(String::strip)
                .filter(label -> !label.isEmpty())
                .distinct()
                .collect(Collectors.toList());
    }
}
