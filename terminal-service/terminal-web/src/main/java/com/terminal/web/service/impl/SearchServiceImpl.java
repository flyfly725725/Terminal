package com.terminal.web.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.terminal.common.domain.entity.ArticleDO;
import com.terminal.common.domain.mapper.ArticleMapper;
import com.terminal.common.enums.article.ArticleStatusEnum;
import com.terminal.common.utils.PageResult;
import com.terminal.common.utils.Result;
import com.terminal.search.LuceneHelper;
import com.terminal.search.config.LuceneProperties;
import com.terminal.search.index.ArticleIndex;
import com.terminal.web.model.vo.search.SearchArticlePageListReqVO;
import com.terminal.web.model.vo.search.SearchArticlePageListRspVO;
import com.terminal.web.service.SearchService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.TokenStream;
import org.apache.lucene.analysis.cn.smart.SmartChineseAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.TermInSetQuery;
import org.apache.lucene.util.BytesRef;
import org.apache.lucene.search.highlight.Highlighter;
import org.apache.lucene.search.highlight.QueryScorer;
import org.apache.lucene.search.highlight.SimpleHTMLFormatter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.io.StringReader;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * ClassName: SearchServiceImpl
 * Package: com.terminal.web.service.impl
 * Description:
 *
 * @Author: Smile
 * @Create: 25-9-15 21:54
 * @Version 1.0
 */

@Slf4j
@Service
public class SearchServiceImpl implements SearchService {

    private static final int SIZE = 5;

    @Autowired
    private LuceneProperties luceneProperties;
    @Autowired
    private LuceneHelper luceneHelper;
    @Autowired
    private ArticleMapper articleMapper;

    /**
     * 关键词分页搜索文章。
     *
     * @param searchArticlePageListReqVO 文章搜索 VO
     * @return 响应参数工具类
     */
    @Override
    public Result searchArticlePageList(SearchArticlePageListReqVO searchArticlePageListReqVO) {
        int current = Math.toIntExact(searchArticlePageListReqVO.getCurrent());

        // 文章索引存放目录
        String articleIndexDir = luceneProperties.getIndexDir() + File.separator + ArticleIndex.NAME;
        // 查询关键词
        String word = searchArticlePageListReqVO.getWord();

        // 想要搜索的文档字段（这里指定对文章标题、摘要进行检索，任何一个字段包含该关键词，都会被搜索到）
        String[] columns = {ArticleIndex.COLUMN_TITLE, ArticleIndex.COLUMN_SUMMARY};
        // 以数据库当前状态限制搜索范围，兼容残留索引和异步索引更新的延迟。
        List<BytesRef> publishedIds = articleMapper.selectList(Wrappers.<ArticleDO>lambdaQuery()
                        .select(ArticleDO::getId)
                        .eq(ArticleDO::getIsDeleted, false)
                        .eq(ArticleDO::getStatus, ArticleStatusEnum.ARTICLE_STATUS_PUBLISHED.getCode()))
                .stream().map(article -> new BytesRef(String.valueOf(article.getId()))).collect(Collectors.toList());
        if (publishedIds.isEmpty()) {
            return PageResult.success(0, current, SIZE, null);
        }
        Query filter = new TermInSetQuery(ArticleIndex.COLUMN_ID, publishedIds);
        // 查询总记录数
        long total = luceneHelper.searchTotal(ArticleIndex.NAME, word, columns, filter);

        // 执行搜索（分页查询）
        List<Document> documents = luceneHelper.search(ArticleIndex.NAME, word, columns, current, SIZE, filter);

        // 若未查询到相关文档，只接 return
        if (CollectionUtils.isEmpty(documents)) {
            return PageResult.success(total, current, SIZE, null);
        }

        // ======================== 开始关键词高亮处理 ========================
        // 中文分析器
        Analyzer analyzer = new SmartChineseAnalyzer();
        QueryParser parser = new QueryParser(ArticleIndex.COLUMN_TITLE, analyzer);
        Query query = null;
        try {
            query = parser.parse(word);
        } catch (ParseException e) {
            log.error("解析关键词错误: {}", e);
        }

        // 创建高亮器
        SimpleHTMLFormatter formatter = new SimpleHTMLFormatter("<span style=\"color: #f73131\">", "</span>");
        Highlighter highlighter = new Highlighter(formatter, new QueryScorer(query));

        // 返参 VO
        List<SearchArticlePageListRspVO> vos = Lists.newArrayList();
        // 遍历查询到的文档，进行关键词高亮处理
        documents.forEach(document -> {
            try {
                // 文章标题
                String title = document.get(ArticleIndex.COLUMN_TITLE);

                // 获取高亮的片段
                TokenStream tokenStream = analyzer.tokenStream(ArticleIndex.COLUMN_TITLE, new StringReader(title));
                String titleFragment = highlighter.getBestFragment(tokenStream, title);

                // 如果没有匹配到关键词，则返回原始文本
                String highlightedTitle = StringUtils.isNoneBlank(titleFragment) ? titleFragment : title;

                String id = document.get(ArticleIndex.COLUMN_ID);
                String cover = document.get(ArticleIndex.COLUMN_COVER);
                String createTime = document.get(ArticleIndex.COLUMN_CREATE_TIME);
                String summary = document.get(ArticleIndex.COLUMN_SUMMARY);

                // 组装 VO
                SearchArticlePageListRspVO vo = SearchArticlePageListRspVO.builder()
                        .id(Long.valueOf(id))
                        .title(highlightedTitle)
                        .summary(summary)
                        .cover(cover)
                        .createDate(createTime)
                        .build();

                vos.add(vo);
            } catch (Exception e) {
                log.error("文档转换错误: ", e);
            }
        });

        // 来源类型按当前页批量回查数据库，避免索引滞后及逐条查询。
        if (!vos.isEmpty()) {
            List<Long> articleIds = vos.stream().map(SearchArticlePageListRspVO::getId).collect(Collectors.toList());
            Map<Long, ArticleDO> articleMap = articleMapper.selectBatchIds(articleIds).stream()
                    .collect(Collectors.toMap(ArticleDO::getId, article -> article));
            vos.forEach(vo -> {
                ArticleDO article = articleMap.get(vo.getId());
                if (article != null) {
                    vo.setSourceType(article.getSourceType());
                }
            });
        }
        return PageResult.success(total, current, SIZE, vos);
    }
}
