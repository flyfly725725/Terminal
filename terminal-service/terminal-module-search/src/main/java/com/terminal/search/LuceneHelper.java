package com.terminal.search;

import com.terminal.search.config.LuceneProperties;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.cn.smart.SmartChineseAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.*;
import org.apache.lucene.queryparser.classic.MultiFieldQueryParser;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.BooleanClause;
import org.apache.lucene.search.BooleanQuery;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;

/**
 * ClassName: LuceneHelper
 * Package: com.terminal.search
 * Description:
 *
 * @Author: Smile
 * @Create: 25-9-15 21:27
 * @Version 1.0
 */

@Component
@Slf4j
public class LuceneHelper {

    @Autowired
    private LuceneProperties properties;

    /**
     * 创建索引。
     *
     * @param index 索引名称
     * @param documents 文档
     */
    public void createIndex(String index, List<Document> documents) {
        try {
            String indexDir = properties.getIndexDir() + File.separator + index;

            File dir = new File(indexDir);

            // 判断索引目录是否存在
            if (dir.exists()) {
                // 删除目录中的内容
                FileUtils.cleanDirectory(dir);
            } else {
                // 若不存在，则创建目录
                FileUtils.forceMkdir(dir);
            }

            // 读取索引目录
            Directory directory = FSDirectory.open(Paths.get(indexDir));

            // 中文分析器
            Analyzer analyzer = new SmartChineseAnalyzer();
            IndexWriterConfig config = new IndexWriterConfig(analyzer);
            // 创建索引
            IndexWriter writer = new IndexWriter(directory, config);

            // 添加文档
            documents.forEach(document -> {
                try {
                    writer.addDocument(document);
                } catch (IOException e) {
                    log.error("添加 Lucene 文档错误: ", e);
                }
            });

            // 提交
            writer.commit();
            writer.close();
        } catch (Exception e) {
            log.error("==> 创建索引异常, index: {}, e: {}", index, e);
        }
    }

    /**
     * 关键词搜索查询数据量。
     *
     * @param index 索引名称
     * @param word 搜索关键字
     * @param columns 检索字段名称数组
     * @return 符合查询条件的文档数量
     */
    public long searchTotal(String index, String word, String[] columns) {
        return searchTotal(index, word, columns, null);
    }

    /**
     * 在可见文档范围内统计关键词命中数，保证总数与分页使用相同的权限过滤。
     *
     * @param index 索引位置
     * @param word 搜索关键字
     * @param columns 检索字段名称数组
     * @param filter 搜索可见性过滤条件
     * @return 符合查询条件的文档数量
     */
    public long searchTotal(String index, String word, String[] columns, Query filter) {
        try {
            String indexDir = properties.getIndexDir() + File.separator + index;

            // 打开索引目录
            Directory directory = FSDirectory.open(Paths.get(indexDir));
            IndexReader reader = DirectoryReader.open(directory);
            IndexSearcher searcher = new IndexSearcher(reader);

            // 中文分析器
            Analyzer analyzer = new SmartChineseAnalyzer();
            // 查询解析器
            QueryParser parser = new MultiFieldQueryParser(columns, analyzer);
            // 解析查询关键词
            Query query = parser.parse(word);
            if (filter != null) {
                query = new BooleanQuery.Builder().add(query, BooleanClause.Occur.MUST)
                        .add(filter, BooleanClause.Occur.FILTER).build();
            }

            // 搜索文档
            TopDocs totalDocs = searcher.search(query, Integer.MAX_VALUE);
            // 返回文档总数
            return totalDocs.totalHits.value;
        } catch (Exception e) {
            log.error("查询 Lucene 错误: ", e);
            return 0;
        }
    }

    /**
     * 关键词搜索查询文档。
     *
     * @param index 索引名称
     * @param word 搜索关键字
     * @param columns 检索字段名称数组
     * @param current 当前页码
     * @param size 每页数据量
     * @return 关键词搜索查询文档集合
     */
    public List<Document> search(String index, String word, String[] columns, int current, int size) {
        return search(index, word, columns, current, size, null);
    }

