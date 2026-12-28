package com.terminal.common.config;

import com.baomidou.mybatisplus.core.injector.AbstractMethod;
import com.baomidou.mybatisplus.core.injector.DefaultSqlInjector;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.extension.injector.methods.InsertBatchSomeColumn;
import org.apache.ibatis.session.Configuration;

import java.util.List;

/**
 * sql注入器
 */
public class InsertBatchSqlInjector extends DefaultSqlInjector {

    /**
     * 在默认 Mapper 方法中追加实体批量插入方法。
     *
     * @param configuration MyBatis 配置
     * @param mapperClass Mapper接口类型
     * @param tableInfo 实体表元数据
     * @return Mapper内置方法与批量插入方法列表
     */
    @Override
    public List<AbstractMethod> getMethodList(Configuration configuration, Class<?> mapperClass, TableInfo tableInfo) {
        // super.getMethodList() 保留 Mybatis Plus 自带的方�?
        List<AbstractMethod> methodList = super.getMethodList(configuration, mapperClass, tableInfo);
        // 添加自定义方法：批量插入，方法名：insertBatchSomeColumn
        methodList.add(new InsertBatchSomeColumn());
        return methodList;
    }
}
