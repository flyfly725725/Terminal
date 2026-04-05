package com.terminal.search.index;

/**
 * ClassName: ArticleIndex
 * Package: com.terminal.search.index
 * Description:
 *
 * @Author: Smile
 * @Create: 25-9-15 21:22
 * @Version 1.0
 */
public interface ArticleIndex {

    /**
     * 索引名称
     */
    String NAME = "article";

    // --------------------- 文档字段 ---------------------
    String COLUMN_ID = "id";

    String COLUMN_TITLE = "title";

    String COLUMN_COVER = "cover";

    String COLUMN_SUMMARY = "summary";

    String COLUMN_CONTENT = "content";

    String COLUMN_CREATE_TIME = "createTime";
}