    /**
     * 在分页前限制可见文档，避免隐藏文章占用搜索结果的分页位置。
     *
     * @param index 索引位置
     * @param word 搜索关键字
     * @param columns 检索字段名称数组
     * @param current 当前页码
     * @param size 每页数量
     * @param filter 搜索可见性过滤条件
     * @return 在分页前限制可见文档集合
     */
    public List<Document> search(String index, String word, String[] columns, int current, int size, Query filter) {
        try {
            String indexDir = properties.getIndexDir() + File.separator + index;

            // 打开索引目录
            Directory directory = FSDirectory.open(Paths.get(indexDir));
            IndexReader reader = DirectoryReader.open(directory);
            IndexSearcher searcher = new IndexSearcher(reader);
            // 中文分析�?
            Analyzer analyzer = new SmartChineseAnalyzer();
            // 查询解析器
            QueryParser parser = new MultiFieldQueryParser(columns, analyzer);
            // 解析查询关键词
            Query query = parser.parse(word);
            if (filter != null) {
                query = new BooleanQuery.Builder().add(query, BooleanClause.Occur.MUST)
                        .add(filter, BooleanClause.Occur.FILTER).build();
            }

            // 执行搜索，获取匹配查询的�?limit 条结果�?
            int limit = current * size;
            TopDocs topDocs = searcher.search(query, limit); // 搜索�?limit 条结�?

            // 匹配的文档数�?
            ScoreDoc[] scoreDocs = topDocs.scoreDocs;
            // 计算分页的起�?- 结束位置
            int start = (current - 1) * size;
            int end = Math.min(start + size, scoreDocs.length);

            // 返回指定页码的文�?
            List<Document> documents = Lists.newArrayList();
            for (int i = start; i < end; i++) {
                Document doc = searcher.doc(scoreDocs[i].doc);
                documents.add(doc);
            }

            // 释放资源
            reader.close();
            return documents;
        } catch (Exception e) {
            log.error("查询 Lucene 错误: ", e);
            return null;
        }
    }


    /**
     * 添加文档。
     *
     * @param index 索引名称
     * @param document 新的文档
     * @return 索引更新序列号
     */
    public long addDocument(String index, Document document) {
        try {
            String indexDir = properties.getIndexDir() + File.separator + index;

            // 打开索引存放目录
            Directory dir = FSDirectory.open(Paths.get(indexDir));

            // 配置 IndexWriter
            Analyzer analyzer = new SmartChineseAnalyzer();
            IndexWriterConfig config = new IndexWriterConfig(analyzer);
            IndexWriter writer = new IndexWriter(dir, config);

            // 添加文档
            long count = writer.addDocument(document);

            writer.commit();
            writer.close();

            return count;
        } catch (Exception e) {
            log.error("添加 Lucene 文档失败: ", e);
            return 0;
        }
    }

    /**
     * 删除文档。
     *
     * @param index 索引名称
     * @param condition 删除条件
     * @return 索引更新序列号
     */
    public long deleteDocument(String index, Term condition) {
        try {
            String indexDir = properties.getIndexDir() + File.separator + index;

            // 打开索引目录
            Directory directory = FSDirectory.open(Paths.get(indexDir));

            // 配置 IndexWriter
            IndexWriterConfig config = new IndexWriterConfig(new SmartChineseAnalyzer());
            IndexWriter writer = new IndexWriter(directory, config);

            // 删除文档
            long count = writer.deleteDocuments(condition);

            writer.commit();
            writer.close();

            return count;
        } catch (Exception e) {
            log.error("删除 Lucene 文档错误: ", e);
            return 0;
        }
    }

    /**
     * 更新文档。
     *
     * @param index 索引名称
     * @param document 文档
     * @param condition 条件
     * @return 索引更新序列号
     */
    public long updateDocument(String index, Document document, Term condition) {
        try {
            String indexDir = properties.getIndexDir() + File.separator + index;

            // 打开索引目录
            Directory directory = FSDirectory.open(Paths.get(indexDir));

            // 配置 IndexWriter
            SmartChineseAnalyzer analyzer = new SmartChineseAnalyzer();
            IndexWriterConfig config = new IndexWriterConfig(analyzer);
            IndexWriter writer = new IndexWriter(directory, config);

            // 更新文档
            long count = writer.updateDocument(condition, document);

            // 提交更改
            writer.commit();
            writer.close();

            return count;
        } catch (Exception e) {
            log.error("更新 Lucene 文档错误: ", e);
            return 0;
        }
    }
}

